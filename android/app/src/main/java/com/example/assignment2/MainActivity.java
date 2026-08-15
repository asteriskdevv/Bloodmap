package com.example.assignment2;

import android.os.Bundle;

import com.example.assignment2.R;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        Fragment fragment = new MapFragment();
        Bundle bundle = new Bundle();
        bundle.putString("role", getIntent().getStringExtra("role"));
        bundle.putString("id", getIntent().getStringExtra("id"));
        fragment.setArguments(bundle);
        loadFragment(fragment);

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

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.map, fragment);
        fragmentTransaction.commit();
    }
}