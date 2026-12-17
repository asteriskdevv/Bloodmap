# Rebuild solutions
This documentation covers the solutions applied to mitigate the issues identified from `legacy-analysis-EN.md`.
Solutions are labelled according to the issues that can be found from `legacy-analysis-EN.md`.
e.g. Issue for the solution `A1 - String interpolation` can be found on `A1 - Hardcoded strings` from `legacy-analysis-EN.md`.

# A
## A1, A2 - Introducing models and defining responsibility boundaries
The rebuild introduces application models to handle the data provided from the server as an object, and to preserve the model available across the actvitiy's context.

- Model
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

- Model usage for marker placements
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

The rebuild also introduces DTOs to selectively export only required data from the server, and to limit the application not to be aware of server's database scheme.
Although the legacy's behaviour does not include any sensitive information, it is risky if the database schema changes and include a sensitive information.

- Marker Entity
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

Since `deletedAt` is a property of the Marker entity which describes if the marker is deleted or not, and it is unnecessary for the application to construct Google Maps API Marker object, it is excluded from the response of the server.

# B
## B1, B3 - Introduce constraints and validation
The rebuild applies constraints to the entities to ensure the data integrity, and server-side validation to accept valid requests only.

- Constraint on Marker Entity
```
class Marker(
    ...

    @Column(name = "name", length = 150, nullable = false, unique = true)
    var name: String,

    ...
)
```

- Constraint on User Entity
```
class User (
    ...

    @Column(name = "firebase_uid", length = 128, nullable = false, unique = true)
    val firebaseUid: String,

    ...
)
```

- Validation configuration on Controller
```
@ResponseStatus(HttpStatus.CREATED)
@PostMapping("/markers")
fun postMarker(@AuthenticationPrincipal jwt: Jwt, @Valid @RequestBody markerRequest: MarkerRequest) : MarkerResponse {
    return markerService.postMarker(jwt, markerRequest)
}
```

- Validation on DTO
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

- Integration test on Validation
```
@Test
fun postMarkersWithInvalidLatitude() {
    userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
    testHelpers.postRequestsWithBody("/markers", MockTokens.getAdminMockToken(),
        MarkerRequest(name = "MockMarker", lat = 999.9, lng = 0.0)).isBadRequest
}
```

## B2 - Introduce Enum variables
The rebuild replaces legacy's plain-text based `role` and `bloodtype` with Enum variables, ensuring that data is expressed with consistency and restricted to be a fixed set of values.

- BloodType Enum on application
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

- Enum usage on the Dropdown menu items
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

This method eliminates the possibility of creating an invalid value from the legacy's plain-text input on the bloodtype selection with Enum entries.

# C
## C1, C2, C3 - Delegated authentication and server-side authorization
Compared to the previous approach of storing passwords in the server's database and handling `role` on the client side, the rebuild adopts a newer approach that delegates credential verification and ID toekn issuance to Firebase Authentication.

With this approach, Firebase manages and verifies user credentials and issues an ID token upon successful authentication. The client then attaches the ID token to the `Authorization` header of each request as a Bearer token.

Upon receiving a request, Spring Security validates the token, and the server extracts the Firebase UID from the verified token to identify the corresponding user in the database.

- Account provisioning (`GET /me request`)
```mermaid
sequenceDiagram

participant C as Client
participant F as Firebase
participant S as Server
participant D as Database

C ->> F: Login(email, password)
F -->> C: ID token (JWT)
C ->> S: Sends a request with a Bearer token
S ->> S: Spring Security validates the JWT
break Invalid token
S -->> C: 401 UNAUTHORIZED
end
S ->> S: Extracts the Firebase UID from the JWT
S ->> D: Finds a user by UID
alt User does not exist
D -->> S: No matching user found
S ->> D: Creates an account with the Firebase UID
D -->> S: Created user account
else User exists
D -->> S: User account
end
S -->> C: 200 OK
```

