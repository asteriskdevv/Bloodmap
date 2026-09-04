package io.github.asteriskdevv.bloodmap

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val fragment: Fragment = MapFragment()
        val bundle = Bundle()
        bundle.putString("role", getIntent().getStringExtra("role"))
        bundle.putString("id", getIntent().getStringExtra("id"))
        fragment.setArguments(bundle)
        loadFragment(fragment)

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

    private fun loadFragment(fragment: Fragment) {
        val fragmentManager = getSupportFragmentManager()
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.map, fragment)
        fragmentTransaction.commit()
    }
}