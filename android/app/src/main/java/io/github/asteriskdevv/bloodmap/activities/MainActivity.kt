package io.github.asteriskdevv.bloodmap.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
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
import io.github.asteriskdevv.bloodmap.helpers.Theme
import io.github.asteriskdevv.bloodmap.helpers.buttonModifiers
import io.github.asteriskdevv.bloodmap.models.AccountModels
import io.github.asteriskdevv.bloodmap.models.Announcement
import io.github.asteriskdevv.bloodmap.viewmodels.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.core.net.toUri

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()

//        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
//            controller.hide(WindowInsetsCompat.Type.statusBars())
//            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
//        }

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
            Theme.GetTheme {
                MainView()
            }
        }

        mainViewModel.uiState.observe(this@MainActivity, Observer { mainActivityState ->
            val getMyAccountResult = mainActivityState?.getMyAccountResult
            val getMyAccountError = mainActivityState?.getMyAccountError ?: "An error occurred loading the account from the server"
            val getAnnouncementResult = mainActivityState?.getAnnouncementsResult
            val getAnnouncementError = mainActivityState?.getAnnouncementsError ?: "An error occurred loading announcements from the server"
            val createAnnouncementResult = mainActivityState?.createAnnouncementResult
            val createAnnouncementError = mainActivityState?.createAnnouncementError ?: "An error occurred creating an announcement"
            val deleteAnnouncementResult = mainActivityState?.deleteAnnouncementResult
            val deleteAnnouncementError = mainActivityState?.deleteAnnouncementError ?: "An error deleting the announcement from the server"

            if(getMyAccountResult == false) {
                Toast.makeText(this@MainActivity, getMyAccountError, Toast.LENGTH_SHORT).show()
                mainViewModel.resetResults()
            }
            if(getAnnouncementResult == false) {
                Toast.makeText(this@MainActivity, getAnnouncementError, Toast.LENGTH_SHORT).show()
                mainViewModel.resetResults()
            }
            if(createAnnouncementResult == false) {
                Toast.makeText(this@MainActivity, createAnnouncementError, Toast.LENGTH_SHORT).show()
                mainViewModel.resetResults()
            }
            if(deleteAnnouncementResult == false) {
                Toast.makeText(this@MainActivity, deleteAnnouncementError, Toast.LENGTH_SHORT).show()
                mainViewModel.resetResults()
            }
        })
    }

    @Composable
    fun MainView() {
        val mainActivityState: MainActivityState? by mainViewModel.uiState.observeAsState()
        val state = mainActivityState?.state
        val account = mainActivityState?.signedAccount
        val announcements = mainActivityState?.announcements.orEmpty()
        val getAnnouncementResult = mainActivityState?.getAnnouncementsResult
        var isAnnouncementLoaded by remember { mutableStateOf(false) }
        if(getAnnouncementResult != null) isAnnouncementLoaded = true

        var isAnnouncementPressed by remember { mutableStateOf<Boolean>(false) }
        var isCreateAnnouncementBtnPressed by remember { mutableStateOf<Boolean>(false) }
        var currentAnnouncement by remember { mutableStateOf<Announcement?>(null) }
        val displayAnnouncement = currentAnnouncement

        Column(
            modifier = Modifier.fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
        ) {
            DisplayMenu(account = account) {
                Scaffold(
                    bottomBar = {
                        Column(modifier = Modifier.navigationBarsPadding()) {
                            HorizontalDivider(modifier = Modifier.padding(5.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(15.dp, alignment = Alignment.CenterHorizontally),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Made by Minwoo Tak",
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "View on Github",
                                    textDecoration = TextDecoration.Underline,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.clickable(onClick = {
                                        val githubLink = "https://github.com/asteriskdevv/Bloodmap".toUri()
                                        val intent = Intent(Intent.ACTION_VIEW, githubLink)
                                        startActivity(intent)
                                    })
                                )
                            }
                        }

                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val columnModifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 15.dp)
                                .padding(horizontal = 15.dp)

                            Column(modifier = columnModifier) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 40.dp, bottom = 15.dp)
                                ) {
                                    Text(
                                        text = "Announcements",
                                        textAlign = TextAlign.Start,
                                        fontSize = 25.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(7f),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if(account?.role == Role.ADMIN) {
                                        Box(modifier = Modifier.weight(3f), contentAlignment = Alignment.CenterEnd) {
                                            AddAnnouncementBtn() {
                                                isCreateAnnouncementBtnPressed = true
                                            }
                                        }
                                    }
                                }
                                Card(
                                    shape = RoundedCornerShape(8.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 5.dp),
                                    border = BorderStroke(width = 1.dp, brush = SolidColor(MaterialTheme.colorScheme.outline))
                                ) {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp),
                                        contentPadding = PaddingValues(horizontal = 5.dp)
                                    ) {
                                        val modifier = Modifier
                                            .padding(vertical = 2.dp)
                                        if(!isAnnouncementLoaded) {
                                            item { DisplayLoading(modifier = Modifier.fillParentMaxSize()) }
                                        } else {
                                            if (!announcements.isEmpty()) {
                                                itemsIndexed(
                                                    items = announcements,
                                                    key = { index: Int, announcement: Announcement -> announcement.id }
                                                ) { index, announcement ->
                                                    if (index != 0) HorizontalDivider(modifier = Modifier.padding(horizontal = 5.dp), color = MaterialTheme.colorScheme.outline)
                                                    DisplayAnnouncementBriefly(
                                                        announcement = announcement,
                                                        modifier = modifier,
                                                        onClick = {
                                                            isAnnouncementPressed = true
                                                            currentAnnouncement = announcement
                                                        }
                                                    )
                                                }
                                            } else {
                                                item {
                                                    Text(
                                                        text = "No announcements",
                                                        modifier = modifier.fillParentMaxSize(),
                                                        textAlign = TextAlign.Center,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            Column(modifier = columnModifier) {
                                Text(
                                    text = "Shortcuts",
                                    textAlign = TextAlign.Start,
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.fillMaxWidth().padding(top = 15.dp, bottom = 15.dp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if(account?.role == Role.USER) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(15.dp),
                                        modifier = Modifier.height(IntrinsicSize.Min)
                                    ) {
                                        ShortcutCard(
                                            label = "Upcoming Reservation",
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                val intent = Intent(this@MainActivity,MyAccountActivity::class.java)
                                                startActivity(intent)
                                            }
                                        )
                                        ShortcutCard(
                                            label = "Find reserved Blood Bank",
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                val intent = Intent(this@MainActivity, MapActivity::class.java)
                                                intent.putExtra("isRedirected", true)
                                                startActivity(intent)
                                            }
                                        )
                                    }
                                }
                                else if(account?.role == Role.STAFF) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(15.dp),
                                        modifier = Modifier.height(IntrinsicSize.Min)
                                    ) {
                                        ShortcutCard(
                                            label = "Find Assigned Blood Bank",
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                val intent = Intent(this@MainActivity, MapActivity::class.java)
                                                intent.putExtra("isRedirected", true)
                                                startActivity(intent)
                                            }
                                        )
                                    }
                                } else if(account?.role == Role.ADMIN) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(15.dp),
                                        modifier = Modifier.height(IntrinsicSize.Min)
                                    ) {
                                        ShortcutCard(
                                            label = "Review Staff Applications",
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                val intent = Intent(this@MainActivity,
                                                    PendingApplicationsActivity::class.java)
                                                startActivity(intent)
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        if(isAnnouncementPressed && displayAnnouncement != null) {
                            val state = mainActivityState?.state
                            val deleteAnnouncementResult = mainActivityState?.deleteAnnouncementResult

                            LaunchedEffect(deleteAnnouncementResult) {
                                if(deleteAnnouncementResult == true) {
                                    isAnnouncementPressed = false
                                    currentAnnouncement = null
                                    mainViewModel.resetResults()
                                }
                            }

                            DisplayAnnouncementDetail(
                                state = state,
                                role = account?.role,
                                announcement = displayAnnouncement,
                                onDismissRequest = {
                                    isAnnouncementPressed = false
                                    currentAnnouncement = null
                                }
                            )
                        }

                        if(isCreateAnnouncementBtnPressed) {
                            val createAnnouncementResult = mainActivityState?.createAnnouncementResult

                            LaunchedEffect(createAnnouncementResult) {
                                if(createAnnouncementResult == true) {
                                    isCreateAnnouncementBtnPressed = false
                                    mainViewModel.resetResults()
                                }
                            }

                            CreateAnnouncementDialog(
                                state = state,
                                onDismissRequest = { isCreateAnnouncementBtnPressed = false },
                                onSubmit = { title, content ->
                                    mainViewModel.createAnnouncement(title, content)
                                }
                            )
                        }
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
    fun AddAnnouncementBtn(onClick: () -> Unit) {
        IconButton(
            onClick = { onClick() },
            modifier = Modifier.requiredWidth(50.dp),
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
        TextButton(
            onClick = { onClick() },
            modifier = modifier
        ) {
            Text(
                text = announcement.title,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 18.sp
            )
        }
    }

    @Composable
    fun DisplayAnnouncementDetail(
        state: ViewState?,
        role: Role?,
        announcement: Announcement,
        onDismissRequest:() -> Unit
    ) {
        Dialog(onDismissRequest = { if(state != ViewState.LOADING) onDismissRequest() }) {
            Card(
                shape = RoundedCornerShape(5.dp),
                colors = CardDefaults.cardColors()
            ) {
                Box() {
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
                            fontSize = 12.sp,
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
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            if(role == Role.ADMIN) {
                                LabelledBtn("Delete", Modifier.weight(1f)) { mainViewModel.deleteAnnouncement(announcement.id) }
                            }
                            LabelledBtn("Close", Modifier.weight(1f)) { onDismissRequest() }
                        }
                    }
                    if(state == ViewState.LOADING) DisplayLoading(modifier = Modifier.matchParentSize())
                }
            }
        }
    }

    @Composable
    fun CreateAnnouncementDialog(
        state: ViewState?,
        onDismissRequest: () -> Unit,
        onSubmit: (String, String) -> Unit
    ) {
        Dialog(onDismissRequest = { if(state != ViewState.LOADING) onDismissRequest() }) {
            Card(
                shape = RoundedCornerShape(5.dp),
                colors = CardDefaults.cardColors()
            ) {
                Box() {
                    Column(modifier = Modifier.padding(15.dp)) {
                        val titleField = rememberTextFieldState("")
                        val contentField = rememberTextFieldState("")

                        val modifier = Modifier.fillMaxWidth()
                        TextField(state = titleField, placeholder = { Text("Announcement Title", color = Color.Gray) },
                            modifier = modifier)
                        TextField(state = contentField, placeholder = { Text("Announcement Content", color = Color.Gray) },
                            modifier = modifier)

                        LabelledBtn("Submit") {
                            onSubmit(titleField.text.toString(), contentField.text.toString())
                        }
                    }
                    if(state == ViewState.LOADING) DisplayLoading(modifier = Modifier.matchParentSize())
                }
            }
        }
    }

    @Composable
    fun ShortcutCard(
        label: String,
        onClick: () -> Unit,
        modifier: Modifier
    ) {
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface),
            modifier = modifier.fillMaxHeight(),
            border = BorderStroke(width = 1.dp, brush = SolidColor(MaterialTheme.colorScheme.outline)),
            onClick = { onClick() }
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = label,
                    modifier = Modifier.padding(5.dp),
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}