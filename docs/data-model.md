# Data Models

Foreign Keys are highlightened for visibility.

## Users
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | Primary Key | X | Internal ID to distinguish the user | |
| firebase_uid | Varchar(128) | Unique Key | X | Identifier issued by firebase | |
| name | Varchar(100)| Attribute | X | full name | |
| staff_application | Varchar(255) | Attribute | O | Originally was an enum variable. See Enums below | |
| role | Varchar(255) | Attribute | X | Originally was different model class. See Enums below | |
| **assigned_marker_id** | Bigint | Foreign Key | O | Marker ID to distinguish what marker is a user assigned to. | |
| deleted_at | Timestamp | Attribute | O | Timestamp for logical deletion | |

## Markers
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | Primary Key | X | Internal ID to distinguish the marker | |
| name | Varchar(150) | Unique Key | X | name for the marker | When marker is deleted, marker name is renamed to `{name}_deleted_{deleted_at}` |
| lat | Double precision | Attribute | X | Latitude for the marker | Validated in the Dto to ensure latitude is between -90 to 90 |
| lng | Double precision | Attribute | X | Longitude for the marker | Validated in the Dto to ensure longitude is between -180 to 180 |
| deleted_at | Timestamp | Attribute | O | Timestamp for logical deletion | |

## MarkerBloodShortages
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| **marker_id** | Bigint | Foreign Key, Unique Key(marker_id, blood_type) | X | Marker ID to attach the blood shortage tag | |
| blood_type | Varchar(255) | Unique Key(marker_id, blood_type) | O | See `donor_blood_type` in Enums | Validated in the dto during Deserialization and CHECK is applied in the DB |

## Donations
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | Primary Key | X | Internal ID to distinguish the donation | |
| **donor_id** | Bigint | Foreign Key | X | User ID to distinguish which user made a donation | |
| **donated_marker_id** | Bigint | Foreign Key | X | Marker ID to distinguish at which marker a donation was made | |
| donor_blood_type | Varchar(255) | Attribute | O | Will only be valid when donationStatus == DONE. Otherwise, NULL. See Enums below | Will only have values in Enums |
| donated_at | Timestamp | Attribute | O | Will only be valid when donationStatus == DONE. Otherwise, NULL. | |
| scheduled_at | Timestamp | Attribute | X | When the donation was scheduled | |
| **recorded_by** | Bigint | Foreign Key | O | Will only be valid when donationStatus == DONE. Otherwise, NULL. | |
| donation_status | Varchar(255) | Attribute | X | Originally was an enum variable. See Enums below. Deleting will set `donation_status` to CANCELLED. | Will only have values in Enums |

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
| staff_application | PENDING, REJECTED, APPROVED |
| donation_status | PENDING, CANCELLED, NOT_SHOWN, DONE |
| donor_blood_type | A_POS, B_POS, O_POS, AB_POS, A_NEG, B_NEG, O_NEG, AB_NEG |