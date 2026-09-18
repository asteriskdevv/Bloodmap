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
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.liveData
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.R
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import io.github.asteriskdevv.bloodmap.helpers.MenuButton
import io.github.asteriskdevv.bloodmap.helpers.MenuDrawer
import io.github.asteriskdevv.bloodmap.models.AccountModels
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

        setContent {
            MyAccountView()

//            val account: AccountModels? by mainViewModel.signedAccount.observeAsState()
//            var name: String?
//            var staffApplication: StaffApplication?
//            var assignedMarker: Long?
//
//            if(account != null) {
//                when(val currentAccount = account) {
//                    is User -> { name = currentAccount.name; staffApplication = currentAccount.staffApplication }
//                    is Staff -> { name = currentAccount.name; assignedMarker = currentAccount.assignedMarker }
//                    is Admin -> name = currentAccount.name
//                }
//            }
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
        val account: AccountModels? by mainViewModel.signedAccount.observeAsState()
        val name: String
        val role: Role
        val staffApplication: StaffApplication?
        val assignedMarker: Long?

        if(account != null) {
            when(val currentAccount = account) {
                is User -> {
                    name = currentAccount.name
                    role = currentAccount.role
                    staffApplication = currentAccount.staffApplication
                    DisplayTextFields(name, role, staffApplication = staffApplication)
                }
                is Staff -> {
                    name = currentAccount.name
                    role = currentAccount.role
                    assignedMarker = currentAccount.assignedMarker
                    DisplayTextFields(name, role, assignedMarker = assignedMarker)
                }
                is Admin -> {
                    name = currentAccount.name
                    role = currentAccount.role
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
        assignedMarker: Long? = null
    ) {
        Row() {
            Column() {
                Text(name)
                Text(role.toString())
                if(staffApplication != null) Text(staffApplication.toString())
                if(assignedMarker != null) Text(assignedMarker.toString())
            }
        }
    }
}