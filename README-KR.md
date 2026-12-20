# Bloodmap
Bloodmap은 헌혈 장소를 탐색하고 혈액형별 혈액 부족 현황을 확인할 수 있으며, 헌혈 예약 신청 및 관리가 가능한 안드로이드 기반 헌혈 예약 관리 앱입니다.

이 프로젝트는 기존 Bloodmap의 구현에서 발견된 아키텍쳐상의 문제와 기술적 한계를 개선하기 위해 클라이언트와 서버 양쪽을 재설계한 리빌드 프로젝트입니다.

- 레거시 스크린샷
<p align="center">
    <img src="./images/legacy-login.png" width="25%">
    &nbsp;&nbsp;
    <img src="./images/legacy-map.png" width="25%">
    &nbsp;&nbsp;
    <img src="./images/legacy-marker.png" width="25%">
</p>

- 리빌드 스크린샷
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

## 1. 프로젝트 배경
Bloodmap은 본래 대학 과제의 일환으로 개발되었습니다. 당시에는 과제의 요구사항을 충족하고 평가 기준에 명시된 기능을 구현하는 데 중점을 두었습니다.

졸업을 앞둔 마지막 학년에 접어들면서, 대학에서 습득한 지식과 기술을 온전히 제 것으로 만들고, 이를 독립적으로 활용할 수 있는 역량을 실제 개발 경험을 통해 증명하고자 했습니다.

새로운 애플리케이션과 서버를 처음부터 개발하는 대신, 이전에 수행했던 과제 중 하나를 리빌드하기로 결정했고, 이 과정에서 왜 특정 방식은 지양되고, 특정 방식은 관례적으로 널리 쓰이는지, 그 장단점과 특성을 몸소 경험해 보며 이해하고 싶었습니다. 이러한 관점에서 Bloodmap은 과거의 구현을 좀 더 발전된 지식과 이해를 바탕으로 비판적으로 검토하고 당시에는 미처 인지하지 못했던 구조적 문제와 기술적 한계를 식별하며, 이를 개선하고 적용하기에 적합한 프로젝트였습니다.

기존 구현의 결함을 식별하는 것뿐만 아니라 직접 구상한 해결 방안을 실제로 구현하고, 설계 단계에서는 드러나지 않았던 문제들을 마주하고 해결하는 과정을 통해 대학에서 배운 범위를 넘어 기술적 역량 또한 넓히고자 했습니다.

## 2. 주요 기능
Bloodmap은 각 사용자의 역할에 따라 서로 다른 기능을 제공합니다.

### 일반 사용자 (USER)
- 이메일 및 Google 계정을 통한 회원가입 및 로그인
- 지도 기반 헌혈 장소 탐색
- 부족 혈액형에 따른 헌혈 장소 필터링
- 헌혈 예약 신청 및 취소
- 예정된 예약 및 과거 헌혈 내역 조회
- 스태프 신청

### 스태프 (STAFF)
- 헌혈 장소 배정 및 배정 해제
- 배정된 헌혈 장소의 혈액 부족 현황 관리
- 배정된 헌혈 장소의 당일 헌혈 예약 조회
- 헌혈 결과 등록 및 수정

### 관리자 (ADMIN)
- 헌혈 장소 생성, 수정 및 삭제
- 스태프 신청 검토, 승인 및 거절
- 공지사항 생성 및 삭제

### 공통 기능
- 본인 계정 정보 조회
- 지도 탐색
- 공지사항 조회
- 역할별 바로가기 메뉴

## 3. 기술 스택
| 카테고리 | 사용 기술 |
| --- | --- |
| 애플리케이션 | Kotlin, Jetpack Compose, Material 3, Hilt, Retrofit |
| 백엔드 | Kotlin, Spring Boot, Spring Security, Spring Data JPA |
| 데이터베이스 | PostgreSQL, H2 (테스트용) |
| 인증 | Firebase Authentication |
| 외부 서비스 | Google Maps SDK for Android |
| 인프라| Docker, Docker Compose |
| 테스트 | Spring Boot Test, Mockito-Kotlin, JUnit |
| CI | Github Actions |

