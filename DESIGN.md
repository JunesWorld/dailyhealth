# DailyHealth - 운동 기록 서비스 설계

---

## 패키지 구조

```
com.ecommerce.dailyhealth
├── domain
│   ├── workout          # 운동 기록 (핵심)
│   ├── routine          # 루틴 저장/불러오기
│   ├── exercise         # 운동 이름 템플릿
│   └── setting          # 캘린더 색상 커스텀
└── global
    ├── common.enums
    ├── config
    └── exception
```

---

## 엔티티 구조 (6개)

```
WorkoutLog (운동 일지 - 하루 단위)
├── id, userId, logDate, startedAt, finishedAt
├── durationSeconds (오운완 시 자동 계산)
├── status: IN_PROGRESS | COMPLETED | REST_DAY
└── totalVolume (무게 × reps × 세트, 잔디 진하기용 캐싱)

WorkoutEntry (일지 안의 개별 운동)
├── id, workoutLogId(FK), exerciseName
├── category: WEIGHT_TRAINING | ...
├── sortOrder (드래그 정렬용)
└── restSeconds (세트 간 휴식 시간)

WorkoutSet (세트별 기록)
├── id, workoutEntryId(FK)
├── setNumber, weightKg, reps
└── isCompleted

Routine (저장된 루틴)
└── id, userId, name

RoutineEntry (루틴 안의 운동 항목)
├── id, routineId(FK), exerciseName, category
├── sortOrder
└── defaultRestSeconds

RoutineSet (루틴 기본 세트값)
├── id, routineEntryId(FK)
└── setNumber, defaultWeightKg, defaultReps
```

> `ExerciseTemplate`(운동명 자유 입력)은 별도 테이블 없이 `exerciseName` 문자열로 관리 — 복잡도 대비 이득이 없음

---

## Enum

| Enum | 값 |
|------|----|
| `WorkoutLogStatus` | `IN_PROGRESS`, `COMPLETED`, `REST_DAY` |
| `ExerciseCategory` | `WEIGHT_TRAINING` (추후 `CARDIO`, `STRETCHING` 확장) |
| `VolumeLevel` | `NONE`, `LOW`, `MEDIUM`, `HIGH`, `VERY_HIGH` (잔디 진하기 5단계) |

---

## API 엔드포인트

### 운동 일지
| Method | URL | 설명 |
|--------|-----|------|
| `POST` | `/api/workout/logs` | 오늘 운동 시작 (`IN_PROGRESS`) |
| `PATCH` | `/api/workout/logs/{logId}/done` | 오운완 → `COMPLETED` + 시간 기록 |
| `PATCH` | `/api/workout/logs/{logId}/rest` | Rest Day 마킹 |
| `GET` | `/api/workout/logs/{logDate}` | 특정 날짜 일지 조회 |
| `GET` | `/api/workout/calendar?year=&month=` | 월별 잔디 데이터 |

### 운동 항목
| Method | URL | 설명 |
|--------|-----|------|
| `POST` | `/api/workout/logs/{logId}/entries` | 운동 항목 추가 |
| `PATCH` | `/api/workout/entries/{entryId}/order` | 순서 변경 (드래그 정렬) |
| `DELETE` | `/api/workout/entries/{entryId}` | 운동 항목 삭제 |

### 세트
| Method | URL | 설명 |
|--------|-----|------|
| `POST` | `/api/workout/entries/{entryId}/sets` | 세트 추가 |
| `PATCH` | `/api/workout/sets/{setId}` | 세트 수정 |
| `DELETE` | `/api/workout/sets/{setId}` | 세트 삭제 |

### 루틴
| Method | URL | 설명 |
|--------|-----|------|
| `POST` | `/api/routines` | 루틴 저장 |
| `GET` | `/api/routines` | 루틴 목록 |
| `POST` | `/api/routines/{routineId}/apply/{logId}` | 루틴 불러오기 |
| `POST` | `/api/routines/from-yesterday/{logId}` | 어제 운동 불러오기 |

### 통계
| Method | URL | 설명 |
|--------|-----|------|
| `GET` | `/api/stats/frequency?range=WEEK\|MONTH\|YEAR` | 운동 빈도 그래프 데이터 |
| `GET` | `/api/stats/exercise/{exerciseName}?range=` | 볼륨 / 추정 1RM 성장 그래프 데이터 |

---

## DB 스키마

총 6테이블, 물리 FK 제약 없음 (JPA 논리 관계로만 관리)

### workout_log
| 컬럼 | 타입 | 설명 |
|------|------|------|
| id | BIGINT PK | |
| user_id | BIGINT | |
| log_date | DATE | 운동 날짜 |
| started_at | DATETIME | 운동 시작 시각 |
| finished_at | DATETIME | 오운완 시각 |
| duration_seconds | INT | 총 수행 시간 (자동 계산) |
| status | VARCHAR | `IN_PROGRESS` / `COMPLETED` / `REST_DAY` |
| total_volume | BIGINT | 총 볼륨 캐싱 (잔디 진하기용) |
| created_at | DATETIME | |
| updated_at | DATETIME | |

### workout_entry
| 컬럼 | 타입 | 설명 |
|------|------|------|
| id | BIGINT PK | |
| workout_log_id | BIGINT | workout_log.id 참조 |
| exercise_name | VARCHAR | 운동명 (자유 입력) |
| category | VARCHAR | `WEIGHT_TRAINING` 등 |
| sort_order | INT | 드래그 정렬 순서 |
| rest_seconds | INT | 세트 간 휴식 시간 (초) |
| created_at | DATETIME | |

### workout_set
| 컬럼 | 타입 | 설명 |
|------|------|------|
| id | BIGINT PK | |
| workout_entry_id | BIGINT | workout_entry.id 참조 |
| set_number | INT | 세트 번호 |
| weight_kg | DECIMAL(6,2) | 무게 (kg) |
| reps | INT | 횟수 |
| is_completed | BOOLEAN | 세트 완료 여부 |
| created_at | DATETIME | |

### routine
| 컬럼 | 타입 | 설명 |
|------|------|------|
| id | BIGINT PK | |
| user_id | BIGINT | |
| name | VARCHAR | 루틴 이름 (예: A루틴) |
| created_at | DATETIME | |
| updated_at | DATETIME | |

### routine_entry
| 컬럼 | 타입 | 설명 |
|------|------|------|
| id | BIGINT PK | |
| routine_id | BIGINT | routine.id 참조 |
| exercise_name | VARCHAR | 운동명 |
| category | VARCHAR | |
| sort_order | INT | |
| default_rest_seconds | INT | 기본 휴식 시간 |
| created_at | DATETIME | |

### routine_set
| 컬럼 | 타입 | 설명 |
|------|------|------|
| id | BIGINT PK | |
| routine_entry_id | BIGINT | routine_entry.id 참조 |
| set_number | INT | |
| default_weight_kg | DECIMAL(6,2) | 기본 무게 |
| default_reps | INT | 기본 횟수 |
| created_at | DATETIME | |

---

## 1RM 계산 공식

**Epley 공식** (헬스 커뮤니티 표준)

```
1RM = 무게(kg) × (1 + 횟수 / 30)
```

> 중간 rep 범위(3~10회)에서 정확도가 가장 높음
