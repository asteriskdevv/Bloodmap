# 리빌드의 해결 방안
이 문서는 `legacy-analysis-KR.md` 에서 식별된 문제들을 개선하기 위해 리빌드에서 적용한 해결 방안들을 다루고 있습니다.
각 해결 방안은 `legacy-analysis-KR.md` 에서 확인할 수 있는 문제들의 항목 번호에 따라 분류되어 있습니다.
예를 들어, `A1 - 문자열 보간 도입` 에 대응하는 문제는 `legacy-analysis-KR.md` 의 `A1 - 하드코딩된 문자열` 에서 확인할 수 있습니다.

# A
## A1, A2 - 모델의 도입과 책임 경계 정의
리빌드에서는 서버로부터 전달받은 데이터를 객체로 관리하고, 액티비티 내에서 해당 객체를 지속적으로 사용할 수 있도록 앱 모델을 도입했습니다.

- 모델
```
data class Marker(
    val id: Long,
    val name: String,
    val lat: Double,
    val lng: Double,
    val shortages: Set<BloodType>
) {
    fun toLatLng() : LatLng {
        return LatLng(lat, lng)
    }
}
```

- 마커 배치에서의 모델 활용
```
if(!markers.isEmpty()) {
    for (serverMarker in markers) {
        val markerState = rememberUpdatedMarkerState()
        markerState.position = LatLng(serverMarker.lat, serverMarker.lng)
        MapMarker(
            state = markerState,
            title = serverMarker.name,
            onClick = {
                selectedMarker = serverMarker
                false
            }
        )
    }
}
```

또한 서버에서는 필요한 데이터만을 선택적으로 내보내고, 앱이 서버의 데이터베이스 스키마를 모르게 하기 위해 DTO를 도입했습니다.
비록 레거시의 구현에서는 해당 응답에 민감한 정보가 포함되지 않았으나, 이후 데이터베이스 스키마가 변경되어 민감한 정보가 포함될 경우 해당 정보가 노출될 위험이 있습니다.

- 마커 엔티티
```
@Entity
@Table(name = "markers")
class Marker(
    @Id
    @GeneratedValue
    val id: Long? = null,

    @Column(name = "name", length = 150, nullable = false, unique = true)
    var name: String,

    @Column(name = "lat", nullable = false)
    var lat: Double,

    @Column(name = "lng", nullable = false)
    var lng: Double,

    @Column(name = "deleted_at", nullable = true)
    var deletedAt: Instant? = null,

    @Column(name = "blood_type", nullable = true)
    @ElementCollection
    @CollectionTable(name = "marker_blood_shortages", joinColumns = [JoinColumn(name = "marker_id")])
    @Enumerated(EnumType.STRING)
    var shortages: Set<BloodType> = emptySet()
)
```

- MarkerResponse DTO
```
data class MarkerResponse(
    val id: Long,
    val name: String,
    val lat: Double,
    val lng: Double,
    val shortages: Set<BloodType>
)
```

`deletedAt` 은 마커의 삭제 여부를 나타내는 마커 엔티티의 프로퍼티입니다. 해당 정보는 앱에서 구글 맵 API의 마커 객체를 생성하는 데 필요하지 않으므로 서버 응답에서 제외되었습니다.

# B
## B1, B3 - 제약 조건 및 유효성 검증 도입
리빌드에서는 데이터의 무결성을 보장하기 위해 엔티티에 제약 조건을 적용하고, 유효한 요청만을 수용하도록 유효성 검증을 도입했습니다.

- 마커 엔티티의 제약 조건
```
class Marker(
    ...

    @Column(name = "name", length = 150, nullable = false, unique = true)
    var name: String,

    ...
)
```

- 사용자 엔티티의 제약 조건
```
class User (
    ...

    @Column(name = "firebase_uid", length = 128, nullable = false, unique = true)
    val firebaseUid: String,

    ...
)
```

- 컨트롤러의 유효성 검증 설정
```
@ResponseStatus(HttpStatus.CREATED)
@PostMapping("/markers")
fun postMarker(@AuthenticationPrincipal jwt: Jwt, @Valid @RequestBody markerRequest: MarkerRequest) : MarkerResponse {
    return markerService.postMarker(jwt, markerRequest)
}
```

- 생성 요청 DTO의 유효성 검증
```
data class MarkerRequest(
    @NotBlank
    @Size(max = 100)
    val name: String,

    @DecimalMin("-90")
    @DecimalMax("90")
    val lat: Double,

    @DecimalMin("-180")
    @DecimalMax("180")
    val lng: Double
)
```