## 4. 아키텍쳐
애플리케이션에서는 MVVM 아키텍쳐 패턴을 적용했으며, 데이터 접근과 외부 서비스와의 통신을 담당하는 Repository 레이어를 별도로 구성했습니다. 서버에는 Controller, Service, Repository로 구성된 계층형 아키텍쳐를 적용했습니다.

```mermaid
flowchart TD

D[데이터베이스]
F[파이어베이스]

subgraph Application
V["액티비티(View)"]
VM[ViewModel]
AR[Repository]

V --> VM <--모델--> AR
end 

subgraph Server
C[Controller]
S[Service]
SR[Repository]

C <--DTO--> S <--엔티티--> SR
end

AR --로그인----> F --ID Token 반환--> AR
AR <--HTTP 통신--> C
SR --쿼리--> D --결과 반환--> SR

```

## 5. 레거시와 리빌드 기능 비교
리빌드에서는 기존 과제의 핵심 개념을 유지하면서 기능의 범위를 재조정했습니다. 일부 기능은 유지하거나 확장했으며, 새로운 기능을 도입하거나 기존 기능을 제외하기도 했습니다.

| 기능 | 리빌드에서의 변경 사항 |
| --- | --- |
| 회원가입 및 로그인 | Google 로그인 지원 추가됨 |
| 본인 계정 정보 조회 | 새롭게 추가됨 |
| 지도 기반 헌혈 장소 탐색 | 유지됨 |
| 현재 위치 표시 | 유지됨 |
| 경로 표시 | 삭제됨 |
| 헌혈 장소 관리 | 기존 헌혈 장소의 수정 및 삭제 기능 추가됨 |
| 혈액 부족 현황 관리 | 추가됨 |
| 혈액형 기반 헌혈 장소 필터링 | 추가됨 |
| 헌혈 예약 관리 | 예약 취소 및 결과 수정 기능 추가됨 |
| 기한이 지난 예약 자동 취소 | 추가됨 |
| 헌혈 내역 조회 | 추가됨 |
| 당일 예약 조회 | 추가됨 |
| 자원봉사 | 스태프의 헌혈 장소 배정으로 대체됨 |
| 스태프 신청 및 승인 | 추가됨 |
| 공지사항 | 푸시 알림 기능을 제외하고 유지 |
| 리포트 생성 및 헌혈자 명단 출력 | 제거됨 |

기존 과제의 요구사항에 특화된 일부 기능은 리빌드에서 제외했으며, 보다 포괄적이고 도메인에 적합한 헌혈 예약 및 관리 절차를 지원하기 위해 새로운 기능을 도입했습니다.

### 기술적 개선 사항
레거시 구현의 기술적 한계에 대한 상세 분석과 이를 개선하기 위해 리빌드 과정에서 내린 주요 설계 변경은 아래의 문서에서 확인할수 있습니다.

- [레거시 문제 분석](docs/rebuild/legacy-analysis-KR.md)
- [리빌드 해결 방안](docs/rebuild/rebuild-solutions-KR.md)
- [설계 변경 이력](docs/design-revisions-KR.md)

## 6. 재현
### 사전 준비 사항
Bloodmap을 로컬 환경에서 실행하려면 다음 툴과 서비스가 필요합니다.

| 요구사항 | 세부 사항 |
| --- | --- |
| JDK | 21 |
| Android Studio | AGP 9.0.1과 호환되는 버젼 |
| Android SDK | API 36 |
| Android Emulator | Google Play 서비스가 포함된 API 26 이상의 가상 디바이스 |
| Docker | Docker Compose가 포함된 Docker Engine |
| Firebase | Firebase Authentication |
| Google Cloud | Maps SDK for Android |

Gradle과 PostgreSQL은 Gradle Wrapper와 Docker Compose를 통해 구성되므로, 별도로 설치할 필요는 없습니다.

### 6.1. 리포 복제
```
git clone https://github.com/asteriskdevv/Bloodmap.git
cd Bloodmap
```

별도의 안내가 없는 한, 이후 소개되는 모든 명령어는 프로젝트의 루트 디렉토리에서 실행해야 합니다.

