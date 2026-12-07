package io.github.asteriskdevv.bloodmap.activities

import android.content.Intent
import android.os.Bundle
import android.view.RoundedCorner
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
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
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.R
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
import java.util.Locale

@AndroidEntryPoint
class MyAccountActivity : AppCompatActivity() {
    private val myAccountViewModel: MyAccountViewModel by viewModels()
    private val onReturn = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { intent ->
        myAccountViewModel.getMyDetails()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()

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

        myAccountViewModel.uiState.observe(this@MyAccountActivity, Observer { myAccountActivityState ->
            val accountResult = myAccountActivityState?.getMyAccountResult
            val donationResult = myAccountActivityState?.getMyDonationResult
            val applicationResult = myAccountActivityState?.postApplicationResult
            val accountError = myAccountActivityState?.getMyAccountError ?: "An error occurred fetching account information"
            val donationError = myAccountActivityState?.getMyDonationError ?: "An error occurred during fetching donation information"
            val applicationError = myAccountActivityState?.postApplicationError ?: "An error occurred during applying for staff"

            if(accountResult == false) {
                Toast.makeText(this@MyAccountActivity, accountError, Toast.LENGTH_SHORT).show()
                myAccountViewModel.resetResults()
            }
            if(donationResult == false) {
                Toast.makeText(this@MyAccountActivity, donationError, Toast.LENGTH_SHORT).show()
                myAccountViewModel.resetResults()
            }
            if(applicationResult == false) {
                Toast.makeText(this@MyAccountActivity, applicationError, Toast.LENGTH_SHORT).show()
                myAccountViewModel.resetResults()
            }
        })
    }

