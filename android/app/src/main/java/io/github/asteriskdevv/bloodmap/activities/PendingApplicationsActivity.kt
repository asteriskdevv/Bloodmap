package io.github.asteriskdevv.bloodmap.activities

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Observer
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.stateObjects.MainActivityState
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.models.User
import io.github.asteriskdevv.bloodmap.stateObjects.PendingApplicationsActivityState
import io.github.asteriskdevv.bloodmap.viewmodels.MainViewModel
import io.github.asteriskdevv.bloodmap.viewmodels.PendingApplicationsViewModel
import kotlin.getValue

@AndroidEntryPoint
class PendingApplicationsActivity : AppCompatActivity() {
    private val applicationsViewModel: PendingApplicationsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.statusBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        enableEdgeToEdge()

        applicationsViewModel.getStaffApplications()

        setContent {
            PendingApplicationView()
        }

        applicationsViewModel.uiState.observe(this@PendingApplicationsActivity, Observer { mainActivityState ->
            val getApplicationsResult = mainActivityState?.getApplicationsResult
            val getApplicationsError = mainActivityState?.getApplicationsError ?: "An error occurred getting applications from the server"
            val patchApplicationResult = mainActivityState?.patchApplicationResult
            val patchApplicationError = mainActivityState?.patchApplicationError ?: "An error occurred updating the application"

            if(getApplicationsResult == false) {
                Toast.makeText(this@PendingApplicationsActivity, getApplicationsError, Toast.LENGTH_SHORT).show()
                applicationsViewModel.resetResults()
            }
            if(patchApplicationResult == false) {
                Toast.makeText(this@PendingApplicationsActivity, patchApplicationError, Toast.LENGTH_SHORT).show()
                applicationsViewModel.resetResults()
            }
        })
    }

    @Composable
    fun PendingApplicationView() {
        val applicationsActivityState: PendingApplicationsActivityState? by applicationsViewModel.uiState.observeAsState()
        val state = applicationsActivityState?.state
        val applications = applicationsActivityState?.applications.orEmpty()

        DisplayApplicationList(applications)
        if(state == ViewState.LOADING) DisplayLoading()
    }



    @Composable
    fun DisplayApplicationList(applications: List<User>) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 15.dp)
        ) {
            item {
                Text(
                    text = "Pending applications",
                    modifier = Modifier.padding(top = 15.dp)
                )
            }
            if(applications.isEmpty()) {
                item {
                    Text(
                        text = "No application was found",
                        modifier = Modifier.padding(15.dp),
                        fontSize = 25.sp
                    )
                }
            } else {
                items(
                    items = applications,
                    key = { user -> user.id }
                ) { user ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = user.name,
                            fontSize = 20.sp,
                            textAlign = TextAlign.Start
                        )
                        Row() {
                            if(user.staffApplication == StaffApplication.PENDING) {
                                RejectBtn(Modifier.weight(1f)) {
                                    applicationsViewModel.patchStaffApplication(StaffApplication.REJECTED, user)
                                }
                                ApproveBtn(Modifier.weight(1f)) {
                                    applicationsViewModel.patchStaffApplication(StaffApplication.APPROVED, user)
                                }
                            }
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                }
            }
        }
    }

    @Composable
    fun ApproveBtn(modifier: Modifier,onClick: () -> Unit) {
        Button(
            colors = ButtonColors(
                containerColor = Color(0xFF6FEF5E),
                contentColor = Color.White,
                disabledContainerColor = Color.Gray,
                disabledContentColor = Color.White
            ),
            shape = RoundedCornerShape(5.dp),
            modifier = modifier
                .requiredHeight(35.dp)
                .padding(start = 7.5.dp),
            onClick = { onClick() }
        ) {
            Text(
                text = "Approve",
            )
        }
    }

    @Composable
    fun RejectBtn(modifier: Modifier, onClick: () -> Unit) {
        Button(
            colors = ButtonColors(
                containerColor = Color(0xFFEA5757),
                contentColor = Color.White,
                disabledContainerColor = Color.Gray,
                disabledContentColor = Color.White
            ),
            shape = RoundedCornerShape(5.dp),
            modifier = modifier
                .requiredHeight(35.dp)
                .padding(end = 7.5.dp),
            onClick = { onClick() }
        ) {
            Text(
                text = "Reject",
            )
        }
    }
}