### 6.2. 안드로이드 개발 환경 설정
1. Android Studio에서 `android` 디렉토리를 엽니다.
2. 필요한 Android SDK를 설치하고 Gradle 프로젝트를 동기화합니다.
3. 사용 가능한 가상 디바이스가 없다면, Android Studio의 디바이스 매니저를 통해 생성합니다.
4. 아래의 명령어를 통해 디버그 서명 인증서의 SHA-1 지문을 확인합니다.
#### Windows
```
./android/gradlew.bat -p android signingReport
```
#### Linux / macOS
```
./android/gradlew -p android signingReport
```

출력 결과에서 `debug` 아래의 SHA-1 지문을 확인하고 따로 복사해 보관합니다. 이 지문은 이후 Firebase Console에서 Google 로그인을 설정할 때 필요합니다.

### 6.3. Google Maps 설정
1. Google Cloud Console에서 프로젝트를 생성하거나 기존 프로젝트를 선택합니다.
2. 프로젝트에 결제 계정을 연결합니다.
3. 상단 검색창에서 `Maps SDK for Android` 를 검색하고 `사용`을 선택합니다.
4. API 및 서비스 -> 사용자 인증 정보에서 API 키를 생성합니다.
5. 생성한 API 키의 사용 범위를 Maps SDK for Android로 제한합니다.

추가로 안드로이드 애플리케이션의 패키지 이름과 SHA-1 인증서 지문을 이용하여 API 키의 사용을 제한하는 것을 권장합니다.
생성된 API 키는 이후 환경변수 설정 단계에서 사용되므로 복사하여 보관합니다.

### 6.4. Firebase Authentication 설정
1. Firebase Console에서 프로젝트를 생성하거나 기존 Google Cloud 프로젝트에 Firebase를 추가합니다.
2. `io.github.asteriskdevv.bloodmap` 을 패키지 이름으로 Android 앱을 등록합니다.
3. 6.2절에서 확인한 SHA-1 지문을 등록합니다.
4. Authentication -> Sign-in method로 이동합니다.
5. `Email/Password`와 `Google` 로그인 제공업체를 활성화합니다.
6. 갱신된 `google-services.json` 파일을 다운로드합니다.
7. 다운로드 받은 파일을 아래의 경로에 넣습니다.
```
android/app/google-services.json
```
> [!IMPORTANT]
> Google 로그인을 활성화한 이후에 `google-services.json` 파일을 다운로드해야 합니다. 이전에 다운로드 받은 파일은 OAuth 클라이언트 정보가 없습니다.

### 6.5. 환경변수 설정
아래의 명령어를 사용하여 프로젝트 루트 디렉토리에 있는 `.env.example` 파일을 복사하여 `.env` 파일을 생성합니다.

#### Windows (PowerShell)
```
Copy-Item .env.example .env
```

#### Linux / macOS
```
cp .env.example .env
```

이후, `.env` 파일에 아래의 환경변수들을 설정합니다.
| 변수 | 설명 | 필수 여부 |
| --- | --- | --- |
| `MAPS_API_KEY` | Google Maps API 키 | 필수 |
| `BASE_URL` | Spring Boot 서버의 기본 URL. Android 에뮬레이터에서 실행하는 경우 `http://10.0.2.2:8080/` 을 사용합니다. URL은 반드시 `/`로 끝나야 합니다. | 필수 |
| `postgres_username` | PostgreSQL 사용자 이름 | 필수 |
| `postgres_password` | PostgreSQL 비밀번호 | 필수 |
| `admin_email` | 최초 계정 생성 시 ADMIN 역할을 부여할 계정의 이메일 주소 | 선택 |

> [!NOTE]
> 관리자 계정의 프로비저닝은 로컬 환경에서의 시연 및 테스트를 목적으로 하며, 이메일 인증을 요구하지 않습니다. 이 값을 이후에 변경하더라도 기존 계정에는 영향을 주지 않습니다.

### 6.6. 설정 적용
다음 명령어를 실행하여 앞서 설정한 환경변수를 애플리케이션과 서버에 각각 적용합니다.

#### Windows
```
./server/gradlew.bat -p server setup
```

#### Linux / macOS
```
./server/gradlew -p server setup
```

