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
| PATCH | `/users/{id}` | `UserUpdateRequest` | `UserResponse`, 200 |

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
- `UserResponse`: User.id, User.name, User.role, User.staffApplication, User.assignedMarker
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
- All Endpoints require valid ID token.
- ANYONE is an authenticated user with any roles.

| Endpoint | Who |
| --- | --- |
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

### Accounts

#### `PATCH /users/{id}`
- Returns `409 CONFLICT` if the referenced user's `staffApplication` is not `PENDING`.
- Returns `409 CONFLICT` if the user's `role` is not `USER`.
- Returns `400 BAD REQUEST` if the `applicationDecision` in `UserUpdateRequest` is `PENDING`.
- On approval, the server sets the referenced user's `role` to `STAFF`, and `staffApplication` to `APPROVED`.
- On rejection, the referenced user's `role` stays `USER`, and `staffApplication` to `REJECTED`.

#### `POST /me/staff-application`
- Returns `409 CONFLICT` if the user already has a `PENDING` application.

#### `GET /me`
- Fetched automatically after registration for `email / password`, and login or registration for `Google account` for database provisioning.
- Returns `403 FORBIDDEN` if name is null(not provided).

#### `PUT /me/assigned-marker`
- Returns `409 CONFLICT` if the user already has a marker assigned.

#### `GET /users?staffApplication=`
- StaffApplication must be provided. Otherwise, returns `400 BAD REQUEST`.

#### `GET /me/donations`
- Returns all donations ordered by `scheduledAt`, from earliest to latest.

### Markers
- All HTTP methods should always exclude the result WHERE `deletedAt` is not NULL.
- When checking deleted marker with ID, the server should return `404 NOT FOUND`.

#### `GET /markers?shortages={BloodType}`
- Shortages parameter is optional. If empty, returns list of all markers.
- If Multiple shortages parameters provided, each parameters are distinguished by "," and returns any marker that is shortage on any of provided parameters.
- If query has no matching result, the endpoint responds `200 OK` and an empty list.

#### `PUT /markers/{id}/shortages`
- Returns `403 FORBIDDEN` if the user is accessing a marker that is not assigned to the user.
- Returns `403 FORBIDDEN` if the user is not assigned to any marker.
  
#### `POST /markers`
- Returns `409 CONFLICT` if a marker with the same name already exists.
- Returns `400 BAD REQUEST` if the latitude or the longitude is out of range.
- String fields must be trimmed.

#### `PUT /markers/{id}`
- Returns `409 CONFLICT` if a marker with the same name excluding itself already exists.
- Returns `400 BAD REQUEST` if the latitude or the longitude is out of range.
- String fields must be trimmed.

#### `GET /markers/{id}/donations`
- Returns `400 BAD REQUEST` if parameters are not provided, or invalid.
- Returns `403 FORBIDDEN` if the user is accessing a marker that is not assigned to the user.
- Returns `403 FORBIDDEN` if the user is not assigned to any marker.
- If no donation was found, the endpoint responds `200 OK` and an empty list.
- Returns donations from the start of a day, to start of a day after(24 hours) based on the provided date and zone.
- Returns donations ordered by `scheduledAt`, earlier the higher.

### Donations

#### `POST /donations`
- Returns `409 CONFLICT` if the user already has a donation with status `PENDING`.
- Returns `400 BAD REQUEST` if `scheduledAt` is in the past.

#### `PATCH /donations/{id}`
- Returns `404 NOT FOUND` if no donation was found with `donation.id`.
- Sets the donation status to `CANCELLED`, `NOT_SHOWN`, or `DONE`.
- Returns `403 FORBIDDEN` if `staff.assignedMarker.id` and `marker.id` is different.
- Returns `409 CONFLICT` if the donation status is `CANCELLED`.
- Returns `400 BAD REQUEST` if the given donation status from `DonationUpdateRequest` is `PENDING`.
- If donationStatus is DONE, donorBloodType, donatedAt are required. Else if NOT_SHOWN, donorBloodType, donatedAt are fixed with null.

#### `DELETE /donations/{id}`
- Returns `404 NOT FOUND` if no donation was found with `donation.id`.
- Sets the donation status to `CANCELLED`.
- Returns `409 CONFLICT` if the donation status is not `PENDING`.
- Returns `403 FORBIDDEN` if `user.id` and `donor.id` is different.

### Announcements

#### `POST /announcements`
- String fields must be trimmed.
- Returns `400 BAD REQUEST` if title is blank or longer than 100 characters.
- Returns `400 BAD REQUEST` if the content is blank or longer than 300 characters.

#### `GET /announcements`
- Returns announcements ordered by `createdAt`, from the latest to oldest.
- If no announcement was found, the endpoint responds `200 OK` and an empty list.

#### `DELETE /announcements/{id}`
- Returns `404 NOT FOUND` if no announcement was found with the given id.
- Unlike previous DELETE actions, removes the row from the repository.