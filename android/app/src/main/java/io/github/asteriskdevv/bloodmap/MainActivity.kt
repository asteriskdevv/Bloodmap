package io.github.asteriskdevv.bloodmap

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        Firebase.auth.signOut()
        var user: FirebaseUser? = Firebase.auth.currentUser
        if(user == null) {
            val intent = Intent(this@MainActivity, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

//        val fragment: Fragment = MapFragment()
//        val bundle = Bundle()
//        bundle.putString("role", getIntent().getStringExtra("role"))
//        bundle.putString("id", getIntent().getStringExtra("id"))
//        fragment.setArguments(bundle)
//        loadFragment(fragment)

        //        if(role.equals("user")) {
//            fragment = new UserFragment();
//        } else if (role.equals("manager")) {
//            fragment = new ManagerFragment();
//        } else if (role.equals("admin")) {
//            fragment = new AdminFragment();
//        }
//
//        if(fragment != null) {
//            loadFragment(fragment);
//        }
    }

//    private fun loadFragment(fragment: Fragment) {
//        val fragmentManager = getSupportFragmentManager()
//        val fragmentTransaction = fragmentManager.beginTransaction()
//        fragmentTransaction.replace(R.id.map, fragment)
//        fragmentTransaction.commit()
//    }
}