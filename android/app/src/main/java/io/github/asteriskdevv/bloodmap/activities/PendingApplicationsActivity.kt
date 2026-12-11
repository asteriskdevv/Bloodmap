package io.github.asteriskdevv.bloodmap.activities

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.R
import io.github.asteriskdevv.bloodmap.stateObjects.MainActivityState
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.GoBackButton
import io.github.asteriskdevv.bloodmap.helpers.Theme
import io.github.asteriskdevv.bloodmap.helpers.displayError
import io.github.asteriskdevv.bloodmap.models.User
import io.github.asteriskdevv.bloodmap.stateObjects.PendingApplicationsActivityState
import io.github.asteriskdevv.bloodmap.viewmodels.MainViewModel
import io.github.asteriskdevv.bloodmap.viewmodels.PendingApplicationsViewModel
import kotlin.getValue

@AndroidEntryPoint
class PendingApplicationsActivity : AppCompatActivity() {
    private val applicationsViewModel: PendingApplicationsViewModel by viewModels()
    private val snackBarHostState = SnackbarHostState()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()

        applicationsViewModel.getStaffApplications()

        setContent {
            Theme.GetTheme {
                PendingApplicationView()
            }
        }

        applicationsViewModel.uiState.observe(this@PendingApplicationsActivity, Observer { mainActivityState ->
            val getApplicationsResult = mainActivityState?.getApplicationsResult
            val getApplicationsError = mainActivityState?.getApplicationsError ?: "An error occurred getting applications from the server"
            val patchApplicationResult = mainActivityState?.patchApplicationResult
            val patchApplicationError = mainActivityState?.patchApplicationError ?: "An error occurred updating the application"

            if(getApplicationsResult == false) {
                displayError(lifecycleScope, snackBarHostState, getApplicationsError)
                applicationsViewModel.resetResults()
            }
            if(patchApplicationResult == false) {
                displayError(lifecycleScope, snackBarHostState, patchApplicationError)
                applicationsViewModel.resetResults()
            }
        })
    }

    @Composable
    fun PendingApplicationView() {
        val applicationsActivityState: PendingApplicationsActivityState? by applicationsViewModel.uiState.observeAsState()
        val state = applicationsActivityState?.state
        val applications = applicationsActivityState?.applications.orEmpty()

        Scaffold(
            snackbarHost = {
                SnackbarHost(hostState = snackBarHostState)
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier.padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                GoBackButton { finish() }
                DisplayApplicationList(applications)
                if(state == ViewState.LOADING) DisplayLoading()
            }
        }
    }

    @Composable
    fun DisplayApplicationList(applications: List<User>) {
        Column(
            modifier = Modifier.fillMaxSize()
            .padding(top = 40.dp).padding(horizontal = 15.dp)
        ) {
            Text(
                text = "Pending applications",
                modifier = Modifier.padding(top = 15.dp),
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Review staff applications",
                modifier = Modifier.padding(top = 5.dp),
                fontSize = 18.sp,
                color = Color.Gray
            )
            LazyColumn(modifier = Modifier.fillMaxWidth().padding(top = 25.dp)) {
                if(applications.isEmpty()) {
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
                                    text = "No pending applications",
                                    fontSize = 22.sp,
                                    modifier = Modifier.padding(15.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = applications,
                        key = { user -> user.id }
                    ) { user ->
                        DisplayApplicationCard(user)
                    }
                }
            }
        }
    }

    @Composable
    fun ApproveBtn(modifier: Modifier,onClick: () -> Unit) {
        OutlinedButton(
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ),
            border = BorderStroke(1.dp,
                SolidColor(MaterialTheme.colorScheme.primary)),
            shape = RoundedCornerShape(5.dp),
            modifier = modifier
                .requiredHeight(35.dp)
                .padding(start = 7.5.dp),
            onClick = { onClick() }
        ) {
            Text(
                text = "Approve",
                color = MaterialTheme.colorScheme.primary
            )
        }
    }

    @Composable
    fun RejectBtn(modifier: Modifier, onClick: () -> Unit) {
        OutlinedButton(
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.error
            ),
            border = BorderStroke(1.dp,
                SolidColor(MaterialTheme.colorScheme.error)),
            shape = RoundedCornerShape(5.dp),
            modifier = modifier
                .requiredHeight(35.dp)
                .padding(end = 7.5.dp),
            onClick = { onClick() }
        ) {
            Text(
                text = "Reject",
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    @Composable
    fun DisplayApplicationCard(user: User) {
        Card(
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, SolidColor(MaterialTheme.colorScheme.outline)),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier.padding(bottom = 15.dp)
        ) {
            Column(modifier = Modifier.padding(15.dp)) {
                Text(
                    text = user.name,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 15.dp)
                )
                Row() {
                    RejectBtn(Modifier.weight(1f)) {
                        applicationsViewModel.patchStaffApplication(StaffApplication.REJECTED, user)
                    }
                    ApproveBtn(Modifier.weight(1f)) {
                        applicationsViewModel.patchStaffApplication(StaffApplication.APPROVED, user)
                    }
                }
            }
        }
    }
}