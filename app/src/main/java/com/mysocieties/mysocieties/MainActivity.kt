package com.mysocieties.mysocieties

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        val prefs = getSharedPreferences("app_settings", MODE_PRIVATE)
        val darkMode = prefs.getBoolean("dark_mode", false)
        val fontSize = prefs.getString("font_size", "medium")

        if (darkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        val scale = when (fontSize) {
            "small" -> 0.85f
            "large" -> 1.15f
            else -> 1.0f
        }

        FontUtils.applyFontScale(this, scale)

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
