package io.github.asteriskdevv.bloodmap.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.DismissibleDrawerSheet
import androidx.compose.material3.DismissibleNavigationDrawer
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.R

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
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

        setContent {
            MainView()
        }
    }

    @Preview
    @Composable
    fun MainView() {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            var drawerValue by remember { mutableStateOf(DrawerValue.Closed) }
            MenuDrawer(drawerValue)
            MenuButton {
                if(drawerValue == DrawerValue.Closed) drawerValue = DrawerValue.Open
                else drawerValue = DrawerValue.Closed
            }
        }
    }

    @Composable
    fun MenuButton(onClick: () -> Unit) {
        IconButton(
            onClick = { onClick() }
        ) {
            Image(
                painter = painterResource(R.drawable.menu_btn),
                contentDescription = "Menu button"
            )
        }
    }

    @Composable
    fun MenuDrawer(drawerValue: DrawerValue) {
        DismissibleNavigationDrawer(
            drawerContent = {
                DismissibleDrawerSheet() {
                    Box(modifier = Modifier.padding(vertical = 25.dp))
                    NavigationDrawerItem(
                        label = { Text("My account") },
                        modifier = Modifier.padding(vertical = 5.dp),
                        selected = false,
                        onClick = {
                            val intent = Intent(this@MainActivity, MyAccountActivity::class.java)
                            startActivity(intent)
                        }
                    )
                    NavigationDrawerItem(
                        label = { Text("Home") },
                        modifier = Modifier.padding(vertical = 5.dp),
                        selected = false,
                        onClick = {}
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 5.dp))
                    NavigationDrawerItem(
                        label = { Text("Map") },
                        modifier = Modifier.padding(vertical = 5.dp),
                        selected = false,
                        onClick = {}
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 5.dp))
                    NavigationDrawerItem(
                        label = { Text("Sign out") },
                        modifier = Modifier.padding(vertical = 5.dp),
                        selected = false,
                        onClick = {
                            Firebase.auth.signOut()
                            val intent = Intent(this@MainActivity, LoginActivity::class.java)
                            startActivity(intent)
                            finish()
                        }
                    )
                }
            },
            drawerState = DrawerState(initialValue = drawerValue)
        ) { }
    }

//    private fun loadFragment(fragment: Fragment) {
//        val fragmentManager = getSupportFragmentManager()
//        val fragmentTransaction = fragmentManager.beginTransaction()
//        fragmentTransaction.replace(R.id.map, fragment)
//        fragmentTransaction.commit()
//    }
}