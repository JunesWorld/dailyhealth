# 개발 서버 한 번에 띄우기 — dev-up.sh

## 개요
백엔드(8080) + 프론트(5173) + Cloudflare 터널을 한 번에 띄우고, **Ctrl+C 한 번으로 셋 다 같이 정리**하는 스크립트. 지금까지는 각각을 따로 실행하다 보니 백그라운드 프로세스가 세션 종료 시 같이 안 죽고 남거나(고아 프로세스), 반대로 일부만 죽고 일부는 계속 떠 있는 상태가 반복됐음 — 이 스크립트는 iTerm에서 사장님이 직접 실행/종료하는 하나의 프로세스 그룹으로 묶어서 그 문제를 없앰.

## 사용법

```bash
/Users/june/intellij-workspace/dailyhealth/scripts/dev-up.sh
```

터널 없이 로컬만 띄우고 싶을 때:

```bash
NO_TUNNEL=1 /Users/june/intellij-workspace/dailyhealth/scripts/dev-up.sh
```

## 동작 순서
0. **잠자기 방지** — `caffeinate -dis -w $$`를 백그라운드로 띄워서, 이 스크립트가 살아있는 동안 Mac이 디스플레이/시스템 잠자기에 안 들어가게 함. 시스템 설정을 건드리는 게 아니라 프로세스 단위 assertion이라 스크립트가 끝나면(Ctrl+C 등) 자동으로 해제됨 — 별도 정리 코드 불필요.
1. **백엔드** (`./gradlew bootRun`)을 백그라운드로 실행하고, `http://localhost:8080`이 응답할 때까지 최대 90초 대기
   - 90초 안에 안 뜨거나 기동 중 죽으면 로그(`/tmp/dailyhealth-backend.log`) 마지막 40줄을 보여주고 중단
2. 백엔드가 준비되면 **터널** (`scripts/dev-tunnel.sh`)을 백그라운드로 실행 (`NO_TUNNEL=1`이면 건너뜀)
   - 터널 URL은 메모장 앱의 "DailyHealth 터널 주소" 노트에 자동 갱신됨 (자세한 내용은 [mobile-testing-tunnel.md](mobile-testing-tunnel.md) 참고)
3. **프론트** (`npm run dev`)를 포그라운드로 실행 — 터미널에 Vite 로그가 그대로 보임

## 종료
프론트가 포그라운드에 떠 있는 상태에서 **Ctrl+C**를 누르면:
- `caffeinate` (잠자기 방지 해제, 원래 전원 설정으로 자동 복귀)
- 터널 프로세스(`dev-tunnel.sh` + 그 안의 `cloudflared`)
- 백엔드 프로세스

전부 같이 정리됨 (`trap cleanup INT TERM EXIT`로 처리).

## 로그 위치
| 대상 | 경로 |
|---|---|
| 백엔드 | `/tmp/dailyhealth-backend.log` |
| 터널 래퍼 | `/tmp/dailyhealth-tunnel-wrapper.log` |
| cloudflared 원본 | `/tmp/dailyhealth-cloudflared.log` |
| 프론트 | 터미널에 직접 출력 (별도 로그 파일 없음) |

## 참고
- 포트 5173이 이미 다른 프로세스에 점유돼 있으면 Vite가 자동으로 5174 등 다른 포트로 올라가는데, 이러면 터널(`dev-tunnel.sh`)이 여전히 5173만 바라보고 있어서 터널이 죽은 포트를 가리키게 됨. 스크립트 실행 전에 `lsof -nP -iTCP:5173 -sTCP:LISTEN`으로 남아있는 프로세스가 없는지 확인하는 게 안전함.
- 백엔드/프론트/터널을 개별로 직접 실행하던 기존 방식(`./gradlew bootRun`, `npm run dev`, `scripts/dev-tunnel.sh` 각각 실행)도 여전히 그대로 가능함 — 이 스크립트는 그걸 한데 묶은 편의 스크립트일 뿐임.