- 유효성 검증에 대한 통합 테스트
```
@Test
fun postMarkersWithInvalidLatitude() {
    userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
    testHelpers.postRequestsWithBody("/markers", MockTokens.getAdminMockToken(),
        MarkerRequest(name = "MockMarker", lat = 999.9, lng = 0.0)).isBadRequest
}
```

## B2 - Enum 변수의 도입
리빌드에서는 레거시에서 일반 문자열로 다루어지던 `role` 과 `bloodtype` 을 Enum 변수로 대체하여, 데이터 표현의 일관성을 유지하고, 사전에 정의된 값만을 사용할 수 있게 제한했습니다.

- 앱의 `BloodType` Enum 변수
```
enum class BloodType(
    val label: String
) {
    A_POS("A+"),
    B_POS("B+"),
    O_POS("O+"),
    AB_POS("AB+"),
    A_NEG("A-"),
    B_NEG("B-"),
    O_NEG("O-"),
    AB_NEG("AB-"),
}
```

- 드롭다운 메뉴 항목에서의 Enum 변수 활용
```
inline fun <reified T: Enum<T>>DialogDropdownItems(
    selected: T,
    textFieldState: TextFieldState,
    crossinline onItemSelected: (T) -> Unit,
) {
    val candidates = enumEntries<T>().filterNot {
        if(T::class == DonationStatus::class) it == selected || it == DonationStatus.PENDING
        else it == selected
    }

    for(candidate in candidates) {
        DropdownMenuItem(
            text = { Text(candidate.toString()) },
            onClick = {
                textFieldState.setTextAndPlaceCursorAtEnd(candidate.toString())
                onItemSelected(candidate)
            }
        )
    }
}
```

이러한 방식으로 혈액형 선택에 Enum의 상수들을 활용하여, 레거시에서 사용자가 문자열을 직접 입력함으로써 발생할 수 있었던 유효하지 않은 값 생성을 차단했습니다.

# C
## C1, C2, C3 - 인증 위임 및 서버 측 인가
기존에는 서버의 데이터베이스에 비밀번호를 저장하고 클라이언트에서 `role` 을 관리했으나, 리빌드에서는 사용자의 인증 정보 검증과 ID 토큰 발급을 Firebase Authentication에 위임하는 방식을 도입했습니다.

이러한 방식에서 Firebase는 사용자의 인증 정보를 관리하고 검증하며, 인증에 성공할 경우 ID 토큰을 발급합니다. 이후, 클라이언트는 각 요청의 `Authorization` 헤더에 해당 ID 토큰을 Bearer 토큰으로 첨부합니다.

요청을 수신하면 Spring Security가 토큰의 유효성을 검증하고, 서버는 검증된 토큰으로부터 Firebase UID를 추출하여 데이터베이스에서 해당 사용자를 식별합니다.

- 계정 프로비저닝 (`GET /me` 요청)
```mermaid
sequenceDiagram

participant C as 클라이언트
participant F as 파이어베이스
participant S as 서버
participant D as 데이터베이스

C ->> F: 로그인(이메일, 비밀번호)
F -->> C: ID 토큰 (JWT)
C ->> S: Bearer 토큰을 포함한 요청 전송
S ->> S: Spring Security를 통한 JWT 검증
break 토큰이 유효하지 않을 경우
S -->> C: 401 UNAUTHORIZED
end
S ->> S: JWT로부터 Firebase UID 추출
S ->> D: UID를 기반으로 사용자 조회
alt 사용자가 존재하지 않을 경우
D -->> S: 일치하는 사용자 없음
S ->> D: Firebase UID를 사용하여 계정 생성
D -->> S: 생성된 사용자 계정
else 사용자가 존재할 경우
D -->> S: 사용자 계정
end
S -->> C: 200 OK
```

- 역할에 따라 접근이 제한된 엔드포인트에 대한 접근
```mermaid
sequenceDiagram

participant C as 클라이언트
participant F as 파이어베이스
participant S as 서버
participant D as 데이터베이스

C ->> F: 로그인(이메일, 비밀번호)
F -->> C: ID 토큰 (JWT)
C ->> S: Bearer 토큰을 포함한 요청 전송
S ->> S: Spring Security를 통한 JWT 검증
break 토큰이 유효하지 않을 경우
S -->> C: 401 UNAUTHORIZED
end
S ->> S: JWT로부터 Firebase UID 추출
S ->> D: UID를 기반으로 사용자 조회
break 사용자가 존재하지 않을 경우
D -->> S: 일치하는 사용자 없음
S -->> C: 404 NOT FOUND
end
D -->> S: 사용자 계정
S ->> S: 사용자 계정의 역할 검증
alt 사용자가 엔드포인트가 요구하는 역할을 가진 경우
S -->> C: 200 OK & 응답 본문
else 사용자가 엔드포인트가 요구하는 역할에 미달하는 경우
S -->> C: 403 FORBIDDEN
end
```

