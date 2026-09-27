package io.github.asteriskdevv.bloodmap.activities

import android.content.Intent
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.dtos.MainActivityState
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.enums.MainViewState
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.MenuButton
import io.github.asteriskdevv.bloodmap.helpers.MenuDrawer
import io.github.asteriskdevv.bloodmap.models.AccountModels
import io.github.asteriskdevv.bloodmap.models.Admin
import io.github.asteriskdevv.bloodmap.models.Donation
import io.github.asteriskdevv.bloodmap.models.Staff
import io.github.asteriskdevv.bloodmap.models.User
import io.github.asteriskdevv.bloodmap.viewmodels.MainViewModel
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@AndroidEntryPoint
class MyAccountActivity : AppCompatActivity() {
    private val mainViewModel: MainViewModel by viewModels()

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

        mainViewModel.getMyAccount()
        mainViewModel.getMyDonations()

        setContent {
            MyAccountView()
        }
    }

    @Preview
    @Composable
    fun MyAccountView() {
        val mainActivityState: MainActivityState? by mainViewModel.uiState.observeAsState()
        val state = mainActivityState?.state
        val accountResult = mainActivityState?.getMyAccountResult
        val donationResult = mainActivityState?.getMyDonationResult
        val accountError = mainActivityState?.getMyAccountError ?: "An error occurred during fetching account information"
        val donationError = mainActivityState?.getMyDonationError ?: "An error occurred during fetching donation information"
        val account = mainActivityState?.signedAccount
        val donations = mainActivityState?.donations
        val upcomingDonation = donations?.firstOrNull { donation ->
            donation.donationStatus == DonationStatus.PENDING &&
                    donation.scheduledAt > Instant.now()
        }

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            DisplayMenu {
                when(state) {
                    MainViewState.IDLE -> {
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
                            DisplayAccountDetails(accountResult, account, accountError, upcomingDonation)
                        }
                    }
                    MainViewState.LOADING -> DisplayLoading()
                    null -> {}
                }
            }
        }
    }

    @Composable
    fun DisplayMenu(content: @Composable () -> Unit) {
        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        MenuDrawer(drawerState = drawerState,
            onMyAccountClick = {
                scope.launch { drawerState.close() }
            },
            onHomeClick = {
                val intent = Intent(this@MyAccountActivity, MainActivity::class.java)
                startActivity(intent)
                finish()
            },
            onMapClick = {

            },
            onSignOutClick = {
                Firebase.auth.signOut()
                val intent = Intent(this@MyAccountActivity, LoginActivity::class.java)
                startActivity(intent)
                finish()
            },
            content = {
                MenuButton {
                    scope.launch {
                        if(drawerState.currentValue == DrawerValue.Closed) drawerState.open()
                        else drawerState.close()
                    }
                }
                content()
            })
    }

    @Composable
    fun DisplayAccountDetails(
        result: Boolean?,
        account: AccountModels?,
        error: String?,
        upcomingDonation: Donation?
        ) {
        val name: String
        val role: Role
        val staffApplication: StaffApplication?
        val assignedMarker: Long?

        if(result == true) {
            if(account != null) {
                when(account) {
                    is User -> {
                        name = account.name
                        role = account.role
                        staffApplication = account.staffApplication
                        DisplayTextFields(name, role, staffApplication = staffApplication, donation = upcomingDonation)
                    }
                    is Staff -> {
                        name = account.name
                        role = account.role
                        assignedMarker = account.assignedMarker
                        DisplayTextFields(name, role, assignedMarker = assignedMarker, donation = upcomingDonation)
                    }
                    is Admin -> {
                        name = account.name
                        role = account.role
                        DisplayTextFields(name, role)
                    }
                }
            }
        } else {
            if(error != null) Text(text = error)
        }
    }

    @Composable
    fun DisplayTextFields(
        name: String,
        role: Role,
        staffApplication: StaffApplication? = null,
        assignedMarker: Long? = null,
        donation: Donation? = null
    ) {

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Account information",
                modifier = Modifier.padding(top = 50.dp, start = 15.dp, bottom = 10.dp),
                fontSize = 20.sp
            )
            Row(modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 15.dp)) {
                Text(
                    text = "Name",
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 15.dp),
                    textAlign = TextAlign.Start
                )
                Text(
                    text = name,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 15.dp),
                    textAlign = TextAlign.End
                )
            }
            HorizontalDivider(modifier = Modifier.padding(5.dp))
            Row(modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 15.dp)) {
                Text(
                    text = "Role",
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 15.dp),
                    textAlign = TextAlign.Start
                )
                Text(
                    text = role.toString(),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 15.dp),
                    textAlign = TextAlign.End
                )
            }
            HorizontalDivider(modifier = Modifier.padding(5.dp))
            if(role == Role.USER) {
                Row(modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 15.dp)) {
                    Text(
                        text = "Staff Application",
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 15.dp),
                        textAlign = TextAlign.Start
                    )
                    Text(
                        text = staffApplication?.toString() ?: "NOT APPLIED",
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 15.dp),
                        textAlign = TextAlign.End
                    )
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    ApplicationBtn {
                        mainViewModel.applyStaff()
                    }
                }
            }
            if(role == Role.STAFF) {
                Row(modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 15.dp)) {
                    Text(
                        text = "Assigned Marker",
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 15.dp),
                        textAlign = TextAlign.Start
                    )
                    Text(
                        text = assignedMarker.toString(),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 15.dp),
                        textAlign = TextAlign.End
                    )
                }
            }
            if(role != Role.ADMIN) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 15.dp))
                Text(
                    text = "Donations",
                    modifier = Modifier.padding(top = 10.dp, start = 15.dp, bottom = 10.dp),
                    fontSize = 20.sp
                )
                Row(modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 15.dp)) {
                    val formatter = DateTimeFormatter
                        .ofPattern("yyyy-MM-dd HH:mm")
                        .withZone(ZoneId.systemDefault())
                    val upcomingSchedule = donation?.scheduledAt?.let(formatter::format) ?: "None"

                    Text(
                        text = "Upcoming donation",
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 15.dp),
                        textAlign = TextAlign.Start
                    )
                    Text(
                        text = upcomingSchedule,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 15.dp),
                        textAlign = TextAlign.End
                    )
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    DonationsBtn {
                        val intent = Intent(this@MyAccountActivity, DonationHistoryActivity::class.java)
                        startActivity(intent)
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