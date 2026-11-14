package io.github.asteriskdevv.bloodmap.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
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
import com.google.android.gms.location.LocationRequest.PRIORITY_HIGH_ACCURACY
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.maps.android.compose.DefaultMapProperties
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.R
import io.github.asteriskdevv.bloodmap.StateObjects.MapActivityState
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.DisplayRows
import io.github.asteriskdevv.bloodmap.helpers.LabelledBtn
import io.github.asteriskdevv.bloodmap.helpers.LabelledWeightBtn
import io.github.asteriskdevv.bloodmap.helpers.MenuDrawer
import io.github.asteriskdevv.bloodmap.helpers.bottomSheetButtonsModifiers
import io.github.asteriskdevv.bloodmap.helpers.buttonModifiers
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
        isLocationPermissionGranted.value =
            (permissions.get(android.Manifest.permission.ACCESS_FINE_LOCATION) == true &&
                    permissions.get(android.Manifest.permission.ACCESS_COARSE_LOCATION) == true)
        if(isLocationPermissionGranted.value) getCurrentLocation()
    }
    private var currentLocation = mutableStateOf<LatLng?>(null)


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.statusBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        mapViewModel.getMyAccount()
        mapViewModel.getAllMarkers()
        val fineLocation = android.Manifest.permission.ACCESS_FINE_LOCATION
        val coarseLocation = android.Manifest.permission.ACCESS_COARSE_LOCATION
        val checkFineLocation = ContextCompat.checkSelfPermission(this@MapActivity, fineLocation)
        val checkCoarseLocation = ContextCompat.checkSelfPermission(this@MapActivity, coarseLocation)

        if(checkFineLocation != PERMISSION_GRANTED || checkCoarseLocation != PERMISSION_GRANTED) {
            locationPermissions.launch(input = arrayOf(fineLocation, coarseLocation))
        } else {
            isLocationPermissionGranted.value = true
            getCurrentLocation()
        }


        setContent {
            MapView()
        }

        mapViewModel.uiState.observe(this@MapActivity, Observer { mapActivityState ->
            val accountResult = mapActivityState?.getMyAccountResult
            val accountError = mapActivityState?.getMyAccountError ?: "An error occurred fetching account information"
            val markersResult = mapActivityState?.getAllMarkersResult
            val markersError = mapActivityState?.getAllMarkersError ?: "An error occurred fetching markers information"
            val postDonationResult = mapActivityState?.postDonationResult
            val postDonationError = mapActivityState?.postDonationError ?: "An error occurred creating a donation"
            val scheduleVerificationResult = mapActivityState?.scheduleVerificationResult
            val scheduleVerificationError = mapActivityState?.scheduledVerificationError ?: "An error occurred validating the schedule time"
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

            if(accountResult == false) {
                Toast.makeText(this@MapActivity, accountError, Toast.LENGTH_SHORT).show()
                mapViewModel.resetResults()
            }
            if(markersResult == false) {
                Toast.makeText(this@MapActivity, markersError, Toast.LENGTH_SHORT).show()
                mapViewModel.resetResults()
            }
            if(postDonationResult == false) {
                Toast.makeText(this@MapActivity, postDonationError, Toast.LENGTH_SHORT).show()
                mapViewModel.resetResults()
            }
            if(scheduleVerificationResult == false) {
                Toast.makeText(this@MapActivity, scheduleVerificationError, Toast.LENGTH_SHORT).show()
                mapViewModel.resetResults()
            }
            if(updateMarkerResult == false) {
                Toast.makeText(this@MapActivity, updateMarkerError, Toast.LENGTH_SHORT).show()
                mapViewModel.resetResults()
            }
            if(latLngValidationResult == false) {
                Toast.makeText(this@MapActivity, latLngValidationError, Toast.LENGTH_SHORT).show()
                mapViewModel.resetResults()
            }
            if(postMarkerResult == false) {
                Toast.makeText(this@MapActivity, postMarkerError, Toast.LENGTH_SHORT).show()
                mapViewModel.resetResults()
            }
            if(deleteMarkerResult == false) {
                Toast.makeText(this@MapActivity, deleteMarkerError, Toast.LENGTH_SHORT).show()
                mapViewModel.resetResults()
            }
            if(assignMarkerResult == false) {
                Toast.makeText(this@MapActivity, assignMarkerError, Toast.LENGTH_SHORT).show()
                mapViewModel.resetResults()
            }
            if(unassignMarkerResult == false) {
                Toast.makeText(this@MapActivity, unassignMarkerError, Toast.LENGTH_SHORT).show()
                mapViewModel.resetResults()
            }
            if(modifyShortagesResult == false) {
                Toast.makeText(this@MapActivity, modifyShortagesError, Toast.LENGTH_SHORT).show()
                mapViewModel.resetResults()
            }
        })
    }

    fun getCurrentLocation() {
        val permission = android.Manifest.permission.ACCESS_COARSE_LOCATION
        val result = ContextCompat.checkSelfPermission(this@MapActivity, permission)
        if(result != PERMISSION_GRANTED) return

        val cancellationToken = CancellationTokenSource().token
        LocationServices.getFusedLocationProviderClient(this@MapActivity)
            .getCurrentLocation(PRIORITY_HIGH_ACCURACY, cancellationToken).addOnCompleteListener { task ->
                if(task.isSuccessful) {
                    if(task.result != null) {
                        val location = task.result
                        currentLocation.value = LatLng(location.latitude, location.longitude)
                    }
                }
            }
    }

    @Composable
    fun MapView() {
        val mapActivityState: MapActivityState? by mapViewModel.uiState.observeAsState()
        val state = mapActivityState?.state

        val account = mapActivityState?.signedAccount

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            DisplayMenu(account = account) {
                Box() {
                    DisplayMap(account)
                    if(state == ViewState.LOADING) DisplayLoading()
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun DisplayMap(
        account: AccountModels?
    ) {
        var selectedMarker by remember { mutableStateOf<Marker?>(null) }
        val displayMarker = selectedMarker
        var isDonationApplicationBtnPressed by remember { mutableStateOf(false) }
        var isModifyMarkerBtnPressed by remember { mutableStateOf(false) }
        var isCreateMarkerBtnPressed by remember { mutableStateOf(false) }
        var isDeleteMarkerBtnPressed by remember { mutableStateOf(false) }
        var isShortagesBtnPressed by remember { mutableStateOf(false) }
        val sheetState = rememberModalBottomSheetState()
        val location = currentLocation.value
        val cameraPosition = if(isLocationPermissionGranted.value && location != null) {
            rememberCameraPositionState(init = {
                position = CameraPosition.fromLatLngZoom(location, 10f)
            })
        } else {
            rememberCameraPositionState()
        }
        var coordinates by remember { mutableStateOf<LatLng?>(null) }

        val mapActivityState: MapActivityState? by mapViewModel.uiState.observeAsState()
        val state = mapActivityState?.state
        val markers = mapActivityState?.markers


        Box(modifier = Modifier.fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxWidth(),
                properties = if(isLocationPermissionGranted.value) MapProperties(isMyLocationEnabled = true) else DefaultMapProperties,
                cameraPositionState = cameraPosition,
                onMapLongClick = { point ->
                    if(account?.role == Role.ADMIN) {
                        isCreateMarkerBtnPressed = true
                        coordinates = point
                    }
                }
            ) {
                if(markers != null && markers.count() > 0) {
                    for(serverMarker in markers) {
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
                val modifier = Modifier.align(Alignment.BottomStart)
                CreateMarkerBtn(modifier) { isCreateMarkerBtnPressed = true }
            }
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
            val scope = rememberCoroutineScope()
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
                        mapViewModel.resetResults()
                    }
                }

                DateTimeSelectionDialog(
                    state = state,
                    onDismissRequest = { if(state != ViewState.LOADING) isDonationApplicationBtnPressed = false },
                    onSubmit = { date, time ->
                        val scheduledAt = mapViewModel.verifySchedule(date, time)
                        if(scheduledAt != null) mapViewModel.applyDonation(displayMarker.id, scheduledAt)
                    }
                )

//                DonationApplicationDialog(
//                    state = state,
//                    onDismissRequest = {
//                        if(state != ViewState.LOADING) isDonationApplicationBtnPressed = false
//                    },
//                    onScheduleSubmit = { dateState, timeState ->
//                        val scheduledAt = mapViewModel.verifySchedule(dateState, timeState)
//                        if(scheduledAt != null) {
//                            mapViewModel.applyDonation(displayMarker.id, scheduledAt)
//                        }
//                    }
//                )
            }

            if(isModifyMarkerBtnPressed) {
                val updateMarkerResult = mapActivityState?.updateMarkerResult

                LaunchedEffect(updateMarkerResult) {
                    if(updateMarkerResult == true) {
                        isModifyMarkerBtnPressed = false
                        selectedMarker = markers!!.find { it.id == selectedMarker!!.id }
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
                        selectedMarker = markers!!.find { it.id == selectedMarker!!.id }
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
                shorts = shortages.joinToString()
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
    fun CreateMarkerBtn(modifier: Modifier, onClick: () -> Unit) {
        FilledIconButton(
            onClick = { onClick() },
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
            sheetState = sheetState
        ) {
            Box() {
                Column(modifier = Modifier.fillMaxWidth()) {
                    DisplayMarkerDetails(displayMarker.name, displayMarker.shortages)
                    Row(
                        modifier = Modifier
                        .padding(horizontal = 15.dp)
                        .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val modifier = Modifier
                            .weight(1f)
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
        onSubmit: (DatePickerState, TimePickerState) -> Unit,
    ) {
        var phase by remember { mutableStateOf(false) }
        val dateState = rememberDatePickerState()
        val timeState = rememberTimePickerState(initialHour = 9)
        val modifier = Modifier.padding(start = 15.dp, end = 9.dp, bottom = 7.dp)
        if(!phase) {
            DatePickerDialog(
                onDismissRequest = { onDismissRequest() },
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
                    DatePicker(dateState)
                    if(state == ViewState.IDLE) DisplayLoading(modifier = Modifier.matchParentSize())
                }

            }
        } else {
            TimePickerDialog(
                onDismissRequest = { onDismissRequest() },
                confirmButton = {
                    LabelledBtn("Submit", modifier) {
                        if(state == ViewState.LOADING) onSubmit(dateState, timeState)
                    }
                },
                title = { Text("Select a time for schedule") }
            ) {
                Box() {
                    TimePicker(timeState)
                    if(state == ViewState.LOADING) DisplayLoading(modifier = Modifier.matchParentSize())
                }
            }
        }

//        if(!phase) {
//            Dialog(onDismissRequest = { onDismissRequest() }) {
//                Card(
//                    shape = RoundedCornerShape(5.dp),
//                    colors = CardDefaults.cardColors()
//                ) {
//                    Box() {
//                        Column() {
//                            DatePicker(dateState)
//                            LabelledBtn("Next") {
//                                if(dateState.selectedDateMillis != null) phase = true
//                                else Toast.makeText(this@MapActivity, "Date is not selected", Toast.LENGTH_SHORT).show()
//                            }
//                        }
//                    }
//                }
//            }
//        } else {
//            Dialog(onDismissRequest = { onDismissRequest() }) {
//                Card(
//                    shape = RoundedCornerShape(5.dp),
//                    colors = CardDefaults.cardColors()
//                ) {
//                    Box() {
//                        Column() {
//                            TimePicker(timeState)
//                            LabelledBtn("Submit") { onSubmit(dateState, timeState) }
//                        }
//                        if(state == ViewState.LOADING) DisplayLoading(modifier = Modifier.matchParentSize())
//                    }
//                }
//            }
//        }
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
                shape = RoundedCornerShape(5.dp),
                colors = CardDefaults.cardColors()
            ) {
                Box() {
                    Column(modifier = Modifier.padding(15.dp)) {
                        val nameField = rememberTextFieldState("")
                        val latField = rememberTextFieldState(location?.latitude?.toString() ?: "")
                        val lngField = rememberTextFieldState(location?.longitude?.toString() ?: "")

                        val modifier = Modifier.fillMaxWidth()
                        Text("Click map for one second to create marker with its latitude and longitude")
                        TextField(state = nameField, placeholder = { Text("Marker name") }, modifier = modifier)
                        TextField(state = latField, placeholder = { Text("Latitude") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = modifier)
                        TextField(state = lngField, placeholder = { Text("Longitude") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = modifier)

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
    fun ModifyMarkerDialog(
        state: ViewState?,
        marker: Marker,
        onDismissRequest: () -> Unit,
        onModificationSubmit: (String, String, String) -> Unit
    ) {
        Dialog(
            onDismissRequest = { onDismissRequest() }
        ) {
            Card(
                shape = RoundedCornerShape(5.dp),
                colors = CardDefaults.cardColors()
            ) {
                Box() {
                    Column(modifier = Modifier.padding(15.dp)) {
                        val nameField = rememberTextFieldState(marker.name)
                        val latField = rememberTextFieldState(marker.lat.toString())
                        val lngField = rememberTextFieldState(marker.lng.toString())

                        val modifier = Modifier.fillMaxWidth()
                        TextField(state = nameField, modifier = modifier)
                        TextField(state = latField, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = modifier)
                        TextField(state = lngField, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = modifier)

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
        Dialog(
            onDismissRequest = { onDismissRequest() },
        ) {
            Card(
                shape = RoundedCornerShape(5.dp),
                colors = CardDefaults.cardColors()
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

        fun isShort(bloodType: BloodType) : Boolean {
            return shorts.contains(bloodType)
        }

        Dialog(
            onDismissRequest = { onDismissRequest() },
        ) {
            Card(
                shape = RoundedCornerShape(5.dp),
                colors = CardDefaults.cardColors()
            ) {
                Box() {
                    Column(modifier = Modifier.padding(15.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            val modifier = Modifier.weight(1f)
                            FilterChip(
                                modifier = modifier,
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color.LightGray),
                                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = false),
                                selected = isShort(BloodType.A_POS),
                                onClick = {
                                    if(isShort(BloodType.A_POS)) shorts = shorts.minus(BloodType.A_POS)
                                    else shorts = shorts.plus(BloodType.A_POS)
                                },
                                label = { Text("A+", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
                            )
                            FilterChip(
                                modifier = modifier,
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color.LightGray),
                                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = false),
                                selected = isShort(BloodType.B_POS),
                                onClick = {
                                    if(isShort(BloodType.B_POS)) shorts = shorts.minus(BloodType.B_POS)
                                    else shorts = shorts.plus(BloodType.B_POS)
                                },
                                label = { Text("B+", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
                            )
                            FilterChip(
                                modifier = modifier,
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color.LightGray),
                                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = false),
                                selected = isShort(BloodType.AB_POS),
                                onClick = {
                                    if(isShort(BloodType.AB_POS)) shorts = shorts.minus(BloodType.AB_POS)
                                    else shorts = shorts.plus(BloodType.AB_POS)
                                },
                                label = { Text("AB+", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
                            )
                            FilterChip(
                                modifier = modifier,
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color.LightGray),
                                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = false),
                                selected = isShort(BloodType.O_POS),
                                onClick = {
                                    if(isShort(BloodType.O_POS)) shorts = shorts.minus(BloodType.O_POS)
                                    else shorts = shorts.plus(BloodType.O_POS)
                                },
                                label = { Text("O+", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            val modifier = Modifier.weight(1f)
                            FilterChip(
                                modifier = modifier,
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color.LightGray),
                                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = false),
                                selected = isShort(BloodType.A_NEG),
                                onClick = {
                                    if(isShort(BloodType.A_NEG)) shorts = shorts.minus(BloodType.A_NEG)
                                    else shorts = shorts.plus(BloodType.A_NEG)
                                },
                                label = { Text("A-", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
                            )
                            FilterChip(
                                modifier = modifier,
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color.LightGray),
                                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = false),
                                selected = isShort(BloodType.B_NEG),
                                onClick = {
                                    if(isShort(BloodType.B_NEG)) shorts = shorts.minus(BloodType.B_NEG)
                                    else shorts = shorts.plus(BloodType.B_NEG)
                                },
                                label = { Text("B-", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
                            )
                            FilterChip(
                                modifier = modifier,
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color.LightGray),
                                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = false),
                                selected = isShort(BloodType.AB_NEG),
                                onClick = {
                                    if(isShort(BloodType.AB_NEG)) shorts = shorts.minus(BloodType.AB_NEG)
                                    else shorts = shorts.plus(BloodType.AB_NEG)
                                },
                                label = { Text("AB-", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
                            )
                            FilterChip(
                                modifier = modifier,
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color.LightGray),
                                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = false),
                                selected = isShort(BloodType.O_NEG),
                                onClick = {
                                    if(isShort(BloodType.O_NEG)) shorts = shorts.minus(BloodType.O_NEG)
                                    else shorts = shorts.plus(BloodType.O_NEG)
                                },
                                label = { Text("O-", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
                            )
                        }
                        LabelledBtn("Submit") { onModificationSubmit(shorts) }
                    }
                    if(state == ViewState.LOADING) DisplayLoading(modifier = Modifier.matchParentSize())
                }
            }
        }
    }
}