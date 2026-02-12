package com.mysocieties.mysocieties

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.fragmentContainerView) as NavHostFragment
        val navController = navHostFragment.navController

        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNavigationView.setupWithNavController(navController)

        // Clear back stack when switching between bottom nav items
        bottomNavigationView.setOnItemSelectedListener { item ->
            // Pop everything off the back stack
            navController.popBackStack(navController.graph.startDestinationId, false)

            // Navigate to the selected destination
            navController.navigate(item.itemId)
            true
        }
    }
}
