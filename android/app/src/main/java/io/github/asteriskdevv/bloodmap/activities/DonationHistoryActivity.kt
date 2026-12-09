package io.github.asteriskdevv.bloodmap.activities

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Observer
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.DisplayRows
import io.github.asteriskdevv.bloodmap.helpers.GoBackButton
import io.github.asteriskdevv.bloodmap.helpers.Theme
import io.github.asteriskdevv.bloodmap.models.Donation
import io.github.asteriskdevv.bloodmap.stateObjects.DonationHistoryActivityState
import io.github.asteriskdevv.bloodmap.viewmodels.DonationHistoryViewModel
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@AndroidEntryPoint
class DonationHistoryActivity : AppCompatActivity() {
    private val donationViewModel: DonationHistoryViewModel by viewModels()
    private val formatter = DateTimeFormatter.ofPattern("yyyy MMM dd hh:mm a").withZone(ZoneId.systemDefault())
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.statusBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        donationViewModel.getMyDonation()

        setContent {
            Theme.GetTheme {
                DonationHistoryView()
            }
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
        val donations = donationActivityState?.donations.orEmpty()

        Box(
            modifier = Modifier.statusBarsPadding().navigationBarsPadding()
            .background(MaterialTheme.colorScheme.background)
        ) {
            GoBackButton { finish() }
            DisplayDonationHistory(donations)
            if(state == ViewState.LOADING) DisplayLoading()
        }
    }

    @Composable
    fun DisplayDonationHistory(donations: List<Donation>) {
        var selectedStatus by remember { mutableStateOf<DonationStatus>(DonationStatus.PENDING) }
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(top = 40.dp).padding(horizontal = 15.dp)
        ) {
            Column(modifier = Modifier.padding(top = 15.dp)) {
                Text(
                    text = "Previous donations",
                    modifier = Modifier.padding(top = 15.dp),
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.padding(top = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    for(status in DonationStatus.entries) {
                        OrderByFilterChip(
                            modifier = Modifier.weight(1f),
                            currentStatus = selectedStatus,
                            targetStatus = status,
                            onFilterChange = { status -> selectedStatus = status }
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(top = 15.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    if(donations.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Blood donation history is empty",
                                    fontSize = 25.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    } else {
                        val items = donations.filter { it.donationStatus == selectedStatus }
                        items(
                            items= items,
                            key = { donation -> donation.id }
                        ) { donation ->
                            if(donation.donationStatus == selectedStatus) {
                                Card(
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = BorderStroke(1.dp, SolidColor(MaterialTheme.colorScheme.outline))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 5.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        DisplayRows("Donor name", donation.donorName)
                                        DisplayRows("Status", donation.donationStatus.label)
                                        if(donation.donationStatus == DonationStatus.PENDING) {
                                            val formattedScheduledTime = formatter.format(donation.scheduledAt)
                                            DisplayRows("Reserved at", formattedScheduledTime)
                                        } else if(donation.donationStatus == DonationStatus.DONE) {
                                            val formattedDonatedTime = formatter.format(donation.donatedAt)
                                            DisplayRows("Donated at", formattedDonatedTime)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun OrderByFilterChip(
        modifier: Modifier,
        currentStatus: DonationStatus,
        targetStatus: DonationStatus,
        onFilterChange: (DonationStatus) -> Unit
    ) {
        fun statusMatches() : Boolean {
            return currentStatus == targetStatus
        }

        FilterChip(
            modifier = modifier,
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.surface,
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = FilterChipDefaults.filterChipBorder(
                borderColor = MaterialTheme.colorScheme.outline,
                enabled = true,
                selected = false
            ),
            selected = statusMatches(),
            onClick = {
                if(!statusMatches()) { onFilterChange(targetStatus) }
            },
            label = {
                Text(
                    text = targetStatus.label,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    color =
                        if(currentStatus == targetStatus) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp
                )
            }
        )
    }
}