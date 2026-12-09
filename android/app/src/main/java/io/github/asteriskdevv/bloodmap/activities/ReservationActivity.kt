package io.github.asteriskdevv.bloodmap.activities

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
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
import io.github.asteriskdevv.bloodmap.helpers.DialogDropdownItems
import io.github.asteriskdevv.bloodmap.helpers.DialogDropdownMenu
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.stateObjects.ReservationActivityState
import io.github.asteriskdevv.bloodmap.helpers.DisplayRows
import io.github.asteriskdevv.bloodmap.helpers.GoBackButton
import io.github.asteriskdevv.bloodmap.helpers.LabelledBtn
import io.github.asteriskdevv.bloodmap.helpers.Theme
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
    private val formatter = DateTimeFormatter.ofPattern("yyyy MMM dd hh:mm a").withZone(ZoneId.systemDefault())
    private var markerId: Long = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()

        markerId = intent.getLongExtra("markerId", -1)

        reservationViewModel.getReservations(markerId)

        setContent {
            Theme.GetTheme {
                ReservationView()
            }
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
        val reservations = reservationActivityState?.reservations.orEmpty()

        Box(
            modifier = Modifier.statusBarsPadding().navigationBarsPadding()
                .background(MaterialTheme.colorScheme.background)
        ) {
            GoBackButton { finish() }
            DisplayReservations(reservations)
            if(state == ViewState.LOADING) DisplayLoading()
        }

//        LazyColumn(modifier = Modifier
//            .fillMaxWidth()
//            .padding(top = 15.dp)) {
//            if(!reservations.isEmpty()) {
//                itemsIndexed(
//                    items = reservations,
//                    key = { index: Int, reservation: Donation -> reservation.id }
//                ) { index, reservation ->
//                    Column(modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(horizontal = 15.dp)) {
//                        val modifier = Modifier.padding(vertical = 5.dp)
//                        if(index != 0) HorizontalDivider(modifier)
//                        DisplayRows("Donor name", reservation.donorName, modifier)
//                        DisplayRows("Donation status", reservation.donationStatus.toString(), modifier)
//                        DisplayRows("Scheduled At", formatter.format(reservation.scheduledAt), modifier)
//                        LabelledBtn("Modify") { selectedReservation = reservation }
//                    }
//                }
//            } else {
//                item {
//                    Text("No reservation was found", modifier = Modifier.padding(15.dp))
//                }
//            }
//        }
//
//        if(currentReservation != null) {
//            val modifyReservationResult = reservationActivityState?.modifyReservationResult
//
//            LaunchedEffect(modifyReservationResult) {
//                if(modifyReservationResult == true) {
//                    selectedReservation = null
//                    reservationViewModel.resetResults()
//                }
//            }
//
//            DonationModificationDialog(
//                state = state,
//                reservation = currentReservation,
//                onDismissRequest = { if(state != ViewState.LOADING) selectedReservation = null },
//                onSubmit = { id, status, type, hourField, minuteField, period ->
//                    reservationViewModel.modifyReservation(id, status, type, hourField, minuteField, period)
//                }
//            )
//        }
    }

    @Composable
    fun DisplayReservations(reservations: List<Donation>) {
        val reservationActivityState: ReservationActivityState? by reservationViewModel.uiState.observeAsState()
        val state = reservationActivityState?.state
        var selectedReservation by remember { mutableStateOf<Donation?>(null) }
        val currentReservation = selectedReservation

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

        Column(
            modifier = Modifier.fillMaxSize()
                .padding(top = 40.dp).padding(horizontal = 15.dp)
        ) {
            Text(
                text = "Today's Reservations",
                modifier = Modifier.padding(top = 15.dp),
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Click modify to process reservation",
                modifier = Modifier.padding(top = 5.dp),
                fontSize = 18.sp,
                color = Color.Gray
            )
            LazyColumn(modifier = Modifier.fillMaxWidth().padding(top = 25.dp)) {
                if(reservations.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SolidColor(MaterialTheme.colorScheme.outline)),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.fillMaxWidth().requiredHeight(100.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No reservations",
                                    fontSize = 22.sp,
                                    modifier = Modifier.padding(15.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = reservations,
                        key = { reservation -> reservation.id }
                    ) { reservation ->
                        DisplayReservationCard(reservation) { newReservation ->
                            selectedReservation = newReservation
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun DisplayReservationCard(
        reservation: Donation,
        onModifyPressed: (Donation) -> Unit
    ) {
        Card(
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, SolidColor(MaterialTheme.colorScheme.outline)),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier.padding(bottom = 15.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 15.dp)) {
                DisplayRows("Donor name", reservation.donorName)
                DisplayRows("Status", reservation.donationStatus.label)
                DisplayRows("Reservation time", formatter.format(reservation.scheduledAt))
                LabelledBtn(
                    label = "Modify",
                    modifier = Modifier.padding(horizontal = 15.dp),
                    fontSize = 16.sp,
                    onClick = { onModifyPressed(reservation) }
                )
            }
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
                            DialogDropdownMenu(
                                modifier = modifier,
                                textFieldState = statusField
                            ) { onItemSelected ->
                                DialogDropdownItems<DonationStatus>(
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
                                DialogDropdownMenu(
                                    modifier = modifier,
                                    textFieldState = bloodTypeField
                                ) { onItemSelected ->
                                    DialogDropdownItems<BloodType>(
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
}