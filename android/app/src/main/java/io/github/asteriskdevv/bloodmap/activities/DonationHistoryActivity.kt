package io.github.asteriskdevv.bloodmap.activities

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.R
import io.github.asteriskdevv.bloodmap.dtos.MainActivityState
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.enums.MainViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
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
    }

    @Composable
    fun DonationHistoryView() {
        val mainActivityState: MainActivityState? by mainViewModel.uiState.observeAsState()
        val state = mainActivityState?.state
        val donationResult = mainActivityState?.getMyDonationResult
        val donationError = mainActivityState?.getMyDonationError ?: "An error occurred during fetching the donation information"
        val donations = mainActivityState?.donations

        when(state) {
            MainViewState.LOADING -> DisplayLoading()
            MainViewState.IDLE -> {
                if(donationResult == true) DisplayDonationHistory(donations)
                else {
                    Text(
                        text = donationError,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 10.dp)
                    )
                }
            }
            null -> {}
        }
    }

    @Composable
    fun DisplayDonationHistory(
        donations: List<Donation>?
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            if(donations != null && donations.isEmpty()) {
                item {
                    Text(
                        text = "No donation history was found",
                        modifier = Modifier.padding(15.dp)
                    )
                }
            } else if(donations != null) {
                items(
                    items = donations,
                    key = { donation -> donation.id }
                ) { donation ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        DisplayRows("Donor name", donation.donorName)
                        DisplayRows("Donation status", donation.donationStatus.toString())
                        if(donation.donatedAt != null && donation.donationStatus == DonationStatus.DONE) {
                            val formattedDonatedAt = formatter.format(donation.scheduledAt)
                            DisplayRows("Donated at", formattedDonatedAt)
                        } else {
                            val formattedSchedule = formatter.format(donation.scheduledAt)
                            DisplayRows("Scheduled at", formattedSchedule)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 5.dp))
                    }
                }
            }
        }
    }

    @Composable
    fun DisplayRows(
        label: String,
        value: String
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = label,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 15.dp),
                textAlign = TextAlign.Start
            )
            Text(
                text = value,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 15.dp),
                textAlign = TextAlign.End
            )
        }
    }
}