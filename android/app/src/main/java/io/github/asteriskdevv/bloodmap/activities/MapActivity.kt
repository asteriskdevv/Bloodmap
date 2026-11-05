package io.github.asteriskdevv.bloodmap.activities

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TimePicker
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Observer
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.rememberUpdatedMarkerState
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.dtos.MapActivityState
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.DisplayRows
import io.github.asteriskdevv.bloodmap.helpers.MenuDrawer
import io.github.asteriskdevv.bloodmap.helpers.buttonModifiers
import io.github.asteriskdevv.bloodmap.models.AccountModels
import io.github.asteriskdevv.bloodmap.models.Marker
import io.github.asteriskdevv.bloodmap.viewmodels.MapViewModel
import kotlinx.coroutines.launch
import java.time.Instant
import com.google.maps.android.compose.Marker as MapMarker

@AndroidEntryPoint
class MapActivity : AppCompatActivity() {
    private val mapViewModel: MapViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.statusBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        mapViewModel.getMyAccount()
        mapViewModel.getAllMarkers()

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
        })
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
        var isDonationApplicationBtnPressed by remember { mutableStateOf(false) }
        var isModifyMarkerBtnPressed by remember { mutableStateOf(false) }
        val sheetState = rememberModalBottomSheetState()

        val mapActivityState: MapActivityState? by mapViewModel.uiState.observeAsState()
        val state = mapActivityState?.state
        val markers = mapActivityState?.markers

        val displayMarker = selectedMarker
        GoogleMap(
            modifier = Modifier.fillMaxWidth()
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

        if(displayMarker != null) {
            val scope = rememberCoroutineScope()
            MarkerMenu(
                sheetState = sheetState,
                displayMarker = displayMarker,
                account = account,
                onDismissRequest = {
                    selectedMarker = null
                },
                onDialogDismiss = {
                    scope.launch {
                        sheetState.hide()
                        selectedMarker = null
                    }
                },
                onApplicationBtn = {
                    isDonationApplicationBtnPressed = true
                },
                onModifyBtn = {
                    isModifyMarkerBtnPressed = true
                }
            )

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
        }

        if(isDonationApplicationBtnPressed) {
            val postDonationResult = mapActivityState?.postDonationResult

            LaunchedEffect(postDonationResult) {
                if(postDonationResult == true) {
                    isDonationApplicationBtnPressed = false
                    mapViewModel.resetResults()
                }
            }

            DonationApplicationDialog(
                state = state,
                onDismissRequest = {
                    if(state != ViewState.LOADING) isDonationApplicationBtnPressed = false
                },
                onScheduleSubmit = { dateState, timeState ->
                    val scheduledAt = mapViewModel.verifySchedule(dateState, timeState)
                    if(scheduledAt != null && displayMarker != null) {
                        mapViewModel.applyDonation(displayMarker.id, scheduledAt)
                    }
                }
            )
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
                for(shortage in shortages) shorts += shortages.toString()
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
    fun DialogDismissBtn(modifier: Modifier, onClick: () -> Unit) {
        Button(
            onClick = { onClick() },
            modifier = modifier.buttonModifiers()
        ) {
            Text("Close")
        }
    }

    @Composable
    fun ApplyDonationBtn(modifier: Modifier, onClick: () -> Unit) {
        Button(
            onClick = { onClick() },
            modifier = modifier.buttonModifiers()
        ) {
            Text("Apply")
        }
    }

    @Composable
    fun ScheduleSubmitBtn(onClick: () -> Unit) {
        Button(
            onClick = { onClick() },
            modifier = Modifier.buttonModifiers()
        ) {
            Text("Submit")
        }
    }

    @Composable
    fun ModifyMarkerBtn(modifier: Modifier, onClick: () -> Unit) {
        Button(
            onClick = { onClick() },
            modifier = modifier.buttonModifiers()
        ) {
            Text("Modify")
        }
    }

    @Composable
    fun ModificationSubmitBtn(onClick: () -> Unit) {
        Button(
            onClick = { onClick() },
            modifier = Modifier.fillMaxWidth().padding(top = 15.dp)
        ) {
            Text("Submit")
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun MarkerMenu(
        sheetState: SheetState,
        displayMarker: Marker,
        account: AccountModels?,
        onDismissRequest: () -> Unit,
        onDialogDismiss: () -> Unit,
        onApplicationBtn: () -> Unit,
        onModifyBtn: () -> Unit
    ) {
        ModalBottomSheet(
            onDismissRequest = { onDismissRequest() },
            sheetState = sheetState
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                DisplayMarkerDetails(displayMarker.name, displayMarker.shortages)
                Row(modifier = Modifier.padding(horizontal = 15.dp).fillMaxWidth()) {
                    val modifier = Modifier.weight(1f).padding(horizontal = 5.dp)
                    DialogDismissBtn(modifier) { onDialogDismiss() }
                    if(account != null) {
                        when(account.role) {
                            Role.USER -> {
                                ApplyDonationBtn(modifier) { onApplicationBtn() }
                            }
                            Role.STAFF -> {

                            }
                            Role.ADMIN -> {
                                ModifyMarkerBtn(modifier) { onModifyBtn() }
                            }
                        }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun DonationApplicationDialog(
        state: ViewState?,
        onDismissRequest: () -> Unit,
        onScheduleSubmit: (DatePickerState, TimePickerState) -> Unit,
    ) {
        Dialog(
            onDismissRequest = { onDismissRequest() }
        ) {
            Box() {
                val dateState = rememberDatePickerState()
                val timeState = rememberTimePickerState(initialHour = 9)

                Column() {
                    Row() {
                        DatePicker(
                            state = dateState
                        )
                        TimePicker(
                            state = timeState
                        )
                    }

                    ScheduleSubmitBtn { onScheduleSubmit(dateState, timeState) }
                }
                if(state == ViewState.LOADING) DisplayLoading()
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
            onDismissRequest = { onDismissRequest() },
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

                        ModificationSubmitBtn {
                            onModificationSubmit(
                                nameField.text.toString(),
                                latField.text.toString(),
                                lngField.text.toString()
                            )
                        }
                    }
                    if(state == ViewState.LOADING) DisplayLoading()
                }
            }

        }
    }
}