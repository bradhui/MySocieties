package com.mysocieties.mysocieties

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must be first — initialises the Activity lifecycle
        super.onCreate(savedInstanceState)

        // Auth guard: redirect to login if no active Firebase session
        if (FirebaseAuth.getInstance().currentUser == null) {
            val intent = Intent(this, AuthActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }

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

        setContentView(R.layout.activity_main)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.fragmentContainerView) as NavHostFragment
        val navController = navHostFragment.navController

        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNavigationView.setupWithNavController(navController)

        // Clear back stack when switching between bottom nav items
        bottomNavigationView.setOnItemSelectedListener { item ->
            navController.popBackStack(navController.graph.startDestinationId, false)
            navController.navigate(item.itemId)
            true
        }
    }
}
