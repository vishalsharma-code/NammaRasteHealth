package com.nammaraste.health

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.GravityCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.asLiveData
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.bumptech.glide.Glide
import com.google.android.material.navigation.NavigationView
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.nammaraste.health.data.local.db.AppDatabase
import com.nammaraste.health.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private val auth = FirebaseAuth.getInstance()
    private var isDataSaverEnabled = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Adopt "Edge-to-Edge" Design
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize Toolbar
        setSupportActionBar(binding.toolbar)

        // Initialize Navigation Drawer with Toggle
        val toggle = ActionBarDrawerToggle(
            this, binding.drawerLayout, binding.toolbar,
            R.string.navigation_drawer_open, R.string.navigation_drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        binding.navView.setNavigationItemSelectedListener(this)

        // Setup Navigation Component
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController
        
        binding.bottomNav.setupWithNavController(navController)

        // Dynamic Sidebar Header (Name, Email, and Photo)
        observeUserProfile()
    }

    private fun observeUserProfile() {
        val email = auth.currentUser?.email ?: return
        val db = AppDatabase.getInstance(this)
        
        db.userDao().getUserByEmail(email).asLiveData().observe(this) { user ->
            val headerView = binding.navView.getHeaderView(0)
            val tvUserEmail = headerView.findViewById<TextView>(R.id.tvUserEmail)
            val tvAppName = headerView.findViewById<TextView>(R.id.app_name)
            val ivProfile = headerView.findViewById<ImageView>(R.id.profile_image)

            tvUserEmail.text = email
            if (user != null) {
                if (user.firstName.isNotEmpty()) {
                    tvAppName.text = "${user.firstName} ${user.lastName}"
                }
                
                // Update Profile Photo in Sidebar
                if (user.profileImageUri != null) {
                    Glide.with(this)
                        .load(Uri.parse(user.profileImageUri))
                        .placeholder(android.R.drawable.sym_def_app_icon)
                        .circleCrop()
                        .into(ivProfile)
                }
            } else {
                tvAppName.text = "Namma Raste"
            }
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_profile -> {
                navController.navigate(R.id.profileFragment)
            }
            R.id.nav_reports -> {
                navController.navigate(R.id.reportsListFragment)
            }
            R.id.nav_offline_maps -> {
                navController.navigate(R.id.offlineMapsFragment)
            }
            R.id.nav_emergency -> {
                navController.navigate(R.id.emergencyContactsFragment)
            }
            R.id.nav_theme_toggle -> {
                toggleTheme()
            }
            R.id.nav_data_saver -> {
                toggleDataSaver()
            }
            R.id.nav_settings -> {
                navController.navigate(R.id.settingsFragment)
            }
            R.id.nav_help -> {
                navController.navigate(R.id.helpSupportFragment)
            }
            R.id.nav_logout -> {
                performLogout()
            }
        }
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    private fun performLogout() {
        auth.signOut()
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private fun toggleTheme() {
        val currentMode = AppCompatDelegate.getDefaultNightMode()
        if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        }
    }

    private fun toggleDataSaver() {
        isDataSaverEnabled = !isDataSaverEnabled
        val message = if (isDataSaverEnabled) "Data Saver Enabled" else "Data Saver Disabled"
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}
