package io.github.asteriskdevv.bloodmap.activities

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Observer
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.StateObjects.MainActivityState
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.DisplayRows
import io.github.asteriskdevv.bloodmap.helpers.LabelledBtn
import io.github.asteriskdevv.bloodmap.models.Donation
import io.github.asteriskdevv.bloodmap.viewmodels.MainViewModel
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@AndroidEntryPoint
class DonationHistoryActivity : AppCompatActivity() {
    private val mainViewModel: MainViewModel by viewModels()
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault())
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.statusBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        mainViewModel.getMyDonations()

        setContent {
            DonationHistoryView()
        }

        mainViewModel.uiState.observe(this@DonationHistoryActivity, Observer { mainActivityState ->
            val cancelDonationResult = mainActivityState?.cancelDonationResult
            val cancelDonationError = mainActivityState?.cancelDonationError ?: "An error occurred cancelling the donation"
            val getDonationResult = mainActivityState?.getMyDonationResult
            val getDonationError = mainActivityState?.getMyDonationError ?: "An error occurred during fetching the donation information"

            if(cancelDonationResult == false) {
                Toast.makeText(this@DonationHistoryActivity, cancelDonationError, Toast.LENGTH_SHORT).show()
                mainViewModel.resetResults()
            }
            if(getDonationResult == false) {
                Toast.makeText(this@DonationHistoryActivity, getDonationError, Toast.LENGTH_SHORT).show()
                mainViewModel.resetResults()
            }
        })
    }

    @Composable
    fun DonationHistoryView() {
        val mainActivityState: MainActivityState? by mainViewModel.uiState.observeAsState()
        val state = mainActivityState?.state
        val donations = mainActivityState?.donations

        Box() {
            DisplayDonationHistory(donations)
            if(state == ViewState.LOADING) DisplayLoading()
        }
    }

    @Composable
    fun DisplayDonationHistory(
        donations: List<Donation>?
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            if(donations == null) {
                item {
                    Text(
                        text = "An error occurred acquiring the donations",
                        modifier = Modifier.padding(15.dp)
                    )
                }
            } else {
                if(donations.isEmpty()) {
                    item {
                        Text(
                            text = "No donation was found",
                            modifier = Modifier.padding(15.dp)
                        )
                    }
                }
                itemsIndexed(
                    items = donations,
                    key = { index: Int, donation: Donation -> donation.id }
                ) { index, donation ->
                    Column(modifier = Modifier.fillMaxWidth().padding(15.dp)) {
                        val modifier = Modifier.padding(vertical = 5.dp)
                        if(index != 0) HorizontalDivider(modifier = Modifier.padding(vertical = 5.dp))
                        DisplayRows("Donor name", donation.donorName)
                        DisplayRows("Donation status", donation.donationStatus.toString())
                        if(donation.donatedAt != null && donation.donationStatus == DonationStatus.DONE) {
                            val formattedDonatedAt = formatter.format(donation.donatedAt)
                            DisplayRows("Donated at", formattedDonatedAt)
                        } else {
                            val formattedSchedule = formatter.format(donation.scheduledAt)
                            DisplayRows("Scheduled at", formattedSchedule)
                        }
                        if(donation.donationStatus == DonationStatus.PENDING) {
                            LabelledBtn("Cancel") { mainViewModel.cancelDonation(donation.id) }
                        }
                    }
                }
            }
        }
    }
}