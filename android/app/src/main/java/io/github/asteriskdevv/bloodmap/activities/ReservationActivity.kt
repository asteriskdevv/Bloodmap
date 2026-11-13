package io.github.asteriskdevv.bloodmap.activities

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Observer
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.R
import io.github.asteriskdevv.bloodmap.StateObjects.ReservationActivityState
import io.github.asteriskdevv.bloodmap.helpers.DisplayRows
import io.github.asteriskdevv.bloodmap.models.Donation
import io.github.asteriskdevv.bloodmap.viewmodels.ReservationViewModel
import java.time.ZoneId
import java.time.format.DateTimeFormatter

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

            if(getReservationsResult == false) {
                Toast.makeText(this@ReservationActivity, getReservationsError, Toast.LENGTH_SHORT).show()
                reservationViewModel.resetResults()
            }
        })
    }

    @Composable
    fun ReservationView() {
        val reservationActivityState: ReservationActivityState? by reservationViewModel.uiState.observeAsState()
        val reservations = reservationActivityState?.reservations
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            if(!reservations.isNullOrEmpty()) {
                itemsIndexed(
                    items = reservations,
                    key = { index: Int, reservation: Donation -> reservation.id }
                ) { index, reservation ->
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp)) {
                        val modifier = Modifier.padding(vertical = 5.dp)
                        if(index != 0) HorizontalDivider(modifier)
                        DisplayRows("Donor name", reservation.donorName, modifier)
                        DisplayRows("Donation status", reservation.donationStatus.toString(), modifier)
                        DisplayRows("Scheduled At", formatter.format(reservation.scheduledAt), modifier)
                    }
                }
            } else {
                item {
                    Text("No reservation was found", modifier = Modifier.padding(15.dp))
                }
            }
        }
    }
}