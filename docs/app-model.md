# App Models

## Users

### User
| Field | Type | Nullable | Description |
| --- | --- | --- | --- |
| id | Long | X | Internal ID to distinguish the user from the database |
| firebaseUid | String | X | Identifier issued by firebase |
| name | String | O | If value exists, full name. Otherwise anonymous |
| staffApplication | Enum | O | If value exists, status is either PENDING or REJECTED. Otherwise, user did not apply to be a staff |

### Staff
| Field | Type | Nullable | Description |
| --- | --- | --- | --- |
| id | Long | X | Internal ID to distinguish the user from the database |
| firebaseUid | String | X | Identifier issued by firebase |
| name | String | X | Full name |
| assignedMarker | Marker | O | If value exists, staff is assigned to a marker(donation spot). Otherwise unassigned |

### Admin
| Field | Type | Nullable | Description |
| --- | --- | --- | --- |
| id | Long | X | Internal ID to distinguish the user from the database |
| firebaseUid | String | X | Identifier issued by firebase |
| name | String | X | Full name |


## Markers

### Marker
| Field | Type | Nullable | Description |
| --- | --- | --- | --- |
| id | Long | X | Internal ID to distinguish the marker |
| name | String | X | name for the marker |
| latLng | LatLng | X | Longitude and latitude for maps |
| staffs | List<Staff> | O | If value exists, list of staffs assigned to a marker. Otherwise, no staffs assigned |
| donations | List<Donation> | O | If value exists, list of blood donations registered at a marker. Otherwise, no records |
| shortages | List<BloodType> | O | If value exists, a shortage tag is assigned to a marker. Otherwise, no shortage tags |  


## Donations

### Donation
| Field | Type | Nullable | Description |
| --- | --- | --- | --- |
| id | Long | X | Internal ID to distinguish the donation |
| donorId | Long | X | Internal ID to distinguish the donor by ID |
| donorName | String | O | If value exists, displays donor's name. Otherwise, anonymous |
| donorBloodType | Enum | O | If value exists, blood type of the donor. Otherwise, not provided by the staff yet. |
| donatedAt | Timestamp | O | If value exists, when a donation was made. Otherwise, donation was not made yet. |
| donatedMarker | Long | X | Internal ID to distinguish which marker a donation was made |
| donationStatus | Enum | X | Whether donation was made or not. See Enums |
| scheduledAt | Timestamp | X | When the donation was scheduled |
| recordedBy | Long | O | If value exists, internal ID to distinguish which staff provided the donation details. Otherwise, donation was not made yet. |

## Announcements

### Announcement
| Field | Type | Nullable | Description |
| --- | --- | --- | --- |
| id | Long | X | Internal ID to distinguish the announcement |
| title | String | X | Title for the announcement |
| content | String | X | Content of the announcement |
| createdAt | Timestamp | X | When an announcement was made |
| createdBy | Long | X | ID of admin to distinguish which admin made the announcement |

## Enums
| Type | Values |
| --- | --- |
| StaffApplication | PENDING, REJECTED, APPROVED |
| DonationStatus | PENDING, CANCELLED, NOT_SHOWN, DONE |
| BloodType | A_POS, B_POS, O_POS, AB_POS, A_NEG, B_NEG, O_NEG, AB_NEG |

  - `APPROVED` in `StaffApplication` is only used when an admin submits a decision. Server never returns it. See api-contract.md