# D
## D1, D3 - 책임 분리 및 자원 관리
레거시 앱에서는 UI 렌더링, HTTP 통신, I/O 작업을 포함한 여러 책임이 하나의 클래스에 밀집되어 있었습니다.
리빌드에서는 클라이언트에 MVVM을, 서버에 계층형 아키텍쳐를 적용하여 관심사 분리 원칙을 도입했습니다.

각 구성 요소는 다음과 같은 책임을 가집니다.
- 앱
| 구성 요소 | 책임 |
| --- | --- |
| View(Activity) | UI 렌더링, 사용자 상호작용 처리, UI 상태 변화 관측 및 화면 반영 |
| ViewModel | UI 상태 관리, 사용자 입력값 검증 및 Repository와의 작업 조율 |
| Model(Repository) | 서버와의 통신 및 응답 데이터를 앱 모델로 변환 |

- 서버
| 구성 요소 | 책임 |
| --- | --- |
| Controller | HTTP 요청 처리, 요청 데이터 수신 및 HTTP 응답 반환 |
| Service | 비즈니스 로직 수행, 권한 검증 및 데이터베이스 트랜잭션 관리 |
| Repository | 데이터베이스 접근, 쿼리 실행 및 데이터 영속성 관리 |

이러한 책임 분리를 통해 특정 구성 요소의 변경이 다른 구성 요소에 미치는 영향을 줄이고 유지보수성을 개선하여 향후 기능 확장을 용이하게 했습니다.
또한, 싱글턴 디자인 패턴과 의존성 주입을 통해 재사용 가능한 인스턴스의 생성과 관리를 중앙화했습니다.

- HTTP 통신
`RetrofitClient` 는 공유 Retrofit 인스턴스와 이에 연결된 API 서비스 인스턴스들을 초기화하고 보관하는 싱글턴 객체로 구현했습니다.

```
object RetrofitClient {
    var retrofit: Retrofit? = null

    fun getClient() : Retrofit {
        if(retrofit == null) {
            val gson = GsonBuilder()
                .registerTypeAdapter(Instant::class.java, InstantTypeAdapter())
                .create()

            retrofit = Retrofit.Builder()
                .baseUrl(BuildConfig.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
        }
        return requireNotNull(retrofit)
    }
}
```

- Hilt를 통한 의존성 주입
`AuthRepository` 는 Hilt를 통해 싱글턴으로 구성하고 여러 ViewModel들에 주입하여, 각 ViewModel이 동일한 인스턴스와 해당 인스턴스에 캐싱된 계정 정보를 공유할 수 있도록 했습니다.

```
@Singleton
class AuthRepository @Inject constructor(
    private val tokenProvider: TokenProvider
) {
    ...
}
```

```
@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository
    ...
) : ViewModel() {
    ...
}
```

## D2 - 비동기 작업 및 공유 변수 참조
레거시 앱에서는 비동기 콜백을 통해 `mId` 값이 변경되었으며, 여러 작업에서 해당 변수를 참조했습니다.
비동기 요청은 시작한 순서와 다른 순서로 완료될 수 있으므로, 후속 작업에서 의도하지 않은 마커 ID를 참조할 가능성이 있었습니다.

리빌드에서도 여전히 가변 공유 상태를 유지하고 있으나, 개별 작업에 필요한 식별자는 메서드의 인자로 명시적으로 전달하고 람다 콜백에서 이를 포획하여 사용하도록 구현했습니다. 이를 통해 비동기 요청이 완료되는 순서와 관계없이 각 콜백이 자신이 수행하는 작업에 필요한 식별자를 맥락에 보관하여 참조할 수 있게 되었습니다.

