# App Models

## Users

### User
| Field | Type | Nullable | Description |
| --- | --- | --- | --- |
| id | Long | X | Internal ID to distinguish the user from the database |
| firebaseUid | String | X | Identifier issued by firebase |
| name | String | O | If value exists, full name. Otherwise anonymous |
| staffApplication | enum | X | Displays staff application is Pending or Rejected |

### Staff
| Field | Type | Nullable | Description |
| --- | --- | --- | --- |
| id | Long | X | Internal ID to distinguish the user from the database |
| firebaseUid | String | X | Identifier issued by firebase |
| name | String | X | Full name |
| assignedMarker | marker | O | If value exists, staff is assigned to a marker(donation spot). Otherwise unassigned |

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
| markerId | int | X | Internal ID to distinguish the marker |
| markerName | String | X | name for the donation spot |
| markerLatLng | LatLng | X | Longitude and latitude for maps |
| List<staff> | Staff | O | If value exists, list of staffs assigned to a marker. Otherwise, no staffs assigned |
| List<donation> | donation | O | If value exists, list of blood donations registered at a marker. Otherwise, no records |
| List<String> | String | O | If value exists, a tag is assigned to a marker. Otherwise, no tags |  


## Donations

### Donation
| Field | Type | Nullable | Description |
| --- | --- | --- | --- |
| donationId | int | X | Internal ID to distinguish the donation |
| donatorId | int | X | Internal ID to distinguish the donator by ID |
| donatorName | String | O | If value exists, displays donator's name. Otherwise, anonymous |
| donatorBloodType | enum | O | If value exists, blood type of the donator. Otherwise, not provided by the staff yet. |
| donatedAt | Timestamp | O | If value exists, when a donation was made. Otherwise, donation was not made yet. |
| donatedMarker | int | X | Internal ID to distinguish which marker a donation was made |
| donationStatus | enum | X | Whether donation was made or not. Consists Pending, Cancelled, NotShown, Done |
| scheduledAt | Timestamp | X | When the donation was scheduled |
| recordedBy | int | O | If value exists, internal ID to distinguish which staff provided the donation details. Otherwise, donation was not made yet. |

## Announcements

### Announcement
| Field | Type | Nullable | Description |
| --- | --- | --- | --- |
| announcementId | int | X | Internal ID to distinguish the announcement |
| announcementTitle | String | X | Title for the announcement |
| announcementContent | String | X | Content of the announcement |
| createdAt | Timestamp | X | When an announcement was made |
| createdBy | int | X | ID of admin to distinguish which admin made the announcement |