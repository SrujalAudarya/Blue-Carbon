// File: com/codehunter/bluecarbon/HomeActivity.java
package com.codehunter.bluecarbon;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        BottomNavigationView navView = findViewById(R.id.bottom_navigation);

        // Get the NavController from the NavHostFragment.
        // This is the most reliable way to get the NavController.
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        NavController navController = navHostFragment.getNavController();

        // Set up the BottomNavigationView with the NavController
        NavigationUI.setupWithNavController(navView, navController);

        // Optional: Handle item reselection if needed
        navView.setOnNavigationItemReselectedListener(item -> {
            // Do nothing to prevent reloading the fragment
        });
    }
}