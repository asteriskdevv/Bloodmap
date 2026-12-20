# 앱 모델
## 사용자
### User
| 필드 | 타입 | Null 허용 여부 | 설명 |
| --- | --- | --- | --- |
| id | Long | X | 데이터베이스에서 사용자를 식별하기 위한 내부 ID |
| name | String | X | 사용자 이름 |
| role | Enum | X | 사용자의 역할을 나타내며, `AccountModels` 인터페이스의 `role` 프로퍼티를 오버라이드함 |
| staffApplication | Enum | O | 값이 존재하는 경우 스태프 신청 상태를 나타내며, `PENDING`, `REJECTED`, `APPROVED` 중 하나의 값을 가짐. 값이 없는 경우 스태프 신청 이력이 없음 |

### Staff
| 필드 | 타입 | Null 허용 여부 | 설명 |
| --- | --- | --- | --- |
| id | Long | X | 데이터베이스에서 사용자를 식별하기 위한 내부 ID |
| name | String | X | 사용자 이름 |
| role | Enum | X | 사용자의 역할을 나타내며, `AccountModels` 인터페이스의 `role` 프로퍼티를 오버라이드함 |
| assignedMarkerName | String | O | 값이 존재하는 경우 스태프에게 배정된 마커(헌혈 장소)의 이름을 나타냄. 값이 없는 경우 배정된 마커가 없음 |

### Admin
| 필드 | 타입 | Null 허용 여부 | 설명 |
| --- | --- | --- | --- |
| id | Long | X | 데이터베이스에서 사용자를 식별하기 위한 내부 ID |
| name | String | X | 사용자 이름 |
| role | Enum | X | 사용자의 역할을 나타내며, `AccountModels` 인터페이스의 `role` 프로퍼티를 오버라이드함 |

## 마커
### Marker
| 필드 | 타입 | Null 허용 여부 | 설명 |
| --- | --- | --- | --- |
| id | Long | X | 마커를 식별하기 위한 내부 ID |
| name | String | X | 마커 이름 |
| lat | Double | X | 마커의 위도. Google Maps에서 사용하기 위해 `toLatLng()`를 통해 LatLng 객체로 변환됨 |
| lng | Double | X | 마커의 경도. Google Maps에서 사용하기 위해 `toLatLng()`를 통해 LatLng 객체로 변환됨 |
| shortages | Set<`BloodType`> | X | 해당 마커에 등록된 부족 혈액형 태그의 집합. 비어 있는 경우 부족 혈액형이 없음 |  

## 헌혈
### Donation
| 필드 | 타입 | Null 허용 여부 | 설명 |
| --- | --- | --- | --- |
| id | Long | X | 헌혈 예약을 식별하기 위한 내부 ID |
| donorName | String | X | 헌혈자 이름|
| donorBloodType | Enum | O | 헌혈자의 혈액형. 값이 없는 경우 헌혈이 진행되지 않음 |
| donatedAt | Instant | O | 실제 헌혈이 이루어진 시각. 값이 없는 경우 헌혈이 진행되지 않음 |
| markerId | Long | X | 헌혈 예약이 이루어진 마커를 식별하기 위한 내부 ID |
| donationStatus | Enum | X | 헌혈 예약의 상태 |
| scheduledAt | Instant | X | 예약된 헌혈 일시 |

## 공지사항
### Announcement
| 필드 | 타입 | Null 허용 여부 | 설명 |
| --- | --- | --- | --- |
| id | Long | X | 공지사항을 식별하기 위한 내부 ID |
| title | String | X | 공지사항 제목 |
| content | String | X | 공지사항 본문 |
| createdAt | Instant | X | 공지사항 작성 일시 |
| createdBy | String | X | 공지사항을 작성한 관리자 이름 |

## Enums
| 타입 | 값 |
| --- | --- |
| Role | USER, STAFF, ADMIN |
| StaffApplication | PENDING, REJECTED, APPROVED |
| DonationStatus | PENDING, CANCELLED, NOT_SHOWN, DONE |
| BloodType | A_POS, B_POS, O_POS, AB_POS, A_NEG, B_NEG, O_NEG, AB_NEG |