- Authorization for role-restricted endpoints
```mermaid
sequenceDiagram

participant C as Client
participant F as Firebase
participant S as Server
participant D as Database

C ->> F: Login(email, password)
F -->> C: ID token (JWT)
C ->> S: Sends a request with a Bearer token
S ->> S: Spring Security validates the JWT
break Invalid token
S -->> C: 401 UNAUTHORIZED
end
S ->> S: Extracts the Firebase UID from the JWT
S ->> D: Finds a user by UID
break User not found
D -->> S: No matching user found
S -->> C: 404 NOT FOUND
end
D -->> S: User account
S ->> S: Verifies the user's role
alt User has the required role
S -->> C: 200 OK & Response body
else User lacks the required role
S -->> C: 403 FORBIDDEN
end
```

# D
## D1, D3 - Separation of responsibility and resource management
In the legacy application, multiple responsibilities including UI rendering, HTTP communication and I/O operations, were concentrated in a single class.
The rebuild applies the principle of separation of concerns through MVVM on the client side, and a layered architecture on the server side.

Each component is responsible for the following operations.
- Application
| Component | Responsibilities |
| --- | --- |
| View(Activity) | Rendering the UI, handling user interactions and observing UI state changes, reflecting the UI state to the UI. |
| ViewModel | Managing UI state, validating user input and coordinating operations with repositories. |
| Model(Repository) | Communicating with server, converting response data into application models. |

- Server
| Component | Responsibilities |
| --- | --- |
| Controller | Handling HTTP requests, accepting request data and returning HTTP responses. |
| Service | Executing business logic, enforcing authorization rules and managing database transactions. |
| Repository | Accessing the database, executing queries and managing data persistence. |

By separating these responsibilities, the rebuild reduces the impact of changes across components, improving maintainability and facilitating future feature expansion.

In addition to the benefit of maintainability, the rebuild centralizes the creation and management of reusable instances through the Singleton design pattern and dependency injection.

- HTTP communication
`RetrofitClient` is implemented as a Singleton object that initializes and retains a shared Retrofit instance and its associated API services.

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

- Dependency injection through Hilt
`AuthRepository` is configured as a Singleton using Hilt and injected into multiple ViewModels, allowing them to share same instances and its cached account information.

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

## D2 - Asynchronous operations and shared variable reference
In the legacy application, `mId` was modified by asynchronous callbacks and referenced by multiple operations.
Since asyncrhronous requests could complete in a different order from the order in which they were initiated, subsequent operation could reference an incorrect marker ID.

Although the rebuild still maintains the shared mutable state, operation-specific identifiers are explciitly passed as method argument and captured by lambda callbacks. This allows each callback to retain the identifier associated with its own operation, regardless of the order in which asynchronous requests complete.

- Use of shared mutable variable, and reference within lambda callback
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

This improvement on asynchronous operation is not only applied to the shared variable reference, but also applied to posting data and updating UI accordingly.

In the legacy application, newly created markers were displayed on the map before the server confirmed their creation. 
With the adoption of improved asynchronous operation, creating marker now is validated, passed to the server, and is updated to UI depending on the server's response.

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

## D4 - Improved location permission handling
In the legacy application, access to the user's current location depended on multiple permissions, including storage and notification permissions that were unrelated to location retrieval.

The rebuild limits the permission request to `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION`, removing unnecessary permission request for permission retrieval.

Furthermore, the legacy application requested permissions through `MainActivity` without forwarding the results to `MapFragment`, preventing location retrieval upon initial permission approval.

In the rebuild, `MapActivity` uses the Activity Result API to request permissions and handle the results directly. Once the permission request is resolved, map initialization proceeds regardless of whether the user grants or denies access.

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

Location retreival is delegated to `LocationProvider`, which checks the permissions and returns the user's cooridnates when available.
If location access is denied or retrieval is failed, `LocationProvider` returns `null`, allwoing map initialization to continue without the user's current location.
