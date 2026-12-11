package io.github.asteriskdevv.bloodmap.activities

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerColors
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker.PERMISSION_GRANTED
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.LocationRequest.PRIORITY_HIGH_ACCURACY
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.DefaultMapProperties
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.R
import io.github.asteriskdevv.bloodmap.stateObjects.MapActivityState
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.enums.PeriodType
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DialogDropdownItems
import io.github.asteriskdevv.bloodmap.helpers.DialogDropdownMenu
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.DisplayRows
import io.github.asteriskdevv.bloodmap.helpers.LabelledBtn
import io.github.asteriskdevv.bloodmap.helpers.LabelledWeightBtn
import io.github.asteriskdevv.bloodmap.helpers.MenuDrawer
import io.github.asteriskdevv.bloodmap.helpers.Theme
import io.github.asteriskdevv.bloodmap.helpers.displayError
import io.github.asteriskdevv.bloodmap.models.AccountModels
import io.github.asteriskdevv.bloodmap.models.Admin
import io.github.asteriskdevv.bloodmap.models.Marker
import io.github.asteriskdevv.bloodmap.models.Staff
import io.github.asteriskdevv.bloodmap.models.User
import io.github.asteriskdevv.bloodmap.viewmodels.MapViewModel
import kotlinx.coroutines.launch
import kotlin.collections.plus
import com.google.maps.android.compose.Marker as MapMarker

