# Data Models

Foreign Keys are highlightened for visibility.

## Users
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | Primary Key | X | Internal ID to distinguish the user | |
| firebaseUid | Varchar(128) | Unique Key | X | Identifier issued by firebase | |
| name | Varchar(100)| Attribute | O | If value exists, full name. Otherwise, anonymous | |
| staffApplication | Varchar(20) | Attribute | O | Originally was an enum variable. See Enums below | Only when role == USER will have this value |
| role | Varchar(20) | Attribute | X | Originally was different model class. See Enums below | |
| **assignedMarkerId** | Bigint | Foreign Key | O | Marker ID to distinguish what marker is a user assigned to. | |
| deletedAt | Timestamp | Attribute | O | Timestamp for logical deletion | |

## Markers
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | Primary Key | X | Internal ID to distinguish the marker | |
| name | Varchar(100) | Unique Key | X | name for the marker | When marker is deleted, marker name is renamed to `{name}_deleted_{deletedAt}` |
| lat | Double precision | Attribute | X | Latitude for the marker | CHECK will be applied to ensure latitude is between -90 to 90 |
| lng | Double precision | Attribute | X | Longitude for the marker | CHECK will be applied to ensure longitude is between -180 to 180 |
| deletedAt | Timestamp | Attribute | O | Timestamp for logical deletion | |

## MarkerBloodShortages
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| **markerId** | Bigint | Primary Key, Foreign Key | X | Marker ID to attach the blood shortage tag | |
| bloodType | Varchar(20) | Primary Key | X | See donorBloodType in Enums | CHECK will be applied to ensure bloodType is chosen among available bloodTypes |
| attachedAt | Timestamp | Attribute | X | When the tag was attached | |

## Donations
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | Primary Key | X | Internal ID to distinguish the donation | |
| **donorId** | Bigint | Foreign Key | X | User ID to distinguish which user made a donation | |
| **donatedMarkerId** | Bigint | Foreign Key | X | Marker ID to distinguish at which marker a donation was made | |
| donorBloodType | Varchar(20) | Attribute | O | Will only be valid when donationStatus == DONE. Otherwise, NULL. See Enums below | Will only have values in Enums |
| donatedAt | Timestamp | Attribute | O | Will only be valid when donationStatus == DONE. Otherwise, NULL. | |
| scheduledAt | Timestamp | Attribute | X | When the donation was scheduled | |
| **recordedBy** | Bigint | Foreign Key | O | Will only be valid when donationStatus == DONE. Otherwise, NULL. | |
| donationStatus | Varchar(20) | Attribute | X | Originally was an enum variable. See Enums below | Will only have values in Enums |

## Announcements
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | Primary Key | X | Internal ID to distinguish the announcement | |
| title | Varchar(100) | Attribute | X | Title for the announcement | |
| content | Text | Attribute | X | Content for the announcement | |
| createdAt | Timestamp | Attribute | X | When an announcement was made | |
| **createdBy** | Bigint | Foreign Key | X | ID of admin who created the announcement | |

# Others

## Enums
| Variable | Allowed Values |
| --- | --- |
| role | USER, STAFF, ADMIN |
| staffApplication | PENDING, REJECTED |
| donationStatus | PENDING, CANCELLED, NOT_SHOWN, DONE |
| donorBloodType | A_POS, B_POS, O_POS, AB_POS, A_NEG, B_NEG, O_NEG, AB_NEG |

- `staffApplication` has `APPROVED` value, but it is request only value, and is never stored. Therefore, CHECK constraint excludes it.  See api-contract.md

## References
- `users.assignedMarkerId`: `Marker.staffs` at app-model.md
- `donations.donatedMarkerId`: `Marker.donations` at app-model.md
- `markerBloodShortages.markerId`: `Marker.tags` at app-model.md

## Foreign Key Constraints
- `users.assignedMarkerId`: ON DELETE SET NULL
- `donations.donatedMarkerId`: ON DELETE RESTRICT
- `donations.donorId`: ON DELETE RESTRICT
- `donations.recordedBy`: ON DELETE SET NULL
- `announcements.createdBy`: ON DELETE RESTRICT
- `markerBloodShortages.markerId`: ON DELETE CASCADE

## To Be Decided / Worked
- Foreign Key Index
- Duplicated reservations are only blocked from client-side. Implement server-side blockage.