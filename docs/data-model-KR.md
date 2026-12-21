# 데이터 모델
가독성을 위해 외래 키는 볼드체로 표시되었습니다.
각 Enum에서 허용하는 값은 하단의 Enum 항목에 정리되어 있습니다.

## 사용자 (Users)
| 필드 | 데이터 타입 | 키 타입 | Null 허용 여부 | 설명 | 제약 |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | 기본 키 | X | 사용자를 식별하기 위한 내부 ID | |
| firebase_uid | Varchar(128) | 고유 키 | X | Firebase에서 발급한 사용자 식별자 | |
| name | Varchar(100)| 일반 속성 | X | 사용자 이름 | |
| staff_application | Varchar(255) | 일반 속성 | O | 스태프 신청 상태를 표현하는 Enum 값. 문자열로 저장됨 | Enum에서 허용하는 값만을 가짐 |
| role | Varchar(255) | 일반 속성 | X | 사용자의 역할 상태를 표현하는 Enum 값. 문자열로 저장됨 | Enum에서 허용하는 값만을 가짐 |
| **assigned_marker_id** | Bigint | 외래 키 | O | 사용자에게 배정된 마커를 식별하기 위한 마커 ID | |
| deleted_at | Timestamp with time zone | 일반 속성 | O | 논리삭제가 이루어진 시각 | |

## 마커 (Markers)
| 필드 | 데이터 타입 | 키 타입 | Null 허용 여부 | 설명 | 제약 |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | 기본 키 | X | 마커를 식별하기 위한 내부 ID | |
| name | Varchar(150) | 고유 키 | X | 마커 이름 | 마커 삭제 시 이름을 `{name}_deleted_{deleted_at}` 형식으로 변경 |
| lat | Double precision | 일반 속성 | X | 마커의 위도 | DTO에서 -90도 이상 90도 이하의 범위인지 검증됨 |
| lng | Double precision | 일반 속성 | X | 마커의 경도 | DTO에서 -180도 이상 180도 이하의 범위인지 검증됨 |
| deleted_at | Timestamp with time zone | 일반 속성 | O | 논리삭제가 이루어진 시각 | |

## 마커별 부족 혈액형 (MarkerBloodShortages)
| 필드 | 데이터 타입 | 키 타입 | Null 허용 여부 | 설명 | 제약 |
| --- | --- | --- | --- | --- | --- |
| **marker_id** | Bigint | 외래 키, 고유 키(marker_id, blood_type) | X | 부족 혈액형 태그가 등록된 마커의 ID | |
| blood_type | Varchar(255) | 고유 키(marker_id, blood_type) | O | 부족 혈액형을 표현하는 Enum 값. 문자열로 저장됨 | Enum에서 허용하는 값만을 가짐 |

## 헌혈
| 필드 | 데이터 타입 | 키 타입 | Null 허용 여부 | 설명 | 제약 |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | 기본 키 | X | 헌혈 예약을 식별하기 위한 내부 ID | |
| **donor_id** | Bigint | 외래 키 | X | 헌혈을 신청한 사용자의 ID | |
| **donated_marker_id** | Bigint | 외래 키 | X | 헌혈 예약이 이루어진 마커의 ID | |
| donor_blood_type | Varchar(255) | 일반 속성 | O | 헌혈자의 혈액형. `donation_status`가 `DONE` 인 경우에만 값을 가지며 그 외의 경우 NULL. 문자열로 저장됨 | Enum에서 허용하는 값만을 가짐 |
| donated_at | Timestamp with time zone | 일반 속성 | O | 실제 헌혈이 이루어진 시각. `donation_status`가 `DONE` 일 경우에만 값을 가지며 그 외의 경우 NULL | |
| scheduled_at | Timestamp with time zone | 일반 속성 | X | 예약된 헌혈 일시 | |
| **recorded_by** | Bigint | 외래 키 | O | 헌혈 결과를 기록한 스태프의 ID. `donation_status`가 `DONE` 일 경우에만 값을 가지며 그 외의 경우 NULL | |
| donation_status | Varchar(255) | 일반 속성 | X | 헌혈 예약의 상태를 나타내는 Enum 값. 예약 취소 시 `CANCELLED`로 변경됨 | Enum에서 허용하는 값만을 가짐 |

## 공지사항
| 필드 | 데이터 타입 | 키 타입 | Null 허용 여부 | 설명 | 제약 |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | 기본 키 | X | 공지사항을 식별하기 위한 내부 ID | |
| title | Varchar(100) | 일반 속성 | X | 공지사항 제목 | |
| content | Varchar(300) | 일반 속성 | X | 공지사항 본문 | |
| created_at | Timestamp with time zone | 일반 속성 | X | 공지사항 작성 일시 | |
| **created_by** | Bigint | 외래 키 | X | 공지사항을 작성한 관리자의 ID | |

# 기타
## Enums
| 타입 | 값 |
| --- | --- |
| role | USER, STAFF, ADMIN |
| staff_application | PENDING, REJECTED, APPROVED |
| donation_status | PENDING, CANCELLED, NOT_SHOWN, DONE |
| donor_blood_type | A_POS, B_POS, O_POS, AB_POS, A_NEG, B_NEG, O_NEG, AB_NEG |