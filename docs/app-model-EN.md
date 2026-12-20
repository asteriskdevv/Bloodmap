# App Models
## Users
### User
| Field | Type | Nullable | Description |
| --- | --- | --- | --- |
| id | Long | X | Internal ID to distinguish the user from the database |
| name | String | X | full name |
| role | Enum | X | Represents user role, overrides `role` property of `AccountModels` interface |
| staffApplication | Enum | O | If value exists, status is `PENDING`, `REJECTED` or `APPROVED`. Otherwise, user did not apply to be a staff |

### Staff
| Field | Type | Nullable | Description |
| --- | --- | --- | --- |
| id | Long | X | Internal ID to distinguish the user from the database |
| name | String | X | Full name |
| role | Enum | X | Represents user role, overrides `role` property of `AccountModels` interface |
| assignedMarkerName | String | O | If value exists, staff is assigned to a marker(donation spot). Otherwise unassigned |

### Admin
| Field | Type | Nullable | Description |
| --- | --- | --- | --- |
| id | Long | X | Internal ID to distinguish the user from the database |
| name | String | X | Full name |
| role | Enum | X | Represents user role, overrides `role` property of `AccountModels` interface |

## Markers
### Marker
| Field | Type | Nullable | Description |
| --- | --- | --- | --- |
| id | Long | X | Internal ID to distinguish the marker |
| name | String | X | name for the marker |
| lat | Double | X | Latitude for the marker for Google Maps, converted into LatLng using toLatLng() |
| lng | Double | X | Longitude for the marker for Google Maps, converted into LatLng using toLatLng() |
| shortages | Set<`BloodType`> | X | If empty, no shortages. Otherwise, shortage tags are assigned to the marker |  

## Donations
### Donation
| Field | Type | Nullable | Description |
| --- | --- | --- | --- |
| id | Long | X | Internal ID to distinguish the donation |
| donorName | String | X | displays donor's name. |
| donorBloodType | Enum | O | If value exists, blood type of the donor. Otherwise, not provided by the staff yet |
| donatedAt | Instant | O | If value exists, when a donation was made. Otherwise, donation was not made yet. |
| markerId | Long | X | Internal ID to distinguish which marker a donation was made |
| donationStatus | Enum | X | Whether donation was made or not. See Enums |
| scheduledAt | Instant | X | When the donation was scheduled |

## Announcements
### Announcement
| Field | Type | Nullable | Description |
| --- | --- | --- | --- |
| id | Long | X | Internal ID to distinguish the announcement |
| title | String | X | Title for the announcement |
| content | String | X | Content of the announcement |
| createdAt | Instant | X | When an announcement was made |
| createdBy | String | X | Name of admin to distinguish which admin published the announcement |

## Enums
| Type | Values |
| --- | --- |
| Role | USER, STAFF, ADMIN |
| StaffApplication | PENDING, REJECTED, APPROVED |
| DonationStatus | PENDING, CANCELLED, NOT_SHOWN, DONE |
| BloodType | A_POS, B_POS, O_POS, AB_POS, A_NEG, B_NEG, O_NEG, AB_NEG |