환경설정이 변경될 때마다 `setup` 명령어를 다시 실행합니다.
> [!NOTE]
> PostgreSQL의 사용자 이름과 비밀번호는 데이터베이스가 최초 초기화될 때만 적용됩니다.

### 6.7. 서버 실행
Docker가 실행 중이며 `5432` 및 `8080` 포트가 사용 가능한 상태인지 확인합니다.

#### Windows
```
./server/gradlew.bat -p server run
```

#### Linux / macOS
```
./server/gradlew -p server run
```

안드로이드 애플리케이션을 사용하는 동안 해당 터미널을 종료하지 않고 유지합니다.

### 6.8. 애플리케이션 실행
1. Android Studio에서 `android` 디렉토리를 엽니다.
2. Gradle 프로젝트를 동기화합니다.
3. Android 에뮬레이터를 실행합니다.
4. 애플리케이션을 빌드하고 실행합니다.

예시의 헌혈 장소를 확인하려면 에뮬레이터의 위치를 호주 멜버른으로 설정해야 합니다. 위치 설정 방법은 아래 단계들을 참고하시기 바랍니다.

#### 설정 패널 열기
아래 이미지에 표시된 점 세 개 버튼을 클릭하여 에뮬레이터의 확장 설정을 엽니다.
<img src="./images/location-setup-1.png">

#### 위치 설정
지도에서 원하는 위치를 선택하고 `Set Location` 을 클릭하여 적용합니다.
<img src="./images/location-setup-2.png">

Bloodmap은 기기에 설정된 날짜와 시간대를 기준으로 헌혈 예약을 신청하고 조회하므로, 실제 사용 중인 시간대와 에뮬레이터의 시간대가 다를 경우, 의도한 예약 시각이나 당일 예약 조회 결과에 차이가 발생할 수 있으므로 시간대 또한 본인의 시간대로 설정해야 합니다. 설정 방법은 아래 단계들을 참고하시기 바랍니다.

#### 설정 열기
에뮬레이터 상단의 동그라미로 표시된, 홈 버튼을 눌러 배경화면으로 나온 뒤, 아래 이미지의 우측 하단에 표시된 배경화면의 Settings 앱을 찾아서 엽니다.
<img src="./images/zone-setup-1.png">

#### 시간대 설정 찾기
상단의 검색창에 `Date & time` 을 입력하여 설정으로 들어갑니다.
<img src="./images/zone-setup-2.png">

#### 시간대 설정하기
`Time zone` 항목 밑에서 시간대를 본인이 위치한 시간대로 설정합니다. 설정이 비활성화되어 있는 경우, `Automatic time zone`, `Use location for time zone` 항목을 비활성화하고 시간대를 수동으로 설정합니다.

## 7. 테스트
서버에는 API 엔드포인트, 비즈니스 규칙, 입력값 검증 및 역할 기반 접근 제어를 검증하는 통합 테스트가 포함되어 있습니다.

테스트에서는 별도의 인메모리 H2 데이터베이스를 사용하고, JWT 인증을 모킹하여, PostgreSQL 및 Firebase Authentication에 의존하지 않고 테스트를 실행할 수 있도록 구성했습니다.

통합 테스트는 아래 명령어를 통해 로컬 환경에서 실행할 수 있으며, Push 및 Pull Request 발생 시마다 Github Actions 워크플로우를 통해 자동으로 실행됩니다.

### 테스트 실행
#### Windows
```
./server/gradlew.bat -p server test
```

#### Linux / macOS
```
./server/gradlew -p server test
```

## 8. 알려진 문제
- `Google 로그인` 을 통해 새로운 Google 계정을 추가하는 과정에서 간헐적으로 로그인이 중단되는 현상이 있습니다. 정확한 원인은 아직 확인되지 않았으며, 로그인을 재시도하면 정상적으로 진행되는 경우가 있습니다.

## 9. 기술 문서
- [API 계약](./docs/api-contract-KR.md)
- [앱 모델](./docs/app-model-KR.md)
- [데이터 모델](./docs/data-model-KR.md)
- [레거시 문제 분석](docs/rebuild/legacy-analysis-KR.md)
- [리빌드 해결 방안](docs/rebuild/rebuild-solutions-KR.md)
- [설계 변경 이력](docs/design-revisions-KR.md)
