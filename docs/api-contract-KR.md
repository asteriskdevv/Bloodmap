# API 계약

### 계정
| 메서드 | 경로 | 요청 본문 | 응답 |
| --- | --- | --- | --- |
| GET | `/me` | | `UserResponse`, 200 |
| GET | `/me/donations` | | `DonationResponse[]`, 200 |
| POST | `/me/staff-application` | | 204 |
| PUT | `/me/assigned-marker` | `AssignedMarkerRequest` | 204 |
| DELETE | `/me/assigned-marker` | | 204 |
| GET | `/users?staffApplication={StaffApplication}` | | `UserResponse[]`, 200 |
| PATCH | `/users/{id}` | `UserUpdateRequest` | 204 |

### 마커
| 메서드 | 경로 | 요청 본문 | 응답 |
| --- | --- | --- | --- |
| POST | `/markers` | `MarkerRequest` | `MarkerResponse`, 201 |
| GET | `/markers/{id}` | | `MarkerResponse`, 200 |
| GET | `/markers?shortages={BloodType}` | | `MarkerResponse[]`, 200 |
| GET | `/markers/{id}/donations?date={LocalDate}&zone={ZoneId}` | | `DonationResponse[]`, 200 |
| PUT | `/markers/{id}` | `MarkerRequest` | `MarkerResponse`, 200 |
| PUT | `/markers/{id}/shortages` | `ShortageRequest` | 204 |
| DELETE | `/markers/{id}` | | 204 |

### 헌혈
| 메서드 | 경로 | 요청 본문 | 응답 |
| --- | --- | --- | --- |
| POST | `/donations` | `DonationCreateRequest` | `DonationResponse`, 201 |
| DELETE | `/donations/{id}` | | 204 |
| PATCH | `/donations/{id}` | `DonationUpdateRequest` | `DonationResponse`, 200 |

### 공지사항
| 메서드 | 경로 | 요청 본문 | 응답 |
| --- | --- | --- | --- |
| POST | `/announcements` | `AnnouncementRequest` | `AnnouncementResponse`, 201 |
| DELETE | `/announcements/{id}` | | 204 |
| GET | `/announcements` | | `AnnouncementResponse[]`, 200 | 

## DTO 스키마

### 사용자 DTO
- `UserUpdateRequest`: applicationDecision
- `UserResponse`: User.id, User.name, User.role, User.staffApplication, User.assignedMarker.name
- `AssignedMarkerRequest`: Marker.id

### 마커 DTO
- `MarkerRequest`: Marker.name, Marker.lat, Marker.lng
- `MarkerResponse`: Marker.id, Marker.name, Marker.lat, Marker.lng, Marker.shortages
- `ShortageRequest`: Marker.shortages

### 헌혈 DTO
- `DonationCreateRequest`: Marker.id, Donation.scheduledAt
- `DonationUpdateRequest`: Donation.donationStatus, Donation.donorBloodType, Donation.donatedAt
- `DonationResponse`: Donation.id, Marker.id, Donation.donorName(User.name), Donation.donationStatus, Donation.donorBloodType, Donation.scheduledAt, Donation.donatedAt

### 공지사항 DTO
- `AnnouncementRequest`: Announcement.title, Announcement.content
- `AnnouncementResponse`: Announcement.id, Announcement.title, Announcement.content, Announcement.createdAt, Announcement.createdBy(User.name)

## 권한
- 모든 엔드포인트는 유효한 ID 토큰을 요구합니다.
- `모두`는 역할에 관계없이 인증된 모든 사용자를 의미합니다.

