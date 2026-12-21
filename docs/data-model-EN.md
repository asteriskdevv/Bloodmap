# Data Models
Foreign Keys are highlighted in bold for readability.
The allowed values for each enum are listed in the Enums section below.

## Users
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | Primary Key | X | Internal ID to distinguish the user | |
| firebase_uid | Varchar(128) | Unique Key | X | User identifier issued by ㄹirebase | |
| name | Varchar(100)| Attribute | X | Full name | |
| staff_application | Varchar(255) | Attribute | O | Enum value representing the status of the user's staff application. Stored as a string | Only values defined in the enum are allowed |
| role | Varchar(255) | Attribute | X | Enum value representing the user's role. Stored as a string | Only values defined in the enum are allowed |
| **assigned_marker_id** | Bigint | Foreign Key | O | Marker ID to distinguish what marker is a user assigned to | |
| deleted_at | Timestamp with time zone | Attribute | O | Timestamp for logical deletion | |

## Markers
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | Primary Key | X | Internal ID to distinguish the marker | |
| name | Varchar(150) | Unique Key | X | Marker name | Renamed to `{name}_deleted_{deleted_at}` upon deletion |
| lat | Double precision | Attribute | X | Latitude for the marker | Validated in the DTO to ensure latitude is between -90 and 90, inclusive |
| lng | Double precision | Attribute | X | Longitude for the marker | Validated in the DTO to ensure longitude is between -180 and 180, inclusive |
| deleted_at | Timestamp with time zone | Attribute | O | Timestamp for logical deletion | |

## MarkerBloodShortages
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| **marker_id** | Bigint | Foreign Key, Unique Key(marker_id, blood_type) | X | Marker ID to attach the blood shortage tag | |
| blood_type | Varchar(255) | Unique Key(marker_id, blood_type) | O | Enum value representing a blood type in shortage. Stored as a string | Only values defined in the enum are allowed |

## Donations
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | Primary Key | X | Internal ID to distinguish the donation | |
| **donor_id** | Bigint | Foreign Key | X | User ID to distinguish which user made a donation | |
| **donated_marker_id** | Bigint | Foreign Key | X | Marker ID to distinguish at which marker a donation was scheduled | |
| donor_blood_type | Varchar(255) | Attribute | O | Blood type of the donor, stored as a string. Only populated when `donation_status` is `DONE`. Otherwise, NULL | Only values defined in the enum are allowed |
| donated_at | Timestamp with time zone | Attribute | O | Date and time of the actual donation. Only populated when `donation_status` is `DONE`. Otherwise, NULL | |
| scheduled_at | Timestamp with time zone | Attribute | X | When the donation was scheduled | |
| **recorded_by** | Bigint | Foreign Key | O | ID of the staff member who recorded the donation result. Only populated when `donation_status` is `DONE`. Otherwise, NULL | |
| donation_status | Varchar(255) | Attribute | X | Enum value representing the status of the donation reservation. Set to `CANCELLED` upon cancellation | Only values defined in the enum are allowed. |

## Announcements
| Field | ValueType | KeyType | Nullable | Description | Constraints |
| --- | --- | --- | --- | --- | --- |
| id | Bigint | Primary Key | X | Internal ID to distinguish the announcement | |
| title | Varchar(100) | Attribute | X | Title for the announcement | |
| content | Varchar(300) | Attribute | X | Content for the announcement | |
| created_at | Timestamp with time zone | Attribute | X | When an announcement was made | |
| **created_by** | Bigint | Foreign Key | X | ID of admin who created the announcement | |

# Others
## Enums
| Variable | Allowed Values |
| --- | --- |
| role | USER, STAFF, ADMIN |
| staff_application | PENDING, REJECTED, APPROVED |
| donation_status | PENDING, CANCELLED, NOT_SHOWN, DONE |
| donor_blood_type | A_POS, B_POS, O_POS, AB_POS, A_NEG, B_NEG, O_NEG, AB_NEG |