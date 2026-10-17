package io.github.asteriskdevv.bloodmap.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Observer
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.dtos.MapActivityState
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.MenuButton
import io.github.asteriskdevv.bloodmap.helpers.MenuDrawer
import io.github.asteriskdevv.bloodmap.models.AccountModels
import io.github.asteriskdevv.bloodmap.models.Marker
import io.github.asteriskdevv.bloodmap.viewmodels.MapViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MapActivity : AppCompatActivity() {
    private val mapViewModel: MapViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.statusBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        mapViewModel.getMyAccount()
        mapViewModel.getAllMarkers()

        setContent {
            MapView()
        }

        mapViewModel.uiState.observe(this@MapActivity, Observer { mapActivityState ->
            val accountResult = mapActivityState?.getMyAccountResult
            val accountError = mapActivityState?.getMyAccountError ?: "An error occurred fetching account information"
            val markersResult = mapActivityState?.getAllMarkersResult
            val markersError = mapActivityState?.getAllMarkersError ?: "An error occurred fetching markers information"

            if(accountResult == false) {
                Toast.makeText(this@MapActivity, "Failed to retrieve account information", Toast.LENGTH_SHORT).show()
                mapViewModel.resetResults()
            }
            if(markersResult == false) {
                Toast.makeText(this@MapActivity, "Failed to retrieve markers information", Toast.LENGTH_SHORT).show()
                mapViewModel.resetResults()
            }
        })
    }

    @Composable
    fun MapView() {
        val mapActivityState: MapActivityState? by mapViewModel.uiState.observeAsState()
        val state = mapActivityState?.state

        val account = mapActivityState?.signedAccount
        val markers = mapActivityState?.markers

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            DisplayMenu(account = account) {
                when(state) {
                    ViewState.IDLE -> {
                        DisplayMap(markers)
                    }
                    ViewState.LOADING -> DisplayLoading()
                    null -> {}
                }
            }
        }
    }

    @Composable
    fun DisplayMap(markers: List<Marker>?) {

    }

    @Composable
    fun DisplayMenu(account: AccountModels?, content: @Composable () -> Unit) {
        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        MenuDrawer(
            drawerState = drawerState,
            role = account?.role ?: Role.USER,
            onMyAccountClick = {
                val intent = Intent(this@MapActivity, MyAccountActivity::class.java)
                startActivity(intent)
                finish()
            },
            onHomeClick = {
                val intent = Intent(this@MapActivity, MainActivity::class.java)
                startActivity(intent)
                finish()
            },
            onApplicationsClick = {
                val intent = Intent(this@MapActivity, PendingApplicationsActivity::class.java)
                startActivity(intent)
            },
            onMapClick = {
                scope.launch {
                    drawerState.close()
                }
            },
            onSignOutClick = {
                Firebase.auth.signOut()
                mapViewModel.clearCache()
                val intent = Intent(this@MapActivity, LoginActivity::class.java)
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
}