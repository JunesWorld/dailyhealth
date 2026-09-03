# 모바일에서 무료로 테스트하기 — Cloudflare Tunnel

## 개요
같은 와이파이가 아니어도(LTE 등) 폰에서 이 프로젝트를 테스트할 수 있도록, Cloudflare Quick Tunnel로 로컬 프론트 개발 서버(5173)를 공인 HTTPS 주소에 연결한다. 비용은 0원.

프론트 개발 서버가 `/api` 요청을 백엔드(8080)로 프록시해주기 때문에, **프론트(5173) 하나만 터널링하면 되고 CORS 설정은 건드릴 필요 없다.**

## 구성 요소
- `scripts/dev-tunnel.sh` — `cloudflared`로 터널을 열고, 죽으면 자동 재시작. 새 URL이 잡힐 때마다 `update-tunnel-note.applescript`를 호출해 메모장 노트를 갱신함.
- `scripts/update-tunnel-note.applescript` — 메모장(Notes.app)의 "DailyHealth 터널 주소" 노트 본문을 최신 URL로 덮어씀.
- `/tmp/dailyhealth-tunnel-url.txt` — 최신 터널 URL이 항상 저장되는 파일.
- `/tmp/dailyhealth-cloudflared.log` — cloudflared 원본 로그.

## 사용 방법
가장 간단한 방법은 [`scripts/dev-up.sh`](dev-up-script.md)로 백엔드·프론트·터널을 한 번에 띄우는 것 (잠자기 방지까지 자동 포함):
```bash
/Users/june/intellij-workspace/dailyhealth/scripts/dev-up.sh
```
메모장 앱에서 "DailyHealth 터널 주소" 노트 확인 → 폰에서 그 URL로 접속.

터널만 따로 쓰고 싶으면 개별 실행도 가능:
1. 백엔드(8080), 프론트(`npm run dev`, 5173)를 먼저 실행
2. `bash scripts/dev-tunnel.sh` 를 백그라운드로 실행
3. 메모장 앱에서 "DailyHealth 터널 주소" 노트 확인 → 폰에서 그 URL로 접속

## 알림 방식에 대한 참고
처음엔 macOS 알림(배너)으로 새 URL을 알리려 했으나 두 가지 방식 모두 실패함:
- `osascript display notification`: Claude 데스크톱 앱 소속으로 알림이 등록되는데, Claude 앱 자신이 자기 알림을 올리자마자 지워버림 (`log show`로 `usernoted`가 `com.anthropic.claudefordesktop`에 대해 `removeDeliveredAndDisplayedNotifications`를 즉시 호출하는 게 확인됨).
- `terminal-notifier`: 별도 앱 정체성이라 위 문제는 없었지만, `-open` 옵션을 쓰면 알림 자체가 아예 뜨지 않는 재현되는 문제가 있었음 (원인 불명, 이 환경에서 일관되게 재현됨).

최종적으로 **메모장(Notes.app) 노트 자동 갱신** 방식으로 전환 — 알림 센터를 거치지 않아서 훨씬 안정적으로 동작함. 최초 1회 "자동화" 권한(시스템 설정 → 개인정보 보호 및 보안 → 자동화 → Claude → Notes 허용)이 필요할 수 있음.

## 사용 시 주의사항

### 꺼지면 안 되는 것들
- **Mac이 잠자기 모드로 들어가면 터널이 끊김.** `dev-up.sh`로 실행하면 떠 있는 동안 `caffeinate`로 자동으로 잠자기가 방지됨(아래 참고) — 개별 스크립트로 직접 실행할 땐 별도로 잠자기 방지 설정이 필요함.
- 백엔드(8080)·프론트(5173)가 둘 다 계속 떠 있어야 함. 터미널 창을 닫으면 같이 종료됨.
- `dev-tunnel.sh`(또는 `dev-up.sh`)는 Mac을 재부팅해도 자동으로 다시 실행되지 않음 — 재부팅 후 수동으로 다시 실행해야 함.

### 보안 관련
- 이 앱은 **로그인 기능이 없음** (`userId=1` 고정). URL만 알면 누구나 운동 기록을 보고 수정 가능. URL이 무작위 문자열이라 추측은 어렵지만, 링크를 공유하면 그 사람도 접근 가능함.
- `vite.config.ts`에 `allowedHosts: true`가 켜져 있음 — 개발 편의용 설정이며, 실제 서비스로 넘어갈 땐 다시 제한해야 함.
- DB(MySQL, 3307)는 터널에 물려있지 않아 외부에 노출되지 않음 — 프론트(5173)만 터널링하기 때문.

### 터널 자체 특성
- 무료 Quick Tunnel이라 **재시작할 때마다 주소가 바뀜** — 항상 메모장 노트를 확인해야 함.
- Cloudflare 공식 안내로도 "가동시간 보장 없음" — 테스트용이지 프로덕션용이 아님.
- 로컬 개발서버(Vite dev mode)를 그대로 노출하는 것이라 배포판보다 느릴 수 있음.

## Mac 잠자기 방지 설정 (전원 어댑터 연결 시)

### 자동 (추천) — dev-up.sh 사용
[`scripts/dev-up.sh`](dev-up-script.md)는 실행되는 동안 `caffeinate -dis -w $$`를 같이 띄워서 디스플레이/시스템 잠자기를 자동으로 막음. 시스템 설정을 영구적으로 바꾸는 게 아니라 그 스크립트가 살아있는 동안만 적용되는 프로세스 단위 assertion이라, Ctrl+C로 스크립트를 종료하면 자동으로 원래 잠자기 설정으로 복귀함 — 아래 GUI/터미널 설정을 따로 할 필요 없음.

수동으로 특정 프로세스에 대해서만 적용하고 싶다면:
```bash
caffeinate -dis -w <PID>
```

### GUI로 설정 (영구 설정을 원할 때)
1. **시스템 설정(System Settings)** 열기
2. **잠금 화면(Lock Screen)** 또는 **배터리(Battery)** 메뉴로 이동 (macOS 버전에 따라 위치가 다름)
   - macOS Ventura 이후: **잠금 화면** → 하단의 "전원 어댑터에 연결되어 있을 때 화면이 꺼진 후 컴퓨터가 자동으로 잠자기 상태 안 함" 옵션
   - macOS Monterey 이하: **배터리** → **전원 어댑터** 탭 → "컴퓨터를 가능한 자동으로 잠자기 상태로 설정" 체크 해제, 또는 "디스플레이가 꺼져 있을 때 자동으로 잠자기 방지" 체크
3. 설정 후 전원 어댑터를 연결한 상태로 유지

### 터미널 명령으로 설정 (선택)
GUI 대신 터미널에서 직접 설정하고 싶다면 아래 명령을 **직접** 실행하면 됨 (시스템 설정 변경이라 대신 실행해드리지 않음):

```bash
sudo pmset -c sleep 0
```

- `-c`는 "전원 어댑터 연결 시(charger)" 프로필에만 적용한다는 뜻 — 배터리로 구동할 땐 원래대로 잠자기 동작함.
- 다시 원래대로(예: 10분 후 잠자기) 되돌리려면: `sudo pmset -c sleep 10`
- 현재 설정 확인: `pmset -g`
