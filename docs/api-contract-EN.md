# API Contract

### Accounts
| Method | Path | Body | Response |
| --- | --- | --- | --- |
| GET | `/me` | | `UserResponse`, 200 |
| GET | `/me/donations` | | `DonationResponse[]`, 200 |
| POST | `/me/staff-application` | | 204 |
| PUT | `/me/assigned-marker` | `AssignedMarkerRequest` | 204 |
| DELETE | `/me/assigned-marker` | | 204 |
| GET | `/users?staffApplication={StaffApplication}` | | `UserResponse[]`, 200 |
| PATCH | `/users/{id}` | `UserUpdateRequest` | 204 |

### Markers
| Method | Path | Body | Response |
| --- | --- | --- | --- |
| POST | `/markers` | `MarkerRequest` | `MarkerResponse`, 201 |
| GET | `/markers/{id}` | | `MarkerResponse`, 200 |
| GET | `/markers?shortages={BloodType}` | | `MarkerResponse[]`, 200 |
| GET | `/markers/{id}/donations?date={LocalDate}&zone={ZoneId}` | | `DonationResponse[]`, 200 |
| PUT | `/markers/{id}` | `MarkerRequest` | `MarkerResponse`, 200 |
| PUT | `/markers/{id}/shortages` | `ShortageRequest` | 204 |
| DELETE | `/markers/{id}` | | 204 |

### Donations
| Method | Path | Body | Response |
| --- | --- | --- | --- |
| POST | `/donations` | `DonationCreateRequest` | `DonationResponse`, 201 |
| DELETE | `/donations/{id}` | | 204 |
| PATCH | `/donations/{id}` | `DonationUpdateRequest` | `DonationResponse`, 200 |

### Announcements
| Method | Path | Body | Response |
| --- | --- | --- | --- |
| POST | `/announcements` | `AnnouncementRequest` | `AnnouncementResponse`, 201 |
| DELETE | `/announcements/{id}` | | 204 |
| GET | `/announcements` | | `AnnouncementResponse[]`, 200 | 

## DTO Schema

### DTO User
- `UserUpdateRequest`: applicationDecision
- `UserResponse`: User.id, User.name, User.role, User.staffApplication, User.assignedMarker.name
- `AssignedMarkerRequest`: Marker.id

### DTO Marker
- `MarkerRequest`: Marker.name, Marker.lat, Marker.lng
- `MarkerResponse`: Marker.id, Marker.name, Marker.lat, Marker.lng, Marker.shortages
- `ShortageRequest`: Marker.shortages

### DTO Donation
- `DonationCreateRequest`: Marker.id, Donation.scheduledAt
- `DonationUpdateRequest`: Donation.donationStatus, Donation.donorBloodType, Donation.donatedAt
- `DonationResponse`: Donation.id, Marker.id, Donation.donorName(User.name), Donation.donationStatus, Donation.donorBloodType, Donation.scheduledAt, Donation.donatedAt

### DTO Announcement
- `AnnouncementRequest`: Announcement.title, Announcement.content
- `AnnouncementResponse`: Announcement.id, Announcement.title, Announcement.content, Announcement.createdAt, Announcement.createdBy(User.name)

## Permissions
- All Endpoints require a valid ID token.
- ANYONE is an authenticated user regardless of their role.

| Endpoint | Who |
| --- | --- |
| `GET /me` | ANYONE |
| `GET /me/donations` | ANYONE |
| `POST /markers` | ADMIN |
| `PUT /markers/{id}` | ADMIN |
| `DELETE /markers/{id}` | ADMIN |
| `PUT /markers/{id}/shortages` | STAFF assigned to that marker |
| `GET /markers/{id}/donations` | STAFF assigned to that marker |
| `GET /markers` | ANYONE |
| `GET /markers/{id}` | ANYONE |
| `POST /donations` | USER |
| `PATCH /donations/{id}` | STAFF assigned to the donation's marker |
| `DELETE /donations/{id}` | The user who created the reservation |
| `PUT, DELETE /me/assigned-marker` | STAFF |
| `POST /me/staff-application` | USER |
| `GET /users` | ADMIN |
| `PATCH /users/{id}` | ADMIN |
| `POST /announcements` | ADMIN |
| `DELETE /announcements/{id}` | ADMIN |
| `GET /announcements` | ANYONE |

## Boundaries
- All error responses return HTTP status and problem detail in `application/problem+json` format.
- Application-defined errors include a custom `type` identifying their cause of failure.
- Error titles use the default description of their HTTP status.
- Errors thrown while parsing or validating the request return `400 BAD REQUEST`, and may not include a custom `type`.
- Requests without a Bearer token in the `Authorization` header, or with an invalid token return `401 UNAUTHORIZED`.

### Exception Types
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

### Accounts
- Returns `user-incorrect-role` if the endpoints were accessed by other roles other than they accept.

#### `PATCH /users/{id}`
- Returns `user-not-applied-or-approved` if the referenced user's `staffApplication` is not `PENDING`.
- Returns `user-already-staff-or-admin` if the user's `role` is not `USER`.
- Returns `user-invalid-decision` if the `applicationDecision` in `UserUpdateRequest` is `PENDING`.
- Returns `user-not-found` if no user is found with the given id.
- On approval, the server sets the referenced user's `role` to `STAFF`, and `staffApplication` to `APPROVED`.
- On rejection, the referenced user's `role` stays `USER`, and `staffApplication` to `REJECTED`.