    @Composable
    fun MyAccountView() {
        val myAccountActivityState: MyAccountActivityState? by myAccountViewModel.uiState.observeAsState()
        val state = myAccountActivityState?.state
        val account = myAccountActivityState?.signedAccount
        val upcomingDonation = myAccountActivityState?.upcomingDonation

        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            DisplayMenu(account = account) {
                Box() {
                    Column(modifier = Modifier.padding(horizontal = 15.dp)) {
                        Text(
                            text = "Account information",
                            fontSize = 25.sp,
                            modifier = Modifier.padding(top = 55.dp, bottom = 15.dp),
                            fontWeight = FontWeight.Bold
                        )
                        DisplayAccountDetails(state, account)
                        Text(
                            text = "Donations",
                            fontSize = 25.sp,
                            modifier = Modifier.padding(top = 40.dp, bottom = 15.dp),
                            fontWeight = FontWeight.Bold
                        )
                        DisplayDonations(state, account, upcomingDonation)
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
    fun DisplayDonations(
        state: ViewState?,
        account: AccountModels?,
        donation: Donation?
    ) {
        Card(
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, SolidColor(MaterialTheme.colorScheme.outline)),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            when(account) {
                is User -> {
                    Column(
                        modifier = Modifier.padding(vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                            val dateFormatter = DateTimeFormatter
                                .ofPattern("dd MMM yyyy")
                                .withZone(ZoneId.systemDefault())
                            val timeFormatter = DateTimeFormatter
                                .ofPattern("HH:mm a", Locale.ENGLISH)
                                .withZone(ZoneId.systemDefault())

                            Text(text = "Upcoming reservation")
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.upcoming_reservation_icon),
                                    contentDescription = "Schedule Icon",
                                    modifier = Modifier.size(35.dp)
                                )
                                Column(
                                    modifier = Modifier.padding(start = 15.dp)
                                ) {
                                    val date = donation?.scheduledAt?.let(dateFormatter::format)
                                    val time = donation?.scheduledAt?.let(timeFormatter::format)
                                    Text(
                                        text = date ?: "Not reserved",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if(date != null) {
                                        Text(
                                            text = time ?: "",
                                            fontSize = 18.sp
                                        )
                                    }
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Btn(
                                label = "Previous donations",
                                enabled = state != ViewState.LOADING,
                                onClick = {
                                    val intent = Intent(this@MyAccountActivity, DonationHistoryActivity::class.java)
                                    onReturn.launch(intent)
                                }
                            )
                        }
                    }
                }
                is Staff -> {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Btn(
                            label = "Previous donations",
                            enabled = state != ViewState.LOADING,
                            onClick = {
                                val intent = Intent(this@MyAccountActivity, DonationHistoryActivity::class.java)
                                onReturn.launch(intent)
                            }
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun DisplayAccountDetails(
        state: ViewState?,
        account: AccountModels?
    ) {
        Card(
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, SolidColor(MaterialTheme.colorScheme.outline)),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            when(account) {
                is User -> {
                    DisplayAccountInfo(
                        state = state,
                        name = account.name,
                        role = account.role,
                        staffApplication = account.staffApplication
                    )
                }
                is Staff -> {
                    DisplayAccountInfo(
                        state = state,
                        name = account.name,
                        role = account.role,
                        assignedMarker = account.assignedMarkerName
                    )
                }
                is Admin -> {
                    DisplayAccountInfo(
                        state = state,
                        name = account.name,
                        role = account.role
                    )
                }
            }
        }
    }

    @Composable
    fun DisplayAccountInfo(
        state: ViewState?,
        name: String,
        role: Role,
        staffApplication: StaffApplication? = null,
        assignedMarker: String? = null
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            DisplayRows("Name", name, fontSize = 18.sp)
            DisplayRows("Role", role.toString(), fontSize = 18.sp)
            if(role == Role.USER) {
                DisplayRows("Staff Application", staffApplication?.label ?: "Not applied",
                    fontSize = 20.sp)
                if(staffApplication == null || staffApplication == StaffApplication.REJECTED) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Btn(
                            label = "Apply for staff",
                            enabled = state != ViewState.LOADING,
                            onClick = { myAccountViewModel.applyStaffApplication() }
                        )
                    }
                }
            } else if (role == Role.STAFF) {
                DisplayRows("Assigned Blood Bank", assignedMarker ?: "Not assigned",
                    fontSize = 18.sp)
            }
        }
    }

//    @Composable
//    fun DisplayTextFields(
//        state: ViewState?,
//        name: String,
//        role: Role,
//        staffApplication: StaffApplication? = null,
//        assignedMarker: String? = null,
//        donation: Donation? = null,
//        applicationResult: Boolean? = null,
//        applicationError: String? = null
//    ) {
//
//        Column(modifier = Modifier.fillMaxWidth()) {
//            Text(
//                text = "Account information",
//                modifier = Modifier.padding(top = 50.dp, start = 15.dp, bottom = 10.dp),
//                fontSize = 20.sp
//            )
//            DisplayRows("Name", name, Modifier.padding(vertical = 15.dp))
//            DisplayRows("Role", role.toString(), Modifier.padding(vertical = 15.dp))
//            if(role == Role.USER) {
//                DisplayRows("Staff Application", staffApplication?.toString() ?: "NOT APPLIED",
//                    Modifier.padding(vertical = 15.dp))
//                if(staffApplication == null || staffApplication == StaffApplication.REJECTED) {
//                    Column(
//                        modifier = Modifier.fillMaxWidth(),
//                        horizontalAlignment = Alignment.End
//                    ) {
//                        ApplicationBtn(
//                            enabled = state != ViewState.LOADING,
//                            onClick = { myAccountViewModel.applyStaffApplication() }
//                        )
//                        if(applicationResult != null) {
//                            Text(
//                                text = if(applicationResult) "Application successfully submitted"
//                                else requireNotNull(applicationError)
//                            )
//                        }
//                    }
//                }
//            }
//            if(role == Role.STAFF) {
//                HorizontalDivider(modifier = Modifier.padding(5.dp))
//                DisplayRows("Assigned Marker", assignedMarker ?: "NOT ASSIGNED", Modifier.padding(vertical = 15.dp))
//            }
//            if(role != Role.ADMIN) {
//                HorizontalDivider(modifier = Modifier.padding(vertical = 15.dp))
//                Text(
//                    text = "Donations",
//                    modifier = Modifier.padding(top = 10.dp, start = 15.dp, bottom = 10.dp),
//                    fontSize = 20.sp
//                )
//                val formatter = DateTimeFormatter
//                    .ofPattern("yyyy-MM-dd HH:mm")
//                    .withZone(ZoneId.systemDefault())
//                val upcomingSchedule = donation?.scheduledAt?.let(formatter::format) ?: "None"
//                DisplayRows("Upcoming donation", upcomingSchedule, Modifier.padding(vertical = 15.dp))
//                Column(
//                    modifier = Modifier.fillMaxWidth(),
//                    horizontalAlignment = Alignment.End
//                ) {
//                    DonationsBtn {
//                        val intent = Intent(this@MyAccountActivity, DonationHistoryActivity::class.java)
////                        startActivity(intent)
//                        onReturn.launch(intent)
//                    }
//                }
//            }
//        }
//    }

    @Composable
    fun Btn(
        label: String,
        onClick: () -> Unit,
        enabled: Boolean
    ) {
        Button(
            colors = ButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                disabledContainerColor = MaterialTheme.colorScheme.surface,
                disabledContentColor = Color.Gray
            ),
            enabled = enabled,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(2.dp, SolidColor(MaterialTheme.colorScheme.primary)),
            modifier = Modifier.fillMaxWidth()
                .requiredHeight(40.dp)
                .padding(horizontal = 15.dp),
            onClick = { onClick() }
        ) {
            Text(
                text = label,
                fontSize = 18.sp
            )
        }
    }
}