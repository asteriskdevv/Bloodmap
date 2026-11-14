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
import io.github.asteriskdevv.bloodmap.stateObjects.MainActivityState
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.DisplayRows
import io.github.asteriskdevv.bloodmap.helpers.LabelledBtn
import io.github.asteriskdevv.bloodmap.models.Donation
import io.github.asteriskdevv.bloodmap.stateObjects.DonationHistoryActivityState
import io.github.asteriskdevv.bloodmap.viewmodels.DonationHistoryViewModel
import io.github.asteriskdevv.bloodmap.viewmodels.MainViewModel
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@AndroidEntryPoint
class DonationHistoryActivity : AppCompatActivity() {
    private val donationViewModel: DonationHistoryViewModel by viewModels()
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault())
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.statusBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        donationViewModel.getMyDonation()

        setContent {
            DonationHistoryView()
        }

        donationViewModel.uiState.observe(this@DonationHistoryActivity, Observer { donationActivityState ->
            val cancelDonationResult = donationActivityState?.cancelDonationResult
            val cancelDonationError = donationActivityState?.cancelDonationError ?: "An error occurred cancelling the donation"
            val getDonationResult = donationActivityState?.getMyDonationResult
            val getDonationError = donationActivityState?.getMyDonationError ?: "An error occurred during fetching the donation information"

            if(cancelDonationResult == false) {
                Toast.makeText(this@DonationHistoryActivity, cancelDonationError, Toast.LENGTH_SHORT).show()
                donationViewModel.resetResults()
            }
            if(getDonationResult == false) {
                Toast.makeText(this@DonationHistoryActivity, getDonationError, Toast.LENGTH_SHORT).show()
                donationViewModel.resetResults()
            }
        })
    }

    @Composable
    fun DonationHistoryView() {
        val donationActivityState: DonationHistoryActivityState? by donationViewModel.uiState.observeAsState()
        val state = donationActivityState?.state
        val donations = donationActivityState?.donations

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
                        DisplayRows("Donor name", donation.donorName, modifier)
                        DisplayRows("Donation status", donation.donationStatus.toString(), modifier)
                        if(donation.donatedAt != null && donation.donationStatus == DonationStatus.DONE) {
                            val formattedDonatedAt = formatter.format(donation.donatedAt)
                            DisplayRows("Donated at", formattedDonatedAt, modifier)
                        } else {
                            val formattedSchedule = formatter.format(donation.scheduledAt)
                            DisplayRows("Scheduled at", formattedSchedule, modifier)
                        }
                        if(donation.donationStatus == DonationStatus.PENDING) {
                            LabelledBtn("Cancel") { donationViewModel.cancelDonation(donation.id) }
                        }
                    }
                }
            }
        }
    }
}