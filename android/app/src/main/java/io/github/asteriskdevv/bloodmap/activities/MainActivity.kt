package io.github.asteriskdevv.bloodmap.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FilledIconButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Observer
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.R
import io.github.asteriskdevv.bloodmap.stateObjects.MainActivityState
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.DisplayRows
import io.github.asteriskdevv.bloodmap.helpers.LabelledBtn
import io.github.asteriskdevv.bloodmap.helpers.MenuDrawer
import io.github.asteriskdevv.bloodmap.helpers.buttonModifiers
import io.github.asteriskdevv.bloodmap.models.AccountModels
import io.github.asteriskdevv.bloodmap.models.Announcement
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
        mainViewModel.getAnnouncements()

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
        val announcements = mainActivityState?.announcements

        var isAnnouncementPressed by remember { mutableStateOf<Boolean>(false) }
        var currentAnnouncement by remember { mutableStateOf<Announcement?>(null) }
        val displayAnnouncement = currentAnnouncement

        Column(modifier = Modifier.fillMaxSize()) {
            DisplayMenu(account = account) {
                Box() {
                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 15.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Announcements",
                                textAlign = TextAlign.Start,
                                fontSize = 20.sp,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 15.dp)
                            )
                            AddAnnouncementBtn(modifier = Modifier
                                .weight(1f)
                                .padding(end = 15.dp)) {  }
                        }
                        LazyColumn(modifier = Modifier.fillMaxWidth()) {
                            if(!announcements.isNullOrEmpty()) {
                                itemsIndexed(
                                    items = announcements,
                                    key = { index: Int, announcement: Announcement -> announcement.id }
                                ) { index, announcement ->
                                    Column(modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 15.dp)) {
                                        val modifier = Modifier.padding(vertical = 5.dp)
                                        if(index != 0) HorizontalDivider(modifier)
                                        DisplayAnnouncementBriefly(
                                            announcement = announcement,
                                            modifier = modifier,
                                            onClick = {
                                                isAnnouncementPressed = true
                                                currentAnnouncement = announcement
                                            }
                                        )
                                    }
                                }
                            } else {
                                item {
                                    Text("No announcements were found")
                                }
                            }
                        }
                    }

                    if(isAnnouncementPressed && displayAnnouncement != null) {
                        DisplayAnnouncementDetail(
                            announcement = displayAnnouncement,
                            onDismissRequest = {
                                isAnnouncementPressed = false
                                currentAnnouncement = null
                            }
                        )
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

    @Composable
    fun AddAnnouncementBtn(modifier: Modifier, onClick: () -> Unit) {
        FilledIconButton(
            onClick = { onClick() },
            modifier = modifier,
            content = {
                Image(
                    painter = painterResource(R.drawable.announcement_create_btn),
                    contentDescription = "Announcement Create Button"
                )
            }
        )
    }

    @Composable
    fun DisplayAnnouncementBriefly(
        announcement: Announcement,
        modifier: Modifier,
        onClick: () -> Unit
    ) {
        Button(
            onClick = { onClick() },
            modifier = modifier
        ) {
            Text(
                text = announcement.title,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
        }
    }

    @Composable
    fun DisplayAnnouncementDetail(announcement: Announcement, onDismissRequest:() -> Unit) {
        Dialog(onDismissRequest = { onDismissRequest() }) {
            Card(
                shape = RoundedCornerShape(5.dp),
                colors = CardDefaults.cardColors()
            ) {
                Column(modifier = Modifier.padding(15.dp)) {
                    val modifier = Modifier.padding(vertical = 5.dp)
                    Text(
                        text = announcement.title,
                        textAlign = TextAlign.Start,
                        fontSize = 20.sp,
                        modifier = modifier
                    )
                    Text(
                        text = announcement.createdBy,
                        textAlign = TextAlign.Start,
                        fontSize = 14.sp,
                        modifier = modifier
                    )
                    HorizontalDivider(modifier = modifier)
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        item {
                            Text(
                                text = announcement.content,
                                textAlign = TextAlign.Start,
                                fontSize = 16.sp,
                                modifier = modifier
                            )
                        }
                    }
                    Button(
                        onClick = { onDismissRequest() },
                        modifier = Modifier.fillMaxWidth().buttonModifiers()
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}