package io.github.asteriskdevv.bloodmap.activities

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.dtos.MainActivityState
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.DisplayRows
import io.github.asteriskdevv.bloodmap.models.User
import io.github.asteriskdevv.bloodmap.viewmodels.MainViewModel
import kotlin.getValue

@AndroidEntryPoint
class PendingApplicationsActivity : AppCompatActivity() {
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.statusBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        enableEdgeToEdge()

        mainViewModel.getStaffApplications()

        setContent {
            PendingApplicationView()
        }
    }

    @Composable
    fun PendingApplicationView() {
        val mainActivityState: MainActivityState? by mainViewModel.uiState.observeAsState()
        val state = mainActivityState?.state
        val getApplicationResult = mainActivityState?.getApplicationsResult
        val getApplicationError = mainActivityState?.getApplicationsError ?: "An error occurred during fetching the application list"
        val patchApplicationResult = mainActivityState?.patchApplicationResult
        val patchApplicationError = mainActivityState?.patchApplicationError
        val applications = mainActivityState?.applications

        when(state) {
            ViewState.LOADING -> DisplayLoading()
            ViewState.IDLE -> {
                if(getApplicationResult == true) DisplayApplicationList(applications, patchApplicationResult, patchApplicationError)
                else {
                    Text(
                        text = getApplicationError,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 10.dp)
                    )
                }
            }
            null -> {}
        }
    }

    @Composable
    fun DisplayApplicationList(
        applications: List<User>?,
        patchApplicationResult: Boolean?,
        patchApplicationError: String?) {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            if(applications != null && applications.isEmpty()) {
                item {
                    Text(
                        text = "No application was found",
                        modifier = Modifier.padding(15.dp)
                    )
                }
            } else if(applications != null) {
                items(
                    items = applications,
                    key = { user -> user.id }
                ) { user ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        DisplayRows("User", user.name)
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Box(modifier = Modifier.weight(0.6f)) {
                                if(patchApplicationResult != null) {
                                    Text(
                                        text = if(patchApplicationResult == true) user.staffApplication.toString()
                                        else requireNotNull(patchApplicationError)
                                    )
                                }
                            }
                            if(user.staffApplication == StaffApplication.PENDING) {
                                Box(modifier = Modifier.weight(0.4f)) {
                                    RejectBtn {
                                        mainViewModel.patchStaffApplication(StaffApplication.REJECTED, user)
                                    }
                                    ApproveBtn {
                                        mainViewModel.patchStaffApplication(StaffApplication.APPROVED, user)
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
    fun ApproveBtn(onClick: () -> Unit) {
        Button(
            colors = ButtonColors(
                containerColor = Color(0xFF6FEF5E),
                contentColor = Color.White,
                disabledContainerColor = Color.Gray,
                disabledContentColor = Color.White
            ),
            shape = RoundedCornerShape(5.dp),
            modifier = Modifier
                .requiredHeight(35.dp)
                .padding(end = 15.dp),
            onClick = { onClick() }
        ) {
            Text(
                text = "Approve",
                fontSize = 15.sp
            )
        }
    }

    @Composable
    fun RejectBtn(onClick: () -> Unit) {
        Button(
            colors = ButtonColors(
                containerColor = Color(0xFFEA5757),
                contentColor = Color.White,
                disabledContainerColor = Color.Gray,
                disabledContentColor = Color.White
            ),
            shape = RoundedCornerShape(5.dp),
            modifier = Modifier
                .requiredHeight(35.dp)
                .padding(end = 15.dp),
            onClick = { onClick() }
        ) {
            Text(
                text = "Reject",
                fontSize = 15.sp
            )
        }
    }
}