#### `POST /me/staff-application`
- Returns `user-already-applied-or-approved` if the user already has a `PENDING` application.

#### `GET /me`
- Fetched automatically after registration for `email / password`, and login or registration for `Google account` for database provisioning.
- Returns `user-name-required` if name is null (not provided).
- If the user already exists, and the `name` claim differs from the name in the database, updates the database with JWT token's `name` claim.
- The `admin_email` configuration is applied only during initial account provisioning and does not affect existing users.

#### `PUT /me/assigned-marker`
- Returns `user-already-assigned` if the user already has a marker assigned.
- Returns `marker-not-found` if no marker was found with given id from the request.
- Returns `400 BAD REQUEST` if `markerId` is not positive.

#### `GET /users?staffApplication=`
- StaffApplication must be provided. Otherwise, returns `400 BAD REQUEST`.

#### `GET /me/donations`
- Returns all donations ordered by `scheduledAt`, from earliest to latest.

#### `DELETE /me/assigned-marker`
- Returns `user-not-assigned` if user has no marker assigned.

### Markers
- All HTTP methods should always exclude the result WHERE `deletedAt` is not NULL.
- When checking deleted marker with ID, the server should return `marker-not-found`.
- Returns `user-incorrect-role` if the endpoints were accessed by other roles other than they accept.

#### `GET /markers?shortages={BloodType}`
- Shortages parameter is optional. If empty, returns a list of all markers.
- If multiple shortages parameters provided, each parameters are distinguished by "," and returns any marker that is shortage on any of provided parameters.
- If query has no matching result, the endpoint responds `200 OK` and an empty list.
- Multiple blood types can be provided by repeating the `shortages` query parameter. e.g. `?shortages=A_POS&shortages=B_POS`. Returns markers have any blood type shortage of the query parameter.

#### `PUT /markers/{id}/shortages`
- Returns `marker-incorrect-reference` if the user is accessing a marker that is not assigned to the user.
- Returns `user-not-assigned` if the user is not assigned to any marker.
  
#### `POST /markers`
- Returns `marker-already-exists` if a marker with the same name already exists.
- Returns `400 BAD REQUEST` if the latitude is out of +- 90' range, or longitude is out of +- 180' range.
- Returns `400 BAD REQUEST` if the marker name is blank or exceeding 100 letters.
- String fields must be trimmed.

#### `PUT /markers/{id}`
- Returns `marker-already-exists` if a marker with the same name excluding itself already exists.
- Returns `400 BAD REQUEST` if the latitude is out of +- 90' range, or longitude is out of +- 180' range.
- Returns `400 BAD REQUEST` if the marker name is blank or exceeding 100 letters.
- String fields must be trimmed.

#### `GET /markers/{id}/donations`
- Returns `400 BAD REQUEST` if parameters are not provided, or invalid.
- Returns `marker-incorrect-reference` if the user is accessing a marker that is not assigned to the user.
- Returns `user-not-assigned` if the user is not assigned to any marker.
- If no donation was found, the endpoint responds `200 OK` and an empty list.
- Returns donations from the start of a day, to start of a day after based on the provided date and zone.
- Returns donations ordered by `scheduledAt`, in ascending order.

#### `DELETE /markers/{id}`
- Unassigns staff if any and renames the marker as `{name}_deleted_{deletedAt}`.

### Donations
- Returns `user-incorrect-role` if the endpoints were accessed by other roles other than they accept.
- All donations with status `PENDING` and is overdue the `scheduledAt` will be cancelled automatically from the server with 2 hours buffer, and upon every 2 hours checks.

#### `POST /donations`
- Returns `400 BAD REQUEST` if `markerId` is not positive or `scheduledAt` is in the past.
- Returns `donation-already-pending` if the user already has a donation with status `PENDING`.
- Returns `marker-not-found` if no marker was found with given id from the request.

#### `PATCH /donations/{id}`
- Returns `donation-not-found` if no donation was found with given id.
- Sets the donation status to `CANCELLED`, `NOT_SHOWN`, or `DONE`.
- Returns `donation-incorrect-assignment` if `staff.assignedMarker.id` and `marker.id` are different.
- Returns `donation-status-misassignment` if the given donation status from `DonationUpdateRequest` is `PENDING`.
- Returns `donation-insufficient-request` if donationStatus is `DONE`, but other fields are missing.
- If donationStatus is `DONE`, donorBloodType, donatedAt are required. Else if `NOT_SHOWN` or `CANCELLED`, donorBloodType, donatedAt are set to null.

#### `DELETE /donations/{id}`
- Returns `donation-not-found` if no donation was found with given id.
- Sets the donation status to `CANCELLED`.
- Returns `donation-already-processed` if the donation status is not `PENDING`.
- Returns `donation-incorrect-user-reference` if `user.id` and `donor.id` are different.

### Announcements
- Returns `user-incorrect-role` if the endpoints were accessed by other roles other than they accept.

#### `POST /announcements`
- Returns `400 BAD REQUEST` if title is blank or longer than 100 characters.
- Returns `400 BAD REQUEST` if the content is blank or longer than 300 characters.
- String fields must be trimmed.

#### `GET /announcements`
- Returns announcements ordered by `createdAt`, from the latest to oldest.
- If no announcement was found, the endpoint responds `200 OK` and an empty list.

#### `DELETE /announcements/{id}`
- Returns `announcement-not-found` if no announcement was found with the given id.
- Unlike previous DELETE actions, removes the row from the repository.