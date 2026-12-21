# Bloodmap
Bloodmap is an Android-based blood donation reservation management application that allows users to explore donation sites, check blood shortages by blood type, and make and manage donation reservations.

This project is a rebuild of an earlier version of Bloodmap, with both the client and server redesigned to address architectural issues and technical limitations identified in the legacy implementation.

For Korean reviewers, [README in KR](./README-KR.md)

- Legacy screenshots
<p align="center">
    <img src="./images/legacy-login.png" width="25%">
    &nbsp;&nbsp;
    <img src="./images/legacy-map.png" width="25%">
    &nbsp;&nbsp;
    <img src="./images/legacy-marker.png" width="25%">
</p>

- Rebuild screenshots
<p align="center">
    <img src="./images/rebuild-login.png" width="20%">
    <img src="./images/rebuild-main.png" width="20%">
    <img src="./images/rebuild-menu.png" width="20%">
    <img src="./images/rebuild-myaccount.png" width="20%">
</p>
<p align="center">
    <img src="./images/rebuild-map.png" width="20%">
    <img src="./images/rebuild-marker-details.png" width="20%">
    <img src="./images/rebuild-donation-history.png" width="20%">
    <img src="./images/rebuild-daily-reservations.png" width="20%">
</p>

## 1. Project Background
Bloodmap was originally developed as part of a university assignment.
At the time, the primary focus was on fulfilling the assignment requirements and implementing the features specified in the assessment rubric.

As I entered my final year, I wanted to consolidate the knowledge and skills I had gained through my degree and demonstrate my ability to apply them independently through practical experience.

Instead of developing a new application and server from scratch, I decided to rebuild one of my previous coursework projects, as I also wanted to understand why certain approaches are discouraged rather than simply memorizing and applying widely accepted practices.

With this in mind, Bloodmap provided an opportunity to critically evaluate my own implementation from a more informed perspective, identify architectural issues and technical limitations that I had previously overlooked, and design solutions to address them.

Beyond identifying flaws in my original implementation, I wanted to put my proposed solutions into practice, encounter and resolve challenges that were not apparent during the design stage, and ultimately broaden my technical capabilities beyond what I had learned at university.

## 2. Features
Bloodmap provides different features depending on the role assigned to each user.

### User (USER)
- Email and Google account registration and sign-in
- Map-based exploration of blood donation sites
- Filtering donation sites by blood type shortages
- Donation reservation and cancellation
- Upcoming reservation and donation history
- Staff role applications

### Staff (STAFF)
- Assignment to and withdrawal from a donation site
- Management of blood shortages at the assigned site
- Access to daily donation reservations at the assigned site
- Recording and updating donation results

### Administrator (ADMIN)
- Creation, modification and deletion of donation sites
- Review, approval and rejection of staff applications
- Creation and deletion of announcements

### Common features
- Account information
- Map exploration
- Announcements
- Role-specific shortcuts

## 3. Technology stack
| Category | Technology |
| --- | --- |
| Application | Kotlin, Jetpack Compose, Material 3, Hilt, Retrofit |
| Backend | Kotlin, Spring Boot, Spring Security, Spring Data JPA |
| Database | PostgreSQL, H2 (Testing) |
| Authentication | Firebase Authentication |
| External Services | Google Maps SDK for Android |
| Infrastructure | Docker, Docker Compose |
| Testing | Spring Boot Test, Mockito-Kotlin, JUnit |
| CI | Github Actions |

## 4. Architecture
The application follows the MVVM architectural pattern with a separate repository layer responsible for data access and communication with external services. The server uses a layered architecture consisting of controllers, services and repositories.

```mermaid
flowchart TD

D[Database]
F[Firebase]

subgraph Application
V["Activity(View)"]
VM[ViewModel]
AR[Repository]

V --> VM <--Model--> AR
end 

subgraph Server
C[Controller]
S[Service]
SR[Repository]

C <--DTO--> S <--Entity--> SR
end

AR --Sign in----> F --ID Token--> AR
AR <--HTTP Communication--> C
SR --Query--> D --Result--> SR

```