@AndroidEntryPoint
class MapActivity : AppCompatActivity() {
    private val mapViewModel: MapViewModel by viewModels()
    private var isLocationPermissionGranted = mutableStateOf<Boolean>(false)
    private val locationPermissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions: Map<String, Boolean> ->
        isLocationPermissionGranted.value = (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true &&
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true)
        mapViewModel.prepareMap(isRedirected.value)
    }
    private var isRedirected = mutableStateOf<Boolean>(false)
    private val snackBarHostState = SnackbarHostState()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()

        isRedirected.value = intent.getBooleanExtra("isRedirected", false)

        val fineLocation = Manifest.permission.ACCESS_FINE_LOCATION
        val coarseLocation = Manifest.permission.ACCESS_COARSE_LOCATION
        val checkFineLocation = ContextCompat.checkSelfPermission(this@MapActivity, fineLocation)
        val checkCoarseLocation = ContextCompat.checkSelfPermission(this@MapActivity, coarseLocation)

        if(checkFineLocation != PERMISSION_GRANTED || checkCoarseLocation != PERMISSION_GRANTED) {
            locationPermissions.launch(input = arrayOf(fineLocation, coarseLocation))
        } else {
            isLocationPermissionGranted.value = true
            mapViewModel.prepareMap(isRedirected.value)
        }

        mapViewModel.uiState.observe(this@MapActivity, Observer { mapActivityState ->
            val accountResult = mapActivityState?.getMyAccountResult
            val accountError = mapActivityState?.getMyAccountError ?: "An error occurred fetching account information"
            val markersResult = mapActivityState?.getAllMarkersResult
            val markersError = mapActivityState?.getAllMarkersError ?: "An error occurred fetching markers information"
            val postDonationResult = mapActivityState?.postDonationResult
            val postDonationError = mapActivityState?.postDonationError ?: "An error occurred creating a donation"
            val scheduleVerificationResult = mapActivityState?.scheduleVerificationResult
            val scheduleVerificationError = mapActivityState?.scheduleVerificationError ?: "An error occurred validating the schedule time"
            val updateMarkerResult = mapActivityState?.updateMarkerResult
            val updateMarkerError = mapActivityState?.updateMarkerError ?: "An error occurred updating the marker detail"
            val latLngValidationResult = mapActivityState?.latLngValidationResult
            val latLngValidationError = mapActivityState?.latLngValidationError ?: "An error occurred validating the latitude and longitude"
            val postMarkerResult = mapActivityState?.postMarkerResult
            val postMarkerError = mapActivityState?.postMarkerError ?: "An error occurred creating a marker"
            val deleteMarkerResult = mapActivityState?.deleteMarkerResult
            val deleteMarkerError = mapActivityState?.deleteMarkerError ?: "An error occurred deleting a marker"
            val assignMarkerResult = mapActivityState?.assignMarkerResult
            val assignMarkerError = mapActivityState?.assignMarkerError ?: "An error occurred assigning self to a marker"
            val unassignMarkerResult = mapActivityState?.unassignMarkerResult
            val unassignMarkerError = mapActivityState?.unassignMarkerError ?: "An error occurred removing assigned marker"
            val modifyShortagesResult = mapActivityState?.modifyShortagesResult
            val modifyShortagesError = mapActivityState?.modifyShortagesError ?: "An error occurred modifying the shortages list"
            val getMyDonationResult = mapActivityState?.getMyDonationResult
            val getMyDonationError = mapActivityState?.getMyDonationError ?: "An error occurred fetching reservations from the server"
            val getAppliedMarkerResult = mapActivityState?.getAppliedMarkerResult
            val getAppliedMarkerError = mapActivityState?.getAppliedMarkerError ?: "An error occurred fetching applied marker from the server"
            val getAssignedMarkerResult = mapActivityState?.getAssignedMarkerResult
            val getAssignedMarkerError = mapActivityState?.getAssignedMarkerError ?: "An error occurred fetching assigned marker from the server"

            if(accountResult == false) {
                displayError(lifecycleScope, snackBarHostState, accountError) {
                    finish()
                }
                mapViewModel.resetResults()

            }
            if(markersResult == false) {
                displayError(lifecycleScope, snackBarHostState, markersError)
                mapViewModel.resetResults()
            }
            if(postDonationResult == false) {
                displayError(lifecycleScope, snackBarHostState, postDonationError)
                mapViewModel.resetResults()
            }
            if(scheduleVerificationResult == false) {
                displayError(lifecycleScope, snackBarHostState, scheduleVerificationError)
                mapViewModel.resetResults()
            }
            if(updateMarkerResult == false) {
                displayError(lifecycleScope, snackBarHostState, updateMarkerError)
                mapViewModel.resetResults()
            }
            if(latLngValidationResult == false) {
                displayError(lifecycleScope, snackBarHostState, latLngValidationError)
                mapViewModel.resetResults()
            }
            if(postMarkerResult == false) {
                displayError(lifecycleScope, snackBarHostState, postMarkerError)
                mapViewModel.resetResults()
            }
            if(deleteMarkerResult == false) {
                displayError(lifecycleScope, snackBarHostState, deleteMarkerError)
                mapViewModel.resetResults()
            }
            if(assignMarkerResult == false) {
                displayError(lifecycleScope, snackBarHostState, assignMarkerError)
                mapViewModel.resetResults()
            }
            if(unassignMarkerResult == false) {
                displayError(lifecycleScope, snackBarHostState, unassignMarkerError)
                mapViewModel.resetResults()
            }
            if(modifyShortagesResult == false) {
                displayError(lifecycleScope, snackBarHostState, modifyShortagesError)
                mapViewModel.resetResults()
            }
            if(getMyDonationResult == false) {
                displayError(lifecycleScope, snackBarHostState, getMyDonationError)
                mapViewModel.resetResults()
            }
            if(getAppliedMarkerResult == false) {
                displayError(lifecycleScope, snackBarHostState, getAppliedMarkerError)
                mapViewModel.resetResults()
            }
            if(getAssignedMarkerResult == false) {
                displayError(lifecycleScope, snackBarHostState, getAssignedMarkerError)
                mapViewModel.resetResults()
            }
        })

        setContent {
            Theme.GetTheme {
                MapView()
            }
        }
    }


    @Composable
    fun MapView() {
        val mapActivityState: MapActivityState? by mapViewModel.uiState.observeAsState()
        val account = mapActivityState?.signedAccount
        val location = mapActivityState?.location
        val appliedMarker = mapActivityState?.appliedMarker
        val assignedMarker = mapActivityState?.assignedMarker
        val isMapLoadable = mapActivityState?.isMapLoadable
        val state = mapActivityState?.state

        Scaffold(
            snackbarHost = {
                SnackbarHost(hostState = snackBarHostState)
            }
        ) { innerPadding ->
            Column(modifier = Modifier.fillMaxWidth().padding(innerPadding)) {
                DisplayMenu(account = account) {
                    Box() {
                        if(isMapLoadable == true) {
                            val cameraPosition =
                                rememberCameraPositionState(init = {
                                    when(account) {
                                        is User -> {
                                            if(appliedMarker != null) {
                                                position = CameraPosition.fromLatLngZoom(appliedMarker.toLatLng(), 10f)
                                            } else {
                                                if(location != null) {
                                                    position = CameraPosition.fromLatLngZoom(location, 10f)
                                                }
                                            }
                                        }
                                        is Staff -> {
                                            if(assignedMarker != null) {
                                                position = CameraPosition.fromLatLngZoom(assignedMarker.toLatLng(), 10f)
                                            } else {
                                                if(location != null) {
                                                    position = CameraPosition.fromLatLngZoom(location, 10f)
                                                }
                                            }
                                        }
                                        is Admin -> {
                                            if(location != null) {
                                                position = CameraPosition.fromLatLngZoom(location, 10f)
                                            }
                                        }
                                    }
                                })
                            DisplayMap(account, cameraPosition)
                            if(state == ViewState.LOADING) DisplayLoading()
                        }
                        else DisplayLoading()
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun DisplayMap(
        account: AccountModels?,
        cameraPosition: CameraPositionState
    ) {
        var selectedMarker by remember { mutableStateOf<Marker?>(null) }
        val displayMarker = selectedMarker
        var isDonationApplicationBtnPressed by remember { mutableStateOf(false) }
        var isModifyMarkerBtnPressed by remember { mutableStateOf(false) }
        var isCreateMarkerBtnPressed by remember { mutableStateOf(false) }
        var isFilterShortagesBtnPressed by remember { mutableStateOf(false) }
        var isDeleteMarkerBtnPressed by remember { mutableStateOf(false) }
        var isShortagesBtnPressed by remember { mutableStateOf(false) }
        var coordinates by remember { mutableStateOf<LatLng?>(null) }
        var filter by remember { mutableStateOf<Set<BloodType>>(setOf()) }

        val mapActivityState: MapActivityState? by mapViewModel.uiState.observeAsState()
        val state = mapActivityState?.state
        val markers = mapActivityState?.markers.orEmpty()
        val sheetState = rememberModalBottomSheetState(confirmValueChange = { sheetValue ->
            if(state == ViewState.LOADING && sheetValue == SheetValue.Hidden) false else true
        })
        val isMapLoadable = mapActivityState?.isMapLoadable

        Box(modifier = Modifier.fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxWidth(),
                properties =
                    if(isLocationPermissionGranted.value) MapProperties(isMyLocationEnabled = true)
                    else DefaultMapProperties,
                cameraPositionState = cameraPosition,
                onMapLongClick = { point ->
                    if (account?.role == Role.ADMIN) {
                        isCreateMarkerBtnPressed = true
                        coordinates = point
                    }
                }
            ) {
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
            }

            if(account?.role == Role.ADMIN) {
                CreateMarkerBtn(
                    enabled = isMapLoadable == true,
                    modifier = Modifier.align(Alignment.BottomStart)
                ) { isCreateMarkerBtnPressed = true }
            } else if(account?.role == Role.USER) {
                FilterShortagesBtn(
                    enabled = isMapLoadable == true,
                    modifier = Modifier.align(Alignment.BottomStart)
                ) { isFilterShortagesBtnPressed = true }
            }
        }

        if(isFilterShortagesBtnPressed) {

            FilterShortagesDialog(
                state = state,
                filter = filter,
                onDismissRequest = {
                    if(state != ViewState.LOADING) { isFilterShortagesBtnPressed = false }
                },
                onFilterChange = { updatedShorts ->
                    filter = updatedShorts
                    mapViewModel.getAllMarkers(filter)
                    isFilterShortagesBtnPressed = false
                }
            )
        }

        if(isCreateMarkerBtnPressed) {
            val postMarkerResult = mapActivityState?.postMarkerResult

            LaunchedEffect(postMarkerResult) {
                if(postMarkerResult == true) {
                    isCreateMarkerBtnPressed = false
                    coordinates = null
                    mapViewModel.resetResults()
                }
            }

            CreateMarkerDialog(
                state = state,
                onDismissRequest = {
                    if(state != ViewState.LOADING) {
                        isCreateMarkerBtnPressed = false
                        coordinates = null
                    }

                },
                onCreateSubmit = { name, lat, lng ->
                    val latDouble = lat.toDoubleOrNull()
                    val lngDouble = lng.toDoubleOrNull()
                    mapViewModel.postMarker(name, latDouble, lngDouble)
                },
                location = coordinates
            )
        }

        if(displayMarker != null) {
            MarkerMenu(
                state = state,
                sheetState = sheetState,
                displayMarker = displayMarker,
                account = account,
                onDismissRequest = {
                    selectedMarker = null
                },
                onApplicationBtn = {
                    isDonationApplicationBtnPressed = true
                },
                onAssignBtn = {
                    mapViewModel.assignMarker(displayMarker.id)
                },
                onUnassignBtn = {
                    mapViewModel.unassignMarker()
                },
                onShortagesModificationBtn = {
                    isShortagesBtnPressed = true
                },
                onReservationsBtn = {
                    val intent = Intent(this@MapActivity, ReservationActivity::class.java)
                    intent.putExtra("markerId", displayMarker.id)
                    startActivity(intent)
                },
                onModifyBtn = {
                    isModifyMarkerBtnPressed = true
                },
                onDeleteBtn = {
                    isDeleteMarkerBtnPressed = true
                }
            )

            val assignMarkerResult = mapActivityState?.assignMarkerResult
            LaunchedEffect(assignMarkerResult) {
                if(assignMarkerResult == true) {
                    mapViewModel.resetResults()
                }
            }

            val unassignMarkerResult = mapActivityState?.unassignMarkerResult
            LaunchedEffect(unassignMarkerResult) {
                if(unassignMarkerResult == true) {
                    mapViewModel.resetResults()
                }
            }

            if(isDonationApplicationBtnPressed) {
                val postDonationResult = mapActivityState?.postDonationResult

                LaunchedEffect(postDonationResult) {
                    if(postDonationResult == true) {
                        isDonationApplicationBtnPressed = false
                        selectedMarker = null
                        mapViewModel.resetResults()
                    }
                }

                DateTimeSelectionDialog(
                    state = state,
                    onDismissRequest = { if(state != ViewState.LOADING) isDonationApplicationBtnPressed = false },
                    onSubmit = { date, hour, minute, period ->
                        mapViewModel.applyDonation(displayMarker.id, date, hour, minute, period)
                    }
                )
            }

            if(isModifyMarkerBtnPressed) {
                val updateMarkerResult = mapActivityState?.updateMarkerResult

                LaunchedEffect(updateMarkerResult) {
                    if(updateMarkerResult == true) {
                        isModifyMarkerBtnPressed = false
                        selectedMarker = markers.find { it.id == selectedMarker!!.id }
                        mapViewModel.resetResults()
                    }
                }

                ModifyMarkerDialog(
                    state = state,
                    marker = displayMarker,
                    onDismissRequest = { if(state != ViewState.LOADING) isModifyMarkerBtnPressed = false },
                    onModificationSubmit = { name, lat, lng ->
                        val latDouble = lat.toDoubleOrNull()
                        val lngDouble = lng.toDoubleOrNull()
                        mapViewModel.updateMarker(displayMarker.id, name, latDouble, lngDouble)
                    }
                )
            }

            if(isDeleteMarkerBtnPressed) {
                val deleteMarkerResult = mapActivityState?.deleteMarkerResult

                LaunchedEffect(deleteMarkerResult) {
                    if(deleteMarkerResult == true) {
                        isDeleteMarkerBtnPressed = false
                        selectedMarker = null
                        mapViewModel.resetResults()
                    }
                }

                ConfirmDeleteMarkerDialog(
                    state = state,
                    onDismissRequest = { if(state != ViewState.LOADING) isDeleteMarkerBtnPressed = false },
                    onDeleteConfirmationSubmit = { mapViewModel.deleteMarker(displayMarker.id) }
                )
            }

            if(isShortagesBtnPressed) {
                val modifyShortagesResult = mapActivityState?.modifyShortagesResult

                LaunchedEffect(modifyShortagesResult) {
                    if(modifyShortagesResult == true) {
                        isShortagesBtnPressed = false
                        selectedMarker = markers.find { it.id == selectedMarker!!.id }
                        mapViewModel.resetResults()
                    }
                }

                ShortagesModificationDialog(
                    state = state,
                    shortages = displayMarker.shortages,
                    onDismissRequest = { if(state != ViewState.LOADING) isShortagesBtnPressed = false },
                    onModificationSubmit = { shorts -> mapViewModel.modifyShortages(displayMarker.id, shorts) }
                )
            }
        }
    }

    @Composable
    fun DisplayMarkerDetails(
        name: String,
        shortages: Set<BloodType>
    ) {
        val modifier = Modifier.padding(vertical = 10.dp)
        Column(modifier = Modifier.padding(vertical = 10.dp)) {
            DisplayRows("Marker name", name, modifier)
            HorizontalDivider(modifier = Modifier.padding(horizontal = 5.dp))
            var shorts: String = ""
            if(shortages.count() > 0) {
                shorts = shortages.joinToString { shortage -> shortage.label }
            } else {
                shorts = "No Shortages"
            }
            DisplayRows("Blood Shortages", shorts, modifier)
        }
    }

    @Composable
    fun DisplayMenu(account: AccountModels?, content: @Composable () -> Unit) {
        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        MenuDrawer(
            activity = this@MapActivity::class,
            drawerState = drawerState,
            role = account?.role ?: Role.USER,
            onMyAccountClick = {
                val intent = Intent(this@MapActivity, MyAccountActivity::class.java)
                startActivity(intent)
                finish()
            },
            onHomeClick = {
                val intent = Intent(this@MapActivity, MainActivity::class.java)
                startActivity(intent)
                finish()
            },
            onApplicationsClick = {
                val intent = Intent(this@MapActivity, PendingApplicationsActivity::class.java)
                startActivity(intent)
            },
            onMapClick = {
                scope.launch {
                    drawerState.close()
                }
            },
            onSignOutClick = {
                Firebase.auth.signOut()
                mapViewModel.clearCache()
                val intent = Intent(this@MapActivity, LoginActivity::class.java)
                startActivity(intent)
                finish()
            },
            onMenuBtnClick = {
                scope.launch {
                    drawerState.close()
                }
            },
            onViewMenuBtnClick = {
                scope.launch {
                    drawerState.open()
                }
            },
            content = {
                content()
            })
    }

    @Composable
    fun CreateMarkerBtn(enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
        FilledIconButton(
            onClick = { onClick() },
            enabled = enabled,
            modifier = modifier
                .padding(start = 15.dp, bottom = 30.dp)
                .size(60.dp),
            content = {
                Image(
                    painter = painterResource(R.drawable.marker_create_btn),
                    contentDescription = "Create Marker Button"
                )
            }
        )
    }

    @Composable
    fun FilterShortagesBtn(enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
        FilledIconButton(
            onClick = { onClick() },
            enabled = enabled,
            modifier = modifier
                .padding(start = 15.dp, bottom = 30.dp)
                .size(60.dp),
            content = {
                Image(
                    painter = painterResource(R.drawable.shortage_filter_btn),
                    contentDescription = "Shortage Filter Button"
                )
            }
        )
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun MarkerMenu(
        state: ViewState?,
        sheetState: SheetState,
        displayMarker: Marker,
        account: AccountModels?,
        onDismissRequest: () -> Unit,
        onApplicationBtn: () -> Unit,
        onAssignBtn: () -> Unit,
        onUnassignBtn: () -> Unit,
        onShortagesModificationBtn: () -> Unit,
        onReservationsBtn: () -> Unit,
        onModifyBtn: () -> Unit,
        onDeleteBtn: () -> Unit
    ) {
        ModalBottomSheet(
            onDismissRequest = { if(state != ViewState.LOADING) onDismissRequest() },
            sheetState = sheetState,
            dragHandle = null,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Box() {
                Column(modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 15.dp)) {
                    DisplayMarkerDetails(displayMarker.name, displayMarker.shortages)
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 15.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val modifier = Modifier.weight(1f)
                        if(account != null) {
                            when(account) {
                                is User -> {
                                    LabelledWeightBtn("Apply", modifier) { onApplicationBtn() }
                                }
                                is Staff -> {
                                    if(account.assignedMarkerName == null) {
                                        LabelledWeightBtn("Assign myself", modifier) { onAssignBtn() }
                                    }
                                    else {
                                        if(account.assignedMarkerName == displayMarker.name) {
                                            LabelledWeightBtn("Unassign myself", modifier) { onUnassignBtn() }
                                            LabelledWeightBtn("Modify Shorts", modifier) { onShortagesModificationBtn() }
                                            LabelledWeightBtn("Reservations", modifier) { onReservationsBtn() }
                                        }
                                    }
                                }
                                is Admin -> {
                                    LabelledWeightBtn("Modify", modifier) { onModifyBtn() }
                                    LabelledWeightBtn("Delete", modifier) { onDeleteBtn() }
                                }
                            }
                        }
                    }
                }
                if(state == ViewState.LOADING) DisplayLoading(modifier = Modifier.matchParentSize())
            }

        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun DateTimeSelectionDialog(
        state: ViewState?,
        onDismissRequest: () -> Unit,
        onSubmit: (DatePickerState, String, String, PeriodType) -> Unit,
    ) {
        var phase by remember { mutableStateOf(false) }
        val dateState = rememberDatePickerState()
        val timeState = rememberTimePickerState(initialHour = 9)
        val modifier = Modifier.padding(start = 15.dp, end = 9.dp, bottom = 7.dp)
        if(!phase) {
            DatePickerDialog(
                onDismissRequest = { onDismissRequest() },
                colors = DatePickerDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                tonalElevation = 0.dp,
                confirmButton = {
                    LabelledBtn("Submit", modifier) {
                        if(state == ViewState.IDLE) {
                            if(dateState.selectedDateMillis != null) phase = true
                            else Toast.makeText(this@MapActivity, "Date is not selected", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            ) {
                Box() {
                    DatePicker(
                        state = dateState,
                        colors = DatePickerDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                    )
                    if(state == ViewState.LOADING) DisplayLoading(modifier = Modifier.matchParentSize())
                }

            }
        } else {
            val hourField = rememberTextFieldState("00")
            val minuteField = rememberTextFieldState("00")
            val periodField = rememberTextFieldState(PeriodType.AM.toString())
            var selectedPeriod by remember { mutableStateOf<PeriodType>(PeriodType.AM) }

            Dialog(onDismissRequest = { onDismissRequest() }) {
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Box() {
                        Column(modifier = Modifier.padding(15.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                TextField(
                                    state = hourField,
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = TextFieldDefaults.colors(
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                        focusedContainerColor = MaterialTheme.colorScheme.surface
                                    )
                                )
                                Text(":", fontSize = 16.sp)
                                TextField(
                                    state = minuteField,
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = TextFieldDefaults.colors(
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                        focusedContainerColor = MaterialTheme.colorScheme.surface
                                    )
                                )
                                DialogDropdownMenu(
                                    modifier = Modifier.weight(1f),
                                    textFieldState = periodField
                                ) { onItemSelected ->
                                    DialogDropdownItems<PeriodType>(
                                        selected = selectedPeriod,
                                        textFieldState = periodField,
                                        onItemSelected = { selected ->
                                            selectedPeriod = selected
                                            onItemSelected()
                                        }
                                    )
                                }
                            }
                            LabelledBtn("Submit") { onSubmit(dateState, hourField.text.toString(), minuteField.text.toString(),
                                selectedPeriod) }
                        }
                        if(state == ViewState.LOADING) DisplayLoading(Modifier.matchParentSize())
                    }
                }
            }
        }
    }

    @Composable
    fun CreateMarkerDialog(
        state: ViewState?,
        onDismissRequest: () -> Unit,
        onCreateSubmit: (String, String, String) -> Unit,
        location: LatLng? = null
    ) {
        Dialog(
            onDismissRequest = { onDismissRequest() }
        ) {
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Box() {
                    Column(modifier = Modifier.padding(15.dp)) {
                        val nameField = rememberTextFieldState("")
                        val latField = rememberTextFieldState(location?.latitude?.toString() ?: "")
                        val lngField = rememberTextFieldState(location?.longitude?.toString() ?: "")

                        val modifier = Modifier.fillMaxWidth()
                        Text("Click map for one second to create marker with its latitude and longitude")
                        TextField(
                            state = nameField,
                            placeholder = { Text("Marker name") },
                            modifier = modifier,
                            colors = TextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedContainerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                        TextField(
                            state = latField,
                            placeholder = { Text("Latitude") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = modifier,
                            colors = TextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedContainerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                        TextField(
                            state = lngField,
                            placeholder = { Text("Longitude") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = modifier,
                            colors = TextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedContainerColor = MaterialTheme.colorScheme.surface
                            )
                        )

                        LabelledBtn("Submit") {
                            onCreateSubmit(
                                nameField.text.toString(),
                                latField.text.toString(),
                                lngField.text.toString()
                            )
                        }
                    }
                    if(state == ViewState.LOADING) DisplayLoading(modifier = Modifier.matchParentSize())
                }
            }
        }
    }

    @Composable
    fun FilterShortagesDialog(
        state: ViewState?,
        filter: Set<BloodType>,
        onDismissRequest: () -> Unit,
        onFilterChange: (Set<BloodType>) -> Unit,
    ) {
        var shorts by remember { mutableStateOf<Set<BloodType>>(filter) }

        Dialog(onDismissRequest = { onDismissRequest() }) {
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Box() {
                    Column(modifier = Modifier.padding(15.dp)) {
                        Text("Choose shortages to filter the markers by")
                        val typesChunked = BloodType.entries.chunked(4)
                        for(row in typesChunked) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                for(type in row) {
                                    ShortageFilterChip(
                                        modifier = Modifier.weight(1f),
                                        shorts = shorts,
                                        type = type,
                                        onShortagesChange = { changedShorts -> shorts = changedShorts }
                                    )
                                }
                            }
                        }
                        LabelledBtn("Apply") { onFilterChange(shorts) }
                    }
                    if(state == ViewState.LOADING) DisplayLoading(modifier = Modifier.matchParentSize())
                }
            }
        }
    }

    @Composable
    fun ModifyMarkerDialog(
        state: ViewState?,
        marker: Marker,
        onDismissRequest: () -> Unit,
        onModificationSubmit: (String, String, String) -> Unit
    ) {
        Dialog(onDismissRequest = { onDismissRequest() }) {
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Box() {
                    Column(modifier = Modifier.padding(15.dp)) {
                        val nameField = rememberTextFieldState(marker.name)
                        val latField = rememberTextFieldState(marker.lat.toString())
                        val lngField = rememberTextFieldState(marker.lng.toString())

                        val modifier = Modifier.fillMaxWidth()
                        TextField(
                            state = nameField,
                            modifier = modifier,
                            colors = TextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedContainerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                        TextField(
                            state = latField,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = modifier,
                            colors = TextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedContainerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                        TextField(
                            state = lngField,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = modifier,
                            colors = TextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedContainerColor = MaterialTheme.colorScheme.surface
                            )
                        )

                        LabelledBtn("Submit") {
                            onModificationSubmit(
                                nameField.text.toString(),
                                latField.text.toString(),
                                lngField.text.toString()
                            )
                        }
                    }
                    if(state == ViewState.LOADING) DisplayLoading(modifier = Modifier.matchParentSize())
                }
            }
        }
    }

    @Composable
    fun ConfirmDeleteMarkerDialog(
        state: ViewState?,
        onDismissRequest: () -> Unit,
        onDeleteConfirmationSubmit: () -> Unit
    ) {
        Dialog(onDismissRequest = { onDismissRequest() }) {
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Box() {
                    Column(modifier = Modifier.padding(15.dp)) {
                        Text("Deleting marker will rename the marker with suffix \"_deleted\", and will no longer be visible from the query.")
                        Text("Do you confirm to delete the marker?")
                        Row(modifier = Modifier
                            .padding(top = 10.dp)
                            .fillMaxWidth()) {
                            val modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 5.dp)
                            LabelledWeightBtn("Cancel", modifier) { onDismissRequest() }
                            LabelledWeightBtn("Confirm", modifier) { onDeleteConfirmationSubmit() }
                        }
                    }
                    if(state == ViewState.LOADING) DisplayLoading(modifier = Modifier.matchParentSize())
                }
            }
        }
    }

    @Composable
    fun ShortagesModificationDialog(
        state: ViewState?,
        shortages: Set<BloodType>,
        onDismissRequest: () -> Unit,
        onModificationSubmit: (Set<BloodType>) -> Unit
    ) {
        var shorts by remember { mutableStateOf<Set<BloodType>>(shortages) }

        Dialog(
            onDismissRequest = { onDismissRequest() },
        ) {
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Box() {
                    Column(modifier = Modifier.padding(15.dp)) {
                        val typesChunked = BloodType.entries.chunked(4)
                        for(row in typesChunked) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                for(type in row) {
                                    ShortageFilterChip(
                                        modifier = Modifier.weight(1f),
                                        shorts = shorts,
                                        type = type,
                                        onShortagesChange = { changedShorts -> shorts = changedShorts }
                                    )
                                }
                            }
                        }
                        LabelledBtn("Submit") { onModificationSubmit(shorts) }
                    }
                    if(state == ViewState.LOADING) DisplayLoading(modifier = Modifier.matchParentSize())
                }
            }
        }
    }

    @Composable
    fun ShortageFilterChip(
        modifier: Modifier,
        shorts: Set<BloodType>,
        type: BloodType,
        onShortagesChange: (Set<BloodType>) -> Unit,
    ) {
        var shortages = shorts
        fun isShort(bloodType: BloodType) : Boolean {
            return shortages.contains(bloodType)
        }

//        FilterChip(
//            modifier = modifier,
//            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color.LightGray),
//            border = FilterChipDefaults.filterChipBorder(enabled = true, selected = false),
//            selected = isShort(type),
//            onClick = {
//                if(isShort(type)) shortages = shortages.minus(type)
//                else shortages = shortages.plus(type)
//                onShortagesChange(shortages)
//            },
//            label = { Text(text = type.label, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
//        )

        FilterChip(
            modifier = modifier,
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = isShort(type),
                borderColor = MaterialTheme.colorScheme.outlineVariant,
                selectedBorderColor = MaterialTheme.colorScheme.primary,
                selectedBorderWidth = 1.dp,
                borderWidth = 1.dp
            ),
            selected = isShort(type),
            onClick = {
                if(isShort(type)) shortages = shortages.minus(type)
                else shortages = shortages.plus(type)
                onShortagesChange(shortages)
            },
            label = {
                Text(
                    text = type.label,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    color =
                        if(isShort(type)) MaterialTheme.colorScheme.surface
                        else MaterialTheme.colorScheme.onSurface
                )
            }
        )
    }
}