- 가변 공유 변수의 사용 및 람다 콜백 내부에서의 참조
```
fun DisplayMap(
    account: AccountModels?,
    cameraPosition: CameraPositionState
) {
    var selectedMarker by remember { mutableStateOf<Marker?>(null) }
    val displayMarker = selectedMarker
    ...
}
```
```
ConfirmDeleteMarkerDialog(
    state = state,
    onDismissRequest = { if(state != ViewState.LOADING) isDeleteMarkerBtnPressed = false },
    onDeleteConfirmationSubmit = { mapViewModel.deleteMarker(displayMarker.id) }
)
```
```
fun deleteMarker(id: Long) {
    ...
    mapRepository.deleteMarker(
        id = id,
        ...
        onSuccess = {
            val updatedMarkersList = mapActivityState.markers.filterNot { it.id == id }
            ...
        }
    )
}
```

이러한 비동기 작업 처리의 개선은 공유 변수의 참조뿐만 아니라, 데이터를 서버에 전송하고 그 결과에 따라 UI를 갱신하는 과정에도 적용했습니다.

레거시 앱에서는 새롭게 생성한 마커가 서버에서 생성에 성공했는지 확인하기 전에 지도에 표시되었습니다.

리빌드에서는 마커 생성 시 입력값을 검증한 뒤 서버에 요청을 전송하고, 서버의 응답 결과에 따라 UI를 갱신하도록 비동기 작업 처리 방식을 개선했습니다.

```
CreateMarkerDialog(
    ...
    onCreateSubmit = { name, lat, lng ->
        val latDouble = lat.toDoubleOrNull()
        val lngDouble = lng.toDoubleOrNull()
        mapViewModel.postMarker(name, latDouble, lngDouble)
    },
    ...
)
```
```
fun postMarker(name: String, lat: Double?, lng: Double?) {
    ...
    if(!validateLatLng(lat, lng)) return

    mapRepository.createMarker(
        name = name,
        lat = lat!!,
        lng = lng!!,
        onFailure = { error ->
            mapActivityState = mapActivityState.copy(
                state = ViewState.IDLE,
                postMarkerResult = false,
                postMarkerError = error
            )
            uiState.value = mapActivityState
        },
        onSuccess = { marker ->
            mapActivityState = mapActivityState.copy(
                state = ViewState.IDLE,
                postMarkerResult = true,
                postMarkerError = null,
                markers = mapActivityState.markers.plus(marker)
            )
            uiState.value = mapActivityState
        }
    )
}
```

## D4 - 위치 권한 처리 개선
레거시 앱에서는 사용자의 현재 위치를 획득하기 위해 위치정보 획득과 무관한 저장소 및 알림 권한을 포함하여 여러 권한을 허용해야 했습니다.

리빌드에서는 권한 요청을 `ACCESS_FINE_LOCATION` 과 `ACCESS_COARSE_LOCATION` 으로 제한하여 위치정보 획득에 불필요한 권한 요청을 제거했습니다.

또한, 레거시 앱에서는 `MainActivity` 를 통해 권한을 요청했으나, 그 결과를 `MapFragment` 에 전달하지 않아 최초 권한 승인 시 현재 위치를 획득할 수 없었습니다.

리빌드에서는 `MapActivity` 가 Activity Result API를 사용하여 권한을 요청하고, 그 결과를 직접 처리합니다. 권한 요청에 대해 사용자가 응답하면, 권한 허용 및 거부 여부와 관계없이 지도 초기화를 진행합니다.

```
private val locationPermissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions: Map<String, Boolean> ->
    isLocationPermissionGranted.value = (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true &&
        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true)
    mapViewModel.prepareMap(isRedirected.value)
}
```
```
fun getLocation(onComplete: (LatLng?) -> Unit) {
    val permission = Manifest.permission.ACCESS_COARSE_LOCATION
    val result = ContextCompat.checkSelfPermission(context, permission)
    if(result != PERMISSION_GRANTED) {
        onComplete(null)
        return
    }

    val cancellationToken = CancellationTokenSource().token
    LocationServices.getFusedLocationProviderClient(context)
        .getCurrentLocation(PRIORITY_HIGH_ACCURACY, cancellationToken).addOnCompleteListener { task ->
            if(task.isSuccessful) {
                if(task.result != null) {
                    onComplete(LatLng(task.result.latitude, task.result.longitude))
                } else {
                onComplete(null)
            }
        } else {
            onComplete(null)
        }
    }
}
```

위치 획득은 `LocationProvider` 에 위임되어, 위치 접근 권한을 확인하고 사용자의 현재 위치를 획득할 수 있는 경우, 해당 좌표를 콜백을 통해 전달합니다.
위치 접근 권한이 거부되었거나 위치 획득에 실패한 경우에는 `null`을 전달하여, 사용자의 현재 위치정보 없이도 지도 초기화가 진행될 수 있도록 했습니다.