## 5. Functional Comparison
While the rebuild retains the core concept of the original coursework, its functional scope has been revised. Some features have been retained or expanded, while others have been newly introduced or removed.

| Feature | Changes in the Rebuild |
| --- | --- |
| Account registration and login | Expanded to support Google Sign-in |
| Review account information | Added |
| Map-based donation site exploration | Retained |
| Current location display | Retained |
| Route visualization | Removed |
| Donation site management | Expanded to allow editing and deletion of existing donation sites |
| Blood shortage management | Added |
| Blood type based site filtering | Added |
| Donation management | Expanded to allow cancelling and updating |
| Automatic cancellation of overdue reservations | Added |
| Review previous donations | Added |
| Review daily reservations | Added |
| Volunteer | Replaced by staff assignment to donation sites |
| Staff role application and approval | Added |
| Announcement | Retained without push notifications |
| Report generation and donor list export | Removed |

Some features specific to the original assignment requirements were excluded from the rebuild, while new features were introduced to support a more comprehensive donation reservation workflow.

### Technical improvements
For a detailed analysis of the technical limitations of the legacy implementation and the corresponding design decisions made during the rebuild, refer to the following documents.

- [Legacy Analysis](docs/rebuild/legacy-analysis-EN.md)
- [Rebuild Solutions](docs/rebuild/rebuild-solutions-EN.md)
- [Design Revisions](docs/design-revisions-EN.md)

## 6. Getting Started
### Prerequisites
The following tools and services are required to build and run Bloodmap locally.

| Requirement | Details |
| --- | --- |
| JDK | 21 |
| Android Studio | Version compatible with AGP 9.0.1 |
| Android SDK | API 36 |
| Android Emulator | API 26 or higher with Google Play services |
| Docker | Docker engine with Docker Compose |
| Firebase | Firebase Authentication |
| Google Cloud | Maps SDK for Android |

Gradle and PostgreSQL do not require separate installations. Gradle dependencies are managed through Gradle Wrapper, and PostgreSQL is provisioned through Docker Compose.

### 6.1. Clone the repository
```
git clone https://github.com/asteriskdevv/Bloodmap.git
cd Bloodmap
```

Unless specified otherwise, all subsequent commands should be executed from the project's root directory.

### 6.2. Configure the Android Development Environment
1. Open the `android` directory in Android Studio.
2. Install the required Android SDK and synchronize the project with Gradle.
3. If no virtual device is available, create one using Device Manager in Android Studio.
4. Retrieve the SHA-1 fingerprint of the debug signing certificate using the following command.
#### Windows
```
./android/gradlew.bat -p android signingReport
```
#### Linux / macOS
```
./android/gradlew -p android signingReport
```

Locate the SHA-1 fingerprint under the `debug` variant. This fingerprint will be required when configuring Google Sign-in on Firebase Console.

### 6.3. Configure Google Maps
1. Create or select a project in the Google Cloud Console.
2. Link a billing account to the project.
3. Search for `Maps SDK for Android` on the top search bar and enable it.
4. Create an API key under APIs & Services -> Credentials.
5. Restrict the API key to the Maps SDK for Android.

It is also recommended to restrict the API key to the Android application's package name and SHA-1 certificate fingerprint.

Retain the generated API key for the environment configuration step.

### 6.4. Configure Firebase Authentication
1. Create a project in the Firebase Console or add Firebase to an existing Google Cloud project.
2. Register an Android Application using the package name `io.github.asteriskdevv.bloodmap`.
3. Register the SHA-1 fingerprint obtained in Section 6.2.
4. Navigate to Authentication -> Sign-in method.
5. Enable the following sign-in providers - `Email/Password`, `Google`.
6. Download the updated `google-services.json` file.
7. Place the file in the following directory.
```
android/app/google-services.json
```
> [!IMPORTANT]
> Download `google-services.json` after enabling Google Sign-in to ensure that the required OAuth client information is included.

