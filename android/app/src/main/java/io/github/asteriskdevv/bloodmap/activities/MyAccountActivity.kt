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
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.dtos.ApiRequestState
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import io.github.asteriskdevv.bloodmap.helpers.MenuButton
import io.github.asteriskdevv.bloodmap.helpers.MenuDrawer
import io.github.asteriskdevv.bloodmap.models.Admin
import io.github.asteriskdevv.bloodmap.models.Staff
import io.github.asteriskdevv.bloodmap.models.User
import io.github.asteriskdevv.bloodmap.viewmodels.MainViewModel
import kotlinx.coroutines.launch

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

        setContent {
            MyAccountView()
        }
    }

    @Preview
    @Composable
    fun MyAccountView() {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            DisplayMenu {
                DisplayAccountDetails()
                DisplayDonations()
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
    fun DisplayAccountDetails() {
        val apiRequestState: ApiRequestState? by mainViewModel.apiRequestState.observeAsState()
        val result = apiRequestState?.result
        val account = apiRequestState?.signedAccount
        val error = apiRequestState?.errorMessage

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
                        DisplayTextFields(name, role, staffApplication = staffApplication)
                    }
                    is Staff -> {
                        name = account.name
                        role = account.role
                        assignedMarker = account.assignedMarker
                        DisplayTextFields(name, role, assignedMarker = assignedMarker)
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
        assignedMarker: Long? = null
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Account information")
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Name",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = name,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
            HorizontalDivider(modifier = Modifier.padding(5.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Role",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = role.toString(),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
            HorizontalDivider(modifier = Modifier.padding(5.dp))
            if(role == Role.USER) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Staff Application",
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = staffApplication?.toString() ?: "NOT APPLIED",
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }
            if(role == Role.STAFF) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Assigned Marker",
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = assignedMarker.toString(),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    @Composable
    fun DisplayDonations() {

    }
}