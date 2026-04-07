package com.example.recipefy.ui.admin

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.recipefy.R
import com.example.recipefy.databinding.ActivityAdminBinding
import com.example.recipefy.ui.auth.AuthViewModel
import com.example.recipefy.ui.auth.LoginActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false) // Use our custom layout centered title
        
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.container, AdminFragment())
                .commit()
        }

        setupObservers()
        setupClickListeners()
    }

    private fun setupObservers() {
        // Observe user profile to ensure they are still an admin and logged in
        authViewModel.userProfile.observe(this) { user ->
            if (user == null || !user.isAdmin) {
                navigateToLogin()
            }
        }

        // Fallback check for login status
        authViewModel.isLoggedIn.observe(this) { loggedIn ->
            if (!loggedIn) {
                navigateToLogin()
            }
        }
    }

    private fun setupClickListeners() {
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_logout -> {
                    authViewModel.logout()
                    true
                }
                else -> false
            }
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.admin_menu, menu)
        return true
    }
}