### 6.5. Configure Environment Variables
Create a copy of `.env.example` named `.env` in the project's root directory.

#### Windows (PowerShell)
```
Copy-Item .env.example .env
```

#### Linux / macOS
```
cp .env.example .env
```

Configure the following environment variables.
| Variable | Description | Required |
| --- | --- | --- |
| `MAPS_API_KEY` | Google Maps API key | Yes |
| `BASE_URL` | Base URL of the Spring Boot server. If you are running application via Android Studio, put `http://10.0.2.2:8080/`. The URL must end with a trailing slash. | Yes |
| `postgres_username` | PostgreSQL username | Yes |
| `postgres_password` | PostgreSQL password | Yes |
| `admin_email` | Email address of the account to be granted the ADMIN role upon initial provisioning | No |

> [!NOTE]
> Admin account provisioning is intended for local demonstration and testing purposes. it does not require email verification. Changing this value does not affect existing accounts.

### 6.6. Apply Environment Configuration
Execute the following command to distribute the configured environment variables to the application and server.

#### Windows
```
./server/gradlew.bat -p server setup
```

#### Linux / macOS
```
./server/gradlew -p server setup
```

Rerun the `setup` task whenever the environment configuration changes.
> [!NOTE]
> PostgreSQL credentials are applied only when the database is first initialized.

### 6.7. Run the server
Ensure that Docker is running and ports `5432` and `8080` are available.

#### Windows
```
./server/gradlew.bat -p server run
```

#### Linux / macOS
```
./server/gradlew -p server run
```

Keep the terminal running while using the Android application.

### 6.8. Run the application
1. Open the `android` directory in Android Studio.
2. Synchronize the project with Gradle.
3. Start the Android emulator.
4. Build and run the application.

To explore the example donation sites, set the emulator's location to Melbourne, Australia. The configuration can be found in the images below.

#### Locate configuration panel
Open the emulator's extended controls by clicking the three dots shown below.
<img src="./images/location-setup-1.png">

#### Set location
Select a location on the map and click `Set Location` to apply it.
<img src="./images/location-setup-2.png">

Bloodmap uses the device's local date and time zone when creating and retrieving donation reservations. If the emulator's time zone differs from your actual time zone, discrepancies may occur in scheduled reservation times and daily reservation queries.

To avoid these discrepancies, it is recommended to set the emulator's time zone to your local time zone by following the steps below.

#### Open Settings
Press the Home button shown as a circle on the emulator's toolbar to return to the home screen. Locate and open the settings app shown in the bottom-right corner of the image below.
<img src="./images/zone-setup-1.png">

#### Locate the Time Zone Settings
Enter `Date & time` in the search bar at the top and select the corresponding result.
<img src="./images/zone-setup-2.png">

#### Set the Time Zone
Under `Time zone`, select your local time zone. If manual selection is disabled, turn off `Automatic time zone` and `Use location for time zone` to configure the time zone manually.

## 7. Testing
The server includes integration tests covering API endpoints, business rules, input validation and role-based access control.
The tests use a separate in-memory H2 database and mock JWT authentication, allowing them to run independently of PostgreSQL and Firebase Authentication.

These tests can be run locally using the commands below and are also automatically executed by a Github Actions workflow on every push and pull request.

### Running the tests
#### Windows
```
./server/gradlew.bat -p server test
```

#### Linux / macOS
```
./server/gradlew -p server test
```

## 8. Known Issues
- The sign-in process may occasionally be interrupted when adding a new Google account through `Google Sign-In`. The underlying cause has not yet been identified, but retrying the sign-in process may resolve the issue.

## 9. Technical documentation
- [API Contract](./docs/api-contract-EN.md)
- [Application Model](./docs/app-model-EN.md)
- [Data Model](./docs/data-model-EN.md)
- [Legacy Analysis](docs/rebuild/legacy-analysis-EN.md)
- [Rebuild Solutions](docs/rebuild/rebuild-solutions-EN.md)
- [Design Revisions](docs/design-revisions-EN.md)