| 엔드포인트 | 접근 권한 |
| --- | --- |
| `GET /me` | 모두 |
| `GET /me/donations` | 모두 |
| `POST /markers` | 관리자 |
| `PUT /markers/{id}` | 관리자 |
| `DELETE /markers/{id}` | 관리자 |
| `PUT /markers/{id}/shortages` | 해당 마커에 배정된 스태프 |
| `GET /markers/{id}/donations` | 해당 마커에 배정된 스태프 |
| `GET /markers` | 모두 |
| `GET /markers/{id}` | 모두 |
| `POST /donations` | 일반 사용자 |
| `PATCH /donations/{id}` | 해당 헌혈 예약의 마커에 배정된 스태프 |
| `DELETE /donations/{id}` | 해당 예약을 신청한 일반 사용자 본인 |
| `PUT, DELETE /me/assigned-marker` | 스태프 |
| `POST /me/staff-application` | 일반 사용자 |
| `GET /users` | 관리자 |
| `PATCH /users/{id}` | 관리자 |
| `POST /announcements` | 관리자 |
| `DELETE /announcements/{id}` | 관리자 |
| `GET /announcements` | 모두 |

## 규칙 및 예외 조건
- 모든 오류 응답은 HTTP 상태 코드와 함께 `application/problem+json` 형식의 Problem Detail을 반환합니다.
- 애플리케이션에서 직접 정의한 오류는 실패 원인을 식별할 수 있는 고유한 `type`을 포함합니다.
- 오류의 `title`에는 해당 HTTP 상태 코드의 기본 설명을 사용합니다.
- 요청을 파싱하거나 유효성을 검증하는 과정에서 발생한 오류는 `400 BAD REQUEST`를 반환하며 별도로 정의된 `type`을 포함하지 않을 수 있습니다.
- `Authorization` 헤더에 Bearer 토큰이 없거나 유효하지 않은 토큰이 전달된 경우 `401 UNAUTHORIZED`를 반환합니다.

### 예외 종류
#### **400 BAD REQUEST**
- `user-invalid-decision`
- `donation-status-misassignment`
- `donation-insufficient-request`

#### **403 FORBIDDEN**
- `user-incorrect-role`
- `user-not-assigned`
- `user-name-required`
- `marker-incorrect-reference`
- `donation-incorrect-user-reference`
- `donation-incorrect-assignment`

#### **404 NOT FOUND**
- `user-not-found`
- `marker-not-found`
- `donation-not-found`
- `announcement-not-found`

#### **409 CONFLICT**
- `user-already-applied-or-approved`
- `user-already-assigned`
- `user-already-staff-or-admin`
- `user-not-applied-or-approved`
- `marker-already-exists`
- `donation-already-pending`
- `donation-already-processed`

### 계정
- 각 엔드포인트에서 허용하지 않는 역할의 사용자가 접근하는 경우 `user-incorrect-role`을 반환합니다.

#### `PATCH /users/{id}`
- 대상 사용자의 `staffApplication`이 `PENDING`이 아닌 경우 `user-not-applied-or-approved`를 반환합니다.
- 대상 사용자의 `role`이 `USER`가 아닌 경우 `user-already-staff-or-admin`을 반환합니다.
- `UserUpdateRequest`의 `applicationDecision`이 `PENDING`인 경우 `user-invalid-decision`을 반환합니다.
- 주어진 ID에 해당하는 사용자가 존재하지 않는 경우 `user-not-found`를 반환합니다.
- 승인 시 대상 사용자의 `role`을 `STAFF`로, `staffApplication`을 `APPROVED`로 변경합니다.
- 거절 시 대상 사용자의 `role`은 `USER`로 유지되며, `staffApplication`을 `REJECTED`로 변경합니다.

#### `POST /me/staff-application`
- 사용자에게 이미 `PENDING` 상태의 스태프 신청이 존재하는 경우 `user-already-applied-or-approved`를 반환합니다.

#### `GET /me`
- 데이터베이스에 사용자 계정을 프로비저닝하기 위해 이메일 및 비밀번호를 통한 회원가입 이후, 또는 Google 계정을 통한 로그인 및 회원가입 이후에 자동으로 호출됩니다.
- 사용자의 이름이 제공되지 않은 경우(`null`), `user-name-required`를 반환합니다.
- 사용자가 이미 존재하고 JWT의 `name` 클레임과 데이터베이스에 저장된 이름이 다른 경우, JWT의 `name` 클레임을 기준으로 데이터베이스의 이름을 갱신합니다.
- `admin_email` 설정은 최초 계정 프로비저닝 시에만 적용되며, 기존 사용자의 역할에는 영향을 주지 않습니다.

