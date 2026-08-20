# API Contract

### Accounts
| Method | Path | Body | Response |
| --- | --- | --- | --- |
| GET | `/me` | | `Me`, 200 |
| GET | `/me/donations` | | `Donation[]`, 200 |
| POST | `/me/staff-application` | | 204 |
| PUT | `/me/assigned-marker` | `{markerId}` | 204 |
| DELETE | `/me/assigned-marker` | | 204 |
| GET | `/users?staffApplication={StaffApplication}` | | `User[]`, 200 |
| PATCH | `/users/{id}` | `UpdateStaffApplication` | `User`, 200 |

### Markers
- DTO Schema can be found below the document.

| Method | Path | Body | Response |
| --- | --- | --- | --- |
| POST | `/markers` | `CreateMarker` | `Marker`, 201 |
| GET | `/markers/{id}` | | `Marker`, 200 |
| GET | `/markers?shortages={BloodType}` | | `Marker[]`, 200 |
| GET | `/markers/{id}/donations` | | `Donation[]`, 200 |
| PUT | `/markers/{id}` | `UpdateMarker` | `Marker`, 200 |
| PUT | `/markers/{id}/shortages` | `{shortages: [BloodType]}` | 204 |
| DELETE | `/markers/{id}` | | 204 |

### Donations
| Method | Path | Body | Response |
| --- | --- | --- | --- |
| POST | `/donations` | `CreateDonation` | `Donation`, 201 |
| DELETE | `/donations/{id}` | | 204 |
| PATCH | `/donations/{id}` | `UpdateDonation` | `Donation`, 200 |

### Announcements
| Method | Path | Body | Response |
| --- | --- | --- | --- |
| POST | `/announcements` | `CreateAnnouncement` | `Announcement`, 201 |
| DELETE | `/announcements/{id}` | | 204 |
| GET | `/announcements` | | `Announcement[]`, 200 | 

## DTO Schema

### DTO User
- `Me`: User.id, User.name, User.role, User.staffApplication, User.assignedMarker
- `UpdateStaffApplication`: User.staffApplication - `APPROVED` or `REJECTED` (request only)
- `User`: User.id, User.name, User.role, User.staffApplication

### DTO Marker
- `CreateMarker`: Marker.name, Marker.latitude, Marker.longitude
- `UpdateMarker`: Marker.name, Marker.latitude, Marker.longitude
- `Marker`: Marker.id, Marker.name, Marker.latitude, Marker.longitude, Marker.shortages

### DTO Donation
- `CreateDonation`: Marker.id, Donation.scheduledAt
- `UpdateDonation`: Donation.donationStatus, Donation.donorBloodType, Donation.donatedAt
- `Donation`: Donation.id, Marker.id, Donation.donorName(User.name), Donation.donationStatus, Donation.donorBloodType, Donation.scheduledAt, Donation.donatedAt

### DTO Announcement
- `CreateAnnouncement`: Announcement.title, Announcement.content
- `Announcement`: Announcement.id, Announcement.title, Announcement.content, Announcement.createdAt, Announcement.createdBy

## Permissions
- Endpoints not listed below: any authenticated user.

| Endpoint | Who |
| --- | --- |
| `POST /markers` | ADMIN |
| `PUT /markers/{id}` | ADMIN |
| `DELETE /markers/{id}` | ADMIN |
| `PUT /markers/{id}/shortages` | STAFF assigned to that marker |
| `GET /markers/{id}/donations` | STAFF assigned to that marker |
| `GET /markers` | ANYONE, ANONYMOUS |
| `GET /markers/{id}` | ANYONE, ANONYMOUS |
| `POST /donations` | USER |
| `PATCH /donations/{id}` | STAFF assigned to the donation's marker |
| `DELETE /donations/{id}` | The user who created the reservation |
| `PUT, DELETE /me/assigned-marker` | STAFF |
| `POST /me/staff-application` | USER |
| `GET /users` | ADMIN |
| `PATCH /users/{id}` | ADMIN |
| `POST /announcements` | ADMIN |
| `DELETE /announcements/{id}` | ADMIN |
| `GET /announcements` | ANYONE, ANONYMOUS |

## Boundaries

### Accounts

#### `PATCH /users/{id}`
- Returns `409 CONFLICT` if the referenced user's `staffApplication` is not `PENDING`.
- `APPROVED` is a request only value and is never stored. On approval, the server sets the referenced user's `role` to `STAFF` and sets `staffApplication` to `null`.
- `REJECTED` is stored directly as the user's `staffApplication`, and `role` stays `USER`.

#### `POST /me/staff-application`
- Returns `409 CONFLICT` if the user already has a `PENDING` application.

### Markers
- All HTTP methods should always exclude the result WHERE `deletedAt` is not NULL.
- When checking deleted marker with ID, the server should return `404 NOT FOUND`.

#### `GET /markers?shortages={BloodType}`
- Shortages parameter is optional. If empty, returns list of all markers.
- If Multiple shortages parameters provided, each parameters are distinguished by "," and returns any marker that is shortage on any of provided parameters.
- If query has no matching result, the endpoint responds `200 OK` and an empty list.
  
#### `POST /markers`
- Returns `409 CONFLICT` if a marker with the same name already exists.
- Returns `400 BAD REQUEST` if the latitude or the longitude is out of range.

### Donations

#### `POST /donations`
- Returns `409 CONFLICT` if the user already has a donation with status `PENDING`.
- Returns `400 BAD REQUEST` if `scheduledAt` is in the past.

#### `PATCH /donations/{id}`
- Returns `409 CONFLICT` if the donation status is `CANCELLED`.
- If donationStatus is DONE, donorBloodType, donatedAt are required. Else if NOT_SHOWN, donorBloodType, donatedAt are fixed with null.

#### `DELETE /donations/{id}`
- Returns `409 CONFLICT` if the donation status is not `PENDING`.