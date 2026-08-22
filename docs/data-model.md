# Data Models

Foreign Keys are highlightened for visibility.

## Users
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | Primary Key | X | Internal ID to distinguish the user | |
| firebase_uid | Varchar(128) | Unique Key | X | Identifier issued by firebase | |
| name | Varchar(100)| Attribute | O | If value exists, full name. Otherwise, anonymous | |
| staff_application | Varchar(20) | Attribute | O | Originally was an enum variable. See Enums below | Only when role == USER will have this value |
| role | Varchar(20) | Attribute | X | Originally was different model class. See Enums below | |
| **assigned_marker_id** | Bigint | Foreign Key | O | Marker ID to distinguish what marker is a user assigned to. | |
| deleted_at | Timestamp | Attribute | O | Timestamp for logical deletion | |

## Markers
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | Primary Key | X | Internal ID to distinguish the marker | |
| name | Varchar(150) | Unique Key | X | name for the marker | When marker is deleted, marker name is renamed to `{name}_deleted_{deleted_at}` |
| lat | Double precision | Attribute | X | Latitude for the marker | CHECK will be applied to ensure latitude is between -90 to 90 |
| lng | Double precision | Attribute | X | Longitude for the marker | CHECK will be applied to ensure longitude is between -180 to 180 |
| deleted_at | Timestamp | Attribute | O | Timestamp for logical deletion | |

## MarkerBloodShortages
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| **marker_id** | Bigint | Primary Key, Foreign Key | X | Marker ID to attach the blood shortage tag | |
| blood_type | Varchar(20) | Primary Key | X | See `donor_blood_type` in Enums | CHECK will be applied to ensure bloodType is chosen among available bloodTypes |
| attached_at | Timestamp | Attribute | X | When the tag was attached | |

## Donations
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | Primary Key | X | Internal ID to distinguish the donation | |
| **donor_id** | Bigint | Foreign Key | X | User ID to distinguish which user made a donation | |
| **donated_marker_id** | Bigint | Foreign Key | X | Marker ID to distinguish at which marker a donation was made | |
| donor_blood_type | Varchar(20) | Attribute | O | Will only be valid when donationStatus == DONE. Otherwise, NULL. See Enums below | Will only have values in Enums |
| donated_at | Timestamp | Attribute | O | Will only be valid when donationStatus == DONE. Otherwise, NULL. | |
| scheduled_at | Timestamp | Attribute | X | When the donation was scheduled | |
| **recorded_by** | Bigint | Foreign Key | O | Will only be valid when donationStatus == DONE. Otherwise, NULL. | |
| donation_status | Varchar(20) | Attribute | X | Originally was an enum variable. See Enums below | Will only have values in Enums |

## Announcements
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | Primary Key | X | Internal ID to distinguish the announcement | |
| title | Varchar(100) | Attribute | X | Title for the announcement | |
| content | Varchar(300) | Attribute | X | Content for the announcement | |
| created_at | Timestamp | Attribute | X | When an announcement was made | |
| **created_by** | Bigint | Foreign Key | X | ID of admin who created the announcement | |

# Others

## Enums
| Variable | Allowed Values |
| --- | --- |
| role | USER, STAFF, ADMIN |
| staff_application | PENDING, REJECTED |
| donation_status | PENDING, CANCELLED, NOT_SHOWN, DONE |
| donor_blood_type | A_POS, B_POS, O_POS, AB_POS, A_NEG, B_NEG, O_NEG, AB_NEG |

- `staff_application` has `APPROVED` value, but it is request only value, and is never stored. Therefore, CHECK constraint excludes it.  See api-contract.md

## References
- `users.assigned_marker_id`: `Marker.staffs` at app-model.md
- `donations.donated_marker_id`: `Marker.donations` at app-model.md
- `marker_blood_shortages.marker_id`: `Marker.shortages` at app-model.md

## Foreign Key Constraints
- `users.assigned_marker_id`: ON DELETE SET NULL
- `donations.donated_marker_id`: ON DELETE RESTRICT
- `donations.donor_id`: ON DELETE RESTRICT
- `donations.recorded_by`: ON DELETE SET NULL
- `announcements.created_by`: ON DELETE RESTRICT
- `marker_blood_shortages.marker_id`: ON DELETE CASCADE

## To Be Decided / Worked
- Foreign Key Index
- Duplicated reservations are only blocked from client-side. Implement server-side blockage.