#### `PUT /me/assigned-marker`
- 사용자에게 이미 배정된 마커가 있는 경우 `user-already-assigned`를 반환합니다.
- 요청으로 전달된 ID에 해당하는 마커가 존재하지 않는 경우 `marker-not-found`를 반환합니다.
- `markerId`가 양수가 아닌 경우 `400 BAD REQUEST`를 반환합니다.

#### `GET /users?staffApplication=`
- `staffApplication` 파라미터는 필수이며, 제공되지 않은 경우 `400 BAD REQUEST`를 반환합니다.

#### `GET /me/donations`
- 사용자의 모든 헌혈 예약 및 내역을 `scheduledAt` 기준 오름차순으로 반환합니다.

#### `DELETE /me/assigned-marker`
- 사용자에게 배정된 마커가 없는 경우 `user-not-assigned`를 반환합니다.

### 마커
- 모든 HTTP 메서드의 처리 대상에서 `deletedAt`이 `null`이 아닌 마커를 제외합니다.
- 삭제된 마커의 ID로 조회하는 경우 `marker-not-found`를 반환합니다.
- 각 엔드포인트에서 허용하지 않는 역할의 사용자가 접근하는 경우 `user-incorrect-role`을 반환합니다.

#### `GET /markers?shortages={BloodType}`
- `shortages` 파라미터는 선택 사항이며, 지정하지 않은 경우 모든 마커의 목록을 반환합니다.
- 여러 혈액형을 지정하는 경우 쉼표(`,`)로 구분할 수 있으며, 지정된 혈액형 중 하나라도 부족한 마커를 반환합니다.
- 조회 조건에 부합하는 마커가 없는 경우 `200 OK`와 함께 빈 목록을 반환합니다.
- `shortages` 쿼리 파라미터를 반복하여 여러 혈액형을 지정할 수도 있습니다. 예를 들어 `?shortages=A_POS&shortages=B_POS`로 요청하는 경우 A+ 또는 B+ 혈액형이 부족한 마커를 반환합니다.

#### `PUT /markers/{id}/shortages`
- 사용자 본인에게 배정되지 않은 마커에 접근하는 경우 `marker-incorrect-reference`를 반환합니다.
- 사용자에게 배정된 마커가 없는 경우 `user-not-assigned`를 반환합니다.
  
#### `POST /markers`
- 동일한 이름의 마커가 이미 존재하는 경우 `marker-already-exists`를 반환합니다.
- 위도가 +-90도 또는 경도가 +-180도의 범위를 벗어나는 경우 `400 BAD REQUEST`를 반환합니다.
- 마커 이름이 비어 있거나 공백으로만 이루어져 있거나, 100자를 초과하는 경우 `400 BAD REQUEST`를 반환합니다.
- 문자열 필드의 앞뒤 공백을 제거합니다.

#### `PUT /markers/{id}`
- 수정 대상 이외에 동일한 이름의 마커가 이미 존재하는 경우 `marker-already-exists`를 반환합니다.
- 위도가 +-90도 또는 경도가 +-180도의 범위를 벗어나는 경우 `400 BAD REQUEST`를 반환합니다.
- 마커 이름이 비어 있거나 공백으로만 이루어져 있거나, 100자를 초과하는 경우 `400 BAD REQUEST`를 반환합니다.
- 문자열 필드의 앞뒤 공백을 제거합니다.

#### `GET /markers/{id}/donations`
- 파라미터가 제공되지 않았거나 유효하지 않은 경우 `400 BAD REQUEST`를 반환합니다.
- 사용자 본인에게 배정되지 않은 마커에 접근하는 경우 `marker-incorrect-reference`를 반환합니다.
- 사용자에게 배정된 마커가 없는 경우 `user-not-assigned`를 반환합니다.
- 조회된 헌혈 예약이 없는 경우 `200 OK`와 함께 빈 목록을 반환합니다.
- 전달받은 날짜와 시간대를 기준으로 해당 날짜의 0시부터 다음 날 0시 직전까지의 헌혈 예약을 반환합니다.
- `scheduledAt` 기준 오름차순으로 정렬하여 반환합니다.

