package io.github.asteriskdevv.bloodmap.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Observer
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.stateObjects.MainActivityState
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.MenuDrawer
import io.github.asteriskdevv.bloodmap.models.AccountModels
import io.github.asteriskdevv.bloodmap.viewmodels.MainViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.statusBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        val user: FirebaseUser? = Firebase.auth.currentUser
        if(user == null) {
            val intent = Intent(this@MainActivity, LoginActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            if(user.displayName == null || user.displayName!!.isEmpty()) {
                val intent = Intent(this@MainActivity, UpdateNameActivity::class.java)
                startActivity(intent)
                finish()
            }
        }
        mainViewModel.getMyAccount()

        setContent {
            MainView()
        }

        mainViewModel.uiState.observe(this@MainActivity, Observer { mainActivityState ->
            val getMyAccountResult = mainActivityState?.getMyAccountResult
            val getMyAccountError = mainActivityState?.getMyAccountError ?: "An error occurred loading the account from the server"

            if(getMyAccountResult == false) {
                Toast.makeText(this@MainActivity, getMyAccountError, Toast.LENGTH_SHORT).show()
                mainViewModel.resetResults()
            }
        })
    }

    @Preview
    @Composable
    fun MainView() {
        val mainActivityState: MainActivityState? by mainViewModel.uiState.observeAsState()
        val state = mainActivityState?.state
        val account = mainActivityState?.signedAccount

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            DisplayMenu(account = account) {
                Box() {
                    Column() {

                        if(state == ViewState.LOADING) DisplayLoading()
                    }
                }
            }
        }
    }

    @Composable
    fun DisplayMenu(account: AccountModels?, content: @Composable () -> Unit) {
        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        MenuDrawer(
            drawerState = drawerState,
            role = account?.role ?: Role.USER,
            onMyAccountClick = {
                val intent = Intent(this@MainActivity, MyAccountActivity::class.java)
                startActivity(intent)
                finish()
            },
            onHomeClick = {
                scope.launch { drawerState.close() }
            },
            onApplicationsClick = {
                val intent = Intent(this@MainActivity, PendingApplicationsActivity::class.java)
                startActivity(intent)
            },
            onMapClick = {
                val intent = Intent(this@MainActivity, MapActivity::class.java)
                startActivity(intent)
            },
            onSignOutClick = {
                Firebase.auth.signOut()
                mainViewModel.clearCache()
                val intent = Intent(this@MainActivity, LoginActivity::class.java)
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
}