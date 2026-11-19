package io.github.asteriskdevv.bloodmap.activities

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Observer
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.enums.PeriodType
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.stateObjects.ReservationActivityState
import io.github.asteriskdevv.bloodmap.helpers.DisplayRows
import io.github.asteriskdevv.bloodmap.helpers.LabelledBtn
import io.github.asteriskdevv.bloodmap.models.Donation
import io.github.asteriskdevv.bloodmap.viewmodels.ReservationViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.enums.enumEntries

@AndroidEntryPoint
class ReservationActivity : AppCompatActivity() {
    private val reservationViewModel: ReservationViewModel by viewModels()
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault())
    private var markerId: Long = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.statusBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        markerId = intent.getLongExtra("markerId", -1)

        reservationViewModel.getReservations(markerId)

        setContent {
            ReservationView()
        }

        reservationViewModel.uiState.observe(this@ReservationActivity, Observer { reservationActivityState ->
            val getReservationsResult = reservationActivityState?.getReservationsResult
            val getReservationsError = reservationActivityState?.getReservationError ?: "An error occurred acquiring the reservations"
            val modifyReservationResult = reservationActivityState?.modifyReservationResult
            val modifyReservationError = reservationActivityState?.modifyReservationError ?: "An error occurred updating the reservation"

            if(getReservationsResult == false) {
                Toast.makeText(this@ReservationActivity, getReservationsError, Toast.LENGTH_SHORT).show()
                reservationViewModel.resetResults()
            }
            if(modifyReservationResult == false) {
                Toast.makeText(this@ReservationActivity, modifyReservationError, Toast.LENGTH_SHORT).show()
                reservationViewModel.resetResults()
            }
        })
    }

    @Composable
    fun ReservationView() {
        val reservationActivityState: ReservationActivityState? by reservationViewModel.uiState.observeAsState()
        val state = reservationActivityState?.state
        val reservations = reservationActivityState?.reservations
        var selectedReservation by remember { mutableStateOf<Donation?>(null) }
        val currentReservation = selectedReservation
        val modifyReservationResult = reservationActivityState?.modifyReservationResult

        LazyColumn(modifier = Modifier
            .fillMaxWidth()
            .padding(top = 15.dp)) {
            if(!reservations.isNullOrEmpty()) {
                itemsIndexed(
                    items = reservations,
                    key = { index: Int, reservation: Donation -> reservation.id }
                ) { index, reservation ->
                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 15.dp)) {
                        val modifier = Modifier.padding(vertical = 5.dp)
                        if(index != 0) HorizontalDivider(modifier)
                        DisplayRows("Donor name", reservation.donorName, modifier)
                        DisplayRows("Donation status", reservation.donationStatus.toString(), modifier)
                        DisplayRows("Scheduled At", formatter.format(reservation.scheduledAt), modifier)
                        LabelledBtn("Modify") { selectedReservation = reservation }
                    }
                }
            } else {
                item {
                    Text("No reservation was found", modifier = Modifier.padding(15.dp))
                }
            }
        }

        if(currentReservation != null) {
            val modifyReservationResult = reservationActivityState?.modifyReservationResult

            LaunchedEffect(modifyReservationResult) {
                if(modifyReservationResult == true) {
                    selectedReservation = null
                    reservationViewModel.resetResults()
                }
            }

            DonationModificationDialog(
                state = state,
                reservation = currentReservation,
                onDismissRequest = { if(state != ViewState.LOADING) selectedReservation = null },
                onSubmit = { id, status, type, hourField, minuteField, period ->
                    reservationViewModel.modifyReservation(id, status, type, hourField, minuteField, period)
                }
            )
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun DonationModificationDialog(
        state: ViewState?,
        reservation: Donation,
        onDismissRequest: () -> Unit,
        onSubmit: (Long, DonationStatus, BloodType, String, String, PeriodType) -> Unit,
    ) {
        Dialog(
            onDismissRequest = { onDismissRequest() }
        ) {
            Card(
                shape = RoundedCornerShape(5.dp),
                colors = CardDefaults.cardColors()
            ) {
                Box() {
                    val statusField = rememberTextFieldState(reservation.donationStatus.toString())
                    val bloodTypeField = rememberTextFieldState(reservation.donorBloodType?.toString() ?: "A+")
                    var selectedStatus by remember { mutableStateOf<DonationStatus>(reservation.donationStatus) }
                    var selectedType by remember { mutableStateOf<BloodType>(reservation.donorBloodType ?: BloodType.A_POS) }
                    var hour = "00"
                    var minute = "00"
                    var period = PeriodType.AM
                    if(reservation.donatedAt != null) {
                        val hourInt = reservation.donatedAt.atZone(ZoneId.systemDefault()).hour
                        hour = (hourInt % 12).toString()
                        minute = reservation.donatedAt.atZone(ZoneId.systemDefault()).minute.toString()
                        if(hourInt > 11) period = PeriodType.PM
                    }
                    val hourField = rememberTextFieldState(hour)
                    val minuteField = rememberTextFieldState(minute)
                    val periodField = rememberTextFieldState(period.toString())
                    var selectedPeriod by remember { mutableStateOf<PeriodType>(period) }
                    Column(modifier = Modifier.padding(vertical = 15.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val modifier = Modifier.weight(1f)
                            Text(
                                text = "Status",
                                modifier = modifier.padding(start = 15.dp)
                            )
                            ReservationDropdownMenu(
                                modifier = modifier,
                                textFieldState = statusField
                            ) { onItemSelected ->
                                ReservationDropdownItems<DonationStatus>(
                                    selected = selectedStatus,
                                    textFieldState = statusField,
                                    onItemSelected = { selected ->
                                        selectedStatus = selected
                                        onItemSelected()
                                    }
                                )
                            }
                        }
                        if(selectedStatus == DonationStatus.DONE) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val modifier = Modifier.weight(1f)
                                Text(
                                    text = "Blood type",
                                    modifier = modifier.padding(start = 15.dp)
                                )
                                ReservationDropdownMenu(
                                    modifier = modifier,
                                    textFieldState = bloodTypeField
                                ) { onItemSelected ->
                                    ReservationDropdownItems<BloodType>(
                                        selected = selectedType,
                                        textFieldState = bloodTypeField,
                                        onItemSelected = { selected ->
                                            selectedType = selected
                                            onItemSelected()
                                        }
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Donated At",
                                    modifier = Modifier
                                        .padding(start = 15.dp)
                                        .weight(3f)
                                )
                                Row(modifier = Modifier.weight(7f), verticalAlignment = Alignment.CenterVertically) {
                                    TextField(
                                        state = hourField,
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                    )
                                    Text(":", fontSize = 16.sp)
                                    TextField(
                                        state = minuteField,
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                    )
                                    ReservationDropdownMenu(
                                        modifier = Modifier.weight(1f),
                                        textFieldState = periodField
                                    ) { onItemSelected ->
                                        ReservationDropdownItems<PeriodType>(
                                            selected = selectedPeriod,
                                            textFieldState = periodField,
                                            onItemSelected = { selected ->
                                                selectedPeriod = selected
                                                onItemSelected()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        LabelledBtn("Submit", modifier = Modifier.padding(horizontal = 15.dp)) {
                            onSubmit(reservation.id, selectedStatus, selectedType, hourField.text.toString(),
                                minuteField.text.toString(), selectedPeriod)
                        }
                    }
                    if(state == ViewState.LOADING) DisplayLoading(modifier = Modifier.matchParentSize())
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun ReservationDropdownMenu(
        modifier: Modifier,
        textFieldState: TextFieldState,
        content: @Composable (onItemSelected: () -> Unit) -> Unit
    ) {
        var dropdownState by remember { mutableStateOf<Boolean>(false) }

        ExposedDropdownMenuBox(
            modifier = modifier.padding(end = 15.dp),
            expanded = dropdownState,
            onExpandedChange = { isClicked -> dropdownState = isClicked }
        ) {
            TextField(
                state = textFieldState,
                modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                readOnly = true
            )
            ExposedDropdownMenu(
                expanded = dropdownState,
                onDismissRequest = { dropdownState = false }
            ) {
                content { dropdownState = false }
            }
        }
    }

    @Composable
    inline fun <reified T: Enum<T>>ReservationDropdownItems(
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
}