# 폰에서 "오늘 운동 시작" 버튼이 안 눌리던 문제 — CORS 403

## 증상
- 캘린더 화면에서 "오늘 운동 시작" / "쉬는날로 기록" 버튼을 눌러도 아무 반응이 없었음.
- Mac(localhost)에서는 정상 동작. **폰(터널 URL 또는 LAN IP로 접속)에서만** 재현됨.
- 캘린더 조회, 월 이동, 루틴 페이지 "+ 만들기" 등 **다른 버튼은 전부 정상 동작**.

## 근본 원인
[`CorsConfig.java`](../src/main/java/com/ecommerce/dailyhealth/global/config/CorsConfig.java)가 `http://localhost:5173` 하나만 허용 origin으로 등록돼 있었음. 브라우저는 **GET에는 `Origin` 헤더를 잘 안 보내지만, POST/PATCH 같은 상태 변경 요청에는 보내는 경우가 많음.** 폰은 터널(`https://xxxx.trycloudflare.com`) 또는 LAN IP(`http://172.30.1.92:5173`)로 접속했으므로, 이 요청들의 Origin이 허용 목록과 달라 **POST/PATCH만 403 Forbidden으로 차단**됨. GET은 Origin 검사에 걸리지 않아 정상 동작했던 것.

## 진단 과정 (시도했지만 원인이 아니었던 것들)
아래는 전부 확인 후 기각된 가설. 같은 증상을 다시 마주치면 이 목록부터 배제하고 CORS/Origin부터 볼 것.

1. **백엔드/프론트/터널이 꺼져 있었나** — 실제로 여러 번 이 상태였고 그때마다 재기동으로 해결됐지만, 완전히 켜진 상태에서도 증상이 재현됨.
2. **모바일 터치가 텍스트 선택으로 인식됨** — 실제로 있었던 별개의 버그(`user-select`/`touch-action` CSS 누락). 고쳤지만 이 CORS 버그와는 무관했고, 오히려 body 전역에 `touch-action: manipulation`을 걸었더니 **모든 클릭이 막히는 더 심각한 회귀**가 생겨서 되돌림 (버튼별로 좁혀서 다시 적용하는 걸 고려할 것).
3. **Vite dev 서버가 LAN에 안 열려있었음** (`--host` 누락) — 실제 문제였고 고쳤지만 별개 이슈.
4. **iOS Safari bfcache로 오래된 페이지가 복원됨** — 확인했지만 강제 종료 후 재접속해도 재현되어 기각.
5. **React Query `refetchOnWindowFocus`로 인한 리렌더링 중 탭 유실** — 꺼봤지만 해결 안 됨.
6. **버튼의 `disabled` 속성 자체가 iOS 클릭 인식을 방해** — `+ 만들기`(disabled 없음)는 되고 이 버튼들만 안 되는 것에 착안해 제거해봤지만 해결 안 됨.
7. **Cloudflare Tunnel 자체 문제** — LAN IP 직결로도 동일 증상 재현되어 터널은 원인이 아님을 확인.

## 결정적 진단 방법
콘솔 접근이 안 되는 상황(iPhone Web Inspector 페어링 실패)에서, `alert()`로 강제로 화면에 에러를 띄우는 방식으로 우회함:

1. `onClick`에 `alert('클릭 핸들러 실행됨')` 삽입 → **떴음** → JS 핸들러 자체는 정상 실행됨을 확인.
2. `useMutation`의 `onError`에 `alert(String(err))` 삽입 → **"알 수 없는 오류가 발생했습니다"** (범용 메시지) → 서버가 구조화된 에러를 준 게 아니라 `error.response`가 비어있는 네트워크 레벨 실패로 추정.
3. [`api/client.ts`](../src/api/client.ts)의 axios 인터셉터를 임시로 고쳐서 `error.code`, `error.message`, `error.response?.status`, `hasRequest`를 그대로 alert에 노출 → **`code=ERR_BAD_REQUEST msg=Request failed with status code 403`** 확인 → CORS/403임을 특정.

## 수정
[`CorsConfig.java`](../src/main/java/com/ecommerce/dailyhealth/global/config/CorsConfig.java) — `allowedOrigins("http://localhost:5173")` → `allowedOriginPatterns("*")`로 변경 (개발 편의용; **운영 배포 시에는 실제 도메인으로 좁혀야 함**).

진단용으로 넣었던 `alert()`들과 `client.ts`의 임시 에러 노출 코드는 전부 제거하고 원래 코드로 복구함.

## 검증
- 스푸핑한 Origin 헤더로 curl 재현 → 수정 전 403, 수정 후 201 확인.
- 실제 폰(터널 URL)에서 "오늘 운동 시작" 눌러서 정상적으로 로그 생성 및 화면 전환 확인.
