package io.github.asteriskdevv.bloodmap.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.stateObjects.MainActivityState
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.DisplayRows
import io.github.asteriskdevv.bloodmap.helpers.MenuDrawer
import io.github.asteriskdevv.bloodmap.helpers.Theme
import io.github.asteriskdevv.bloodmap.models.AccountModels
import io.github.asteriskdevv.bloodmap.models.Admin
import io.github.asteriskdevv.bloodmap.models.Donation
import io.github.asteriskdevv.bloodmap.models.Staff
import io.github.asteriskdevv.bloodmap.models.User
import io.github.asteriskdevv.bloodmap.stateObjects.MyAccountActivityState
import io.github.asteriskdevv.bloodmap.viewmodels.MainViewModel
import io.github.asteriskdevv.bloodmap.viewmodels.MyAccountViewModel
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@AndroidEntryPoint
class MyAccountActivity : AppCompatActivity() {
    private val myAccountViewModel: MyAccountViewModel by viewModels()
    private val onReturn = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { intent ->
        myAccountViewModel.getMyDetails()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.statusBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        enableEdgeToEdge()

        val user: FirebaseUser? = Firebase.auth.currentUser
        if(user == null) {
            val intent = Intent(this@MyAccountActivity, LoginActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            if(user.displayName == null || user.displayName!!.isEmpty()) {
                val intent = Intent(this@MyAccountActivity, UpdateNameActivity::class.java)
                startActivity(intent)
                finish()
            }
        }

        myAccountViewModel.getMyDetails()

        setContent {
            Theme.GetTheme {
                MyAccountView()
            }
        }
    }

    @Composable
    fun MyAccountView() {
        val myAccountActivityState: MyAccountActivityState? by myAccountViewModel.uiState.observeAsState()
        val state = myAccountActivityState?.state
        val accountResult = myAccountActivityState?.getMyAccountResult
        val donationResult = myAccountActivityState?.getMyDonationResult
        val applicationResult = myAccountActivityState?.postApplicationResult
        val accountError = myAccountActivityState?.getMyAccountError ?: "An error occurred fetching account information"
        val donationError = myAccountActivityState?.getMyDonationError ?: "An error occurred during fetching donation information"
        val applicationError = myAccountActivityState?.postApplicationError ?: "An error occurred during applying for staff"
        val account = myAccountActivityState?.signedAccount
        val upcomingDonation = myAccountActivityState?.upcomingDonation

        Column(modifier = Modifier.fillMaxSize()) {
            DisplayMenu(account = account) {
                Box() {
                    Column() {
                        if(accountResult == false) {
                            Text(
                                text = accountError,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 10.dp)
                            )
                        }
                        if(donationResult == false) {
                            Text(
                                text = donationError,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 10.dp)
                            )
                        }

                        if(accountResult != false && donationResult != false) {
                            DisplayAccountDetails(account, upcomingDonation, applicationResult, applicationError)
                        }
                    }
                    if(state == ViewState.LOADING) DisplayLoading()
                }
            }
        }
    }

    @Composable
    fun DisplayMenu(account: AccountModels?, content: @Composable () -> Unit) {
        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        MenuDrawer(
            activity = this@MyAccountActivity::class,
            drawerState = drawerState,
            role = account?.role ?: Role.USER,
            onMyAccountClick = {
                scope.launch { drawerState.close() }
            },
            onHomeClick = {
                val intent = Intent(this@MyAccountActivity, MainActivity::class.java)
                startActivity(intent)
                finish()
            },
            onApplicationsClick = {
                val intent = Intent(this@MyAccountActivity, PendingApplicationsActivity::class.java)
                startActivity(intent)
            },
            onMapClick = {
                val intent = Intent(this@MyAccountActivity, MapActivity::class.java)
                startActivity(intent)
            },
            onSignOutClick = {
                Firebase.auth.signOut()
                myAccountViewModel.clearCache()
                val intent = Intent(this@MyAccountActivity, LoginActivity::class.java)
                startActivity(intent)
                finish()
            },
            onMenuBtnClick = {
                scope.launch {
                    drawerState.close()
                }
            },
            onViewMenuBtnClick = {
                scope.launch {
                    drawerState.open()
                }
            },
            content = {
                content()
            })
    }

    @Composable
    fun DisplayAccountDetails(
        account: AccountModels?,
        upcomingDonation: Donation?,
        applicationResult: Boolean?,
        applicationError: String?
        ) {
        val name: String
        val role: Role
        val staffApplication: StaffApplication?
        val assignedMarker: String?

        if(account != null) {
            when(account) {
                is User -> {
                    name = account.name
                    role = account.role
                    staffApplication = account.staffApplication
                    DisplayTextFields(
                        name = name,
                        role = role,
                        staffApplication = staffApplication,
                        donation = upcomingDonation,
                        applicationResult = applicationResult,
                        applicationError = applicationError
                    )
                }
                is Staff -> {
                    name = account.name
                    role = account.role
                    assignedMarker = account.assignedMarkerName
                    DisplayTextFields(name, role, assignedMarker = assignedMarker, donation = upcomingDonation)
                }
                is Admin -> {
                    name = account.name
                    role = account.role
                    DisplayTextFields(name, role)
                }
            }
        }
    }

    @Composable
    fun DisplayTextFields(
        name: String,
        role: Role,
        staffApplication: StaffApplication? = null,
        assignedMarker: String? = null,
        donation: Donation? = null,
        applicationResult: Boolean? = null,
        applicationError: String? = null
    ) {

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Account information",
                modifier = Modifier.padding(top = 50.dp, start = 15.dp, bottom = 10.dp),
                fontSize = 20.sp
            )
            DisplayRows("Name", name, Modifier.padding(vertical = 15.dp))
            DisplayRows("Role", role.toString(), Modifier.padding(vertical = 15.dp))
            if(role == Role.USER) {
                DisplayRows("Staff Application", staffApplication?.toString() ?: "NOT APPLIED",
                    Modifier.padding(vertical = 15.dp))
                if(staffApplication == null || staffApplication == StaffApplication.REJECTED) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.End
                    ) {
                        ApplicationBtn {
                            myAccountViewModel.applyStaffApplication()
                        }
                        if(applicationResult != null) {
                            Text(
                                text = if(applicationResult) "Application successfully submitted"
                                else requireNotNull(applicationError)
                            )
                        }
                    }
                }
            }
            if(role == Role.STAFF) {
                HorizontalDivider(modifier = Modifier.padding(5.dp))
                DisplayRows("Assigned Marker", assignedMarker ?: "NOT ASSIGNED", Modifier.padding(vertical = 15.dp))
            }
            if(role != Role.ADMIN) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 15.dp))
                Text(
                    text = "Donations",
                    modifier = Modifier.padding(top = 10.dp, start = 15.dp, bottom = 10.dp),
                    fontSize = 20.sp
                )
                val formatter = DateTimeFormatter
                    .ofPattern("yyyy-MM-dd HH:mm")
                    .withZone(ZoneId.systemDefault())
                val upcomingSchedule = donation?.scheduledAt?.let(formatter::format) ?: "None"
                DisplayRows("Upcoming donation", upcomingSchedule, Modifier.padding(vertical = 15.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    DonationsBtn {
                        val intent = Intent(this@MyAccountActivity, DonationHistoryActivity::class.java)
//                        startActivity(intent)
                        onReturn.launch(intent)
                    }
                }
            }
        }
    }

    @Composable
    fun DonationsBtn(onClick: () -> Unit) {
        Button(
            colors = ButtonColors(
                containerColor = Color(0xFF3F51B5),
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
                text = "Donation history",
                fontSize = 15.sp
            )
        }
    }

    @Composable
    fun ApplicationBtn(onClick: () -> Unit) {
        Button(
            colors = ButtonColors(
                containerColor = Color(0xFF3F51B5),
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
                text = "Apply",
                fontSize = 15.sp
            )
        }
    }
}