#### `DELETE /markers/{id}`
- 해당 마커에 배정된 스태프가 있는 경우 배정을 해제하고 마커의 이름을 `{name}_deleted_{deletedAt}` 형식으로 변경합니다.

### 헌혈
- 각 엔드포인트에서 허용하지 않는 역할의 사용자가 접근하는 경우 `user-incorrect-role`을 반환합니다.
- 서버는 2시간마다 `PENDING` 상태의 헌혈 예약을 확인하며, `scheduledAt`을 기준으로 2시간의 유예기간이 지난 예약을 자동으로 취소합니다.

#### `POST /donations`
- `markerId`가 양수가 아니거나 `scheduledAt`이 과거의 시점인 경우 `400 BAD REQUEST`를 반환합니다.
- 사용자에게 이미 `PENDING` 상태의 헌혈 예약이 존재하는 경우 `donation-already-pending`을 반환합니다.
- 요청으로 전달된 ID에 해당하는 마커가 존재하지 않는 경우 `marker-not-found`를 반환합니다.

#### `PATCH /donations/{id}`
- 주어진 ID에 해당하는 헌혈 예약이 존재하지 않는 경우 `donation-not-found`를 반환합니다.
- 헌혈 상태를 `CANCELLED`, `NOT_SHOWN`, `DONE` 중 하나로 변경합니다.
- `staff.assignedMarker.id`와 `marker.id`가 일치하지 않는 경우 `donation-incorrect-assignment`를 반환합니다.
- `DonationUpdateRequest`를 통해 전달된 헌혈 상태가 `PENDING`인 경우, `donation-status-misassignment`를 반환합니다.
- `donationStatus`가 `DONE`이지만 다른 필수 필드가 누락된 경우 `donation-insufficient-request`를 반환합니다.
- `donationStatus`가 `DONE`인 경우 `donorBloodType`과 `donatedAt`은 필수입니다. `NOT_SHOWN` 또는 `CANCELLED`인 경우, 두 필드 모두 `null`로 설정합니다.

#### `DELETE /donations/{id}`
- 주어진 ID에 해당하는 헌혈 예약이 존재하지 않는 경우 `donation-not-found`를 반환합니다.
- 헌혈 상태를 `CANCELLED`로 변경합니다.
- 헌혈 상태가 `PENDING`이 아닌 경우 `donation-already-processed`를 반환합니다.
- `user.id`와 `donor.id`가 일치하지 않는 경우 `donation-incorrect-user-reference`를 반환합니다.

### 공지사항
- 각 엔드포인트에서 허용하지 않는 역할의 사용자가 접근하는 경우 `user-incorrect-role`을 반환합니다.

#### `POST /announcements`
- 제목이 비어 있거나 공백으로만 이루어져 있거나, 100자를 초과하는 경우 `400 BAD REQUEST`를 반환합니다.
- 본문이 비어 있거나 공백으로만 이루어져 있거나, 300자를 초과하는 경우 `400 BAD REQUEST`를 반환합니다.
- 문자열 필드의 앞뒤 공백을 제거합니다.

#### `GET /announcements`
- `createdAt`을 기준으로 가장 최근에 작성된 공지사항부터 내림차순으로 반환합니다.
- 조회된 공지사항이 없는 경우 `200 OK`와 함께 빈 목록을 반환합니다.

#### `DELETE /announcements/{id}`
- 주어진 ID에 해당하는 공지사항이 존재하지 않는 경우 `announcement-not-found`를 반환합니다.
- 앞서 설명된 다른 DELETE 요청과 달리 데이터베이스에서 해당 기록을 실제로 삭제합니다.