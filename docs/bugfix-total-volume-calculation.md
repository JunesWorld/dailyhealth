# 총 볼륨 계산 버그 — 미완료 세트 포함 문제

## 상태
수정 완료 (2026-07-14)

## 증상
계산 공식(무게 × 횟수, 세트 합산) 자체는 맞지만, 세트의 "완료" 체크 여부와 무관하게 전부 합산되고 있었음. `WorkoutSet.isCompleted` 필드가 존재함에도 볼륨 계산에서 필터링에 쓰이지 않음.

## DB 검증 결과

| 날짜 | 상태 | 저장된 총볼륨 | 전체 세트 합산 | 완료 체크된 세트만 합산 | 미체크 세트 |
|---|---|---|---|---|---|
| 7/12 | 진행중(IN_PROGRESS) | 3,850kg | 3,850kg | 330kg | 12개 |
| 7/13 | 완료 | 3,850kg | 3,850kg | 3,850kg | 0개 |

7/12 로그는 아직 "오운완"을 누르지 않은 진행 중인 운동인데, 세트 12개를 체크(완료)하지 않았음에도 총 볼륨이 이미 3,850kg으로 계산되어 있었음. 실제로 완료한 건 330kg어치뿐.

## 원인
- `WorkoutService.recalculateTotalVolume()` — 세트를 추가하기만 하면(체크 여부 상관없이) 바로 총 볼륨에 반영
- `StatsService.getExerciseChart()` (`WorkoutSetRepository.findByUserIdAndExerciseName`) — 볼륨/1RM 계산도 동일하게 완료 여부 미필터링
- `WorkoutService.updatePersonalRecord()` — 최고기록(1RM) 갱신도 미완료 세트 기준으로 수행됨

## 영향 범위
- 총 볼륨 배지 (운동일지 상단)
- 캘린더 잔디 진하기 (`VolumeLevel`)
- 통계 탭 볼륨/1RM 차트
- 1RM 최고기록(PR) 계산

## 수정 내용
- [`WorkoutService.java:186`](../src/main/java/com/ecommerce/dailyhealth/domain/workout/service/WorkoutService.java) `recalculateTotalVolume()` — 완료 체크된(`isCompleted = true`) 세트만 합산하도록 필터 추가
- [`WorkoutService.java:172`](../src/main/java/com/ecommerce/dailyhealth/domain/workout/service/WorkoutService.java) `updatePersonalRecord()` — 체크 안 된 세트는 최고기록 갱신 대상에서 제외
- [`WorkoutSetRepository.java:17`](../src/main/java/com/ecommerce/dailyhealth/domain/workout/repository/WorkoutSetRepository.java) — 통계 조회 쿼리에 `is_completed = true` 조건 추가

## 기존 데이터 보정
DB에 캐시돼 있던 `workout_log.total_volume` 값을 완료된 세트 기준으로 전부 재계산함 (7/12 진행중 로그: 3,850kg → 330kg으로 정정). PR(자기 기록) 플래그는 기존 데이터가 이미 전부 완료된 세트 기준이라 별도 보정 불필요했음.
