package com.example.recipefy

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.recipefy.databinding.ActivityMainBinding
import com.example.recipefy.ui.admin.AdminFragment
import com.example.recipefy.ui.auth.AuthViewModel
import com.example.recipefy.ui.auth.LoginActivity
import com.example.recipefy.ui.ingredients.IngredientInputFragment
import com.example.recipefy.ui.profile.ProfileFragment
import com.example.recipefy.ui.recipes.FavoritesFragment
import com.example.recipefy.ui.recipes.RecipeDetailFragment
import com.example.recipefy.ui.weekly.WeeklyMealFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity(), FragmentManager.OnBackStackChangedListener {

    private lateinit var binding: ActivityMainBinding
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        if (savedInstanceState == null) {
            loadFragment(IngredientInputFragment(), false)
        }

        setupBottomNavigation()
        setupObservers()
        
        supportFragmentManager.addOnBackStackChangedListener(this)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        
        updateToolbar()
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.nav_home -> IngredientInputFragment()
                R.id.nav_favorites -> FavoritesFragment()
                R.id.nav_weekly -> WeeklyMealFragment()
                R.id.nav_profile -> ProfileFragment()
                else -> null
            }
            fragment?.let { loadFragment(it, false) }
            true
        }
    }

    private fun setupObservers() {
        authViewModel.isLoggedIn.observe(this) { isLoggedIn ->
            if (!isLoggedIn) {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                authViewModel.logout()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onBackStackChanged() {
        updateToolbar()
    }

    private fun updateToolbar() {
        val currentFragment = supportFragmentManager.findFragmentById(R.id.container)
        
        // Fix: Hide MainActivity toolbar when showing recipe details to prevent overlap
        val isDetailView = currentFragment is RecipeDetailFragment
        binding.appBarLayout.visibility = if (isDetailView) View.GONE else View.VISIBLE
        
        if (isDetailView) return

        val title = when (currentFragment) {
            is IngredientInputFragment -> ""
            is FavoritesFragment -> "Favorites"
            is WeeklyMealFragment -> "Meal Plan"
            is AdminFragment -> "Admin Dashboard"
            is ProfileFragment -> "User Profile"
            else -> "Recipefy"
        }
        
        binding.toolbar.title = title
        binding.toolbar.logo = if (title.isEmpty()) getDrawable(R.drawable.logoo) else null

        val showBack = currentFragment !is IngredientInputFragment
        supportActionBar?.setDisplayHomeAsUpEnabled(showBack)
    }

    fun loadFragment(fragment: Fragment, addToBackStack: Boolean = true) {
        val transaction = supportFragmentManager.beginTransaction()
            .replace(R.id.container, fragment)
        
        if (addToBackStack) {
            transaction.addToBackStack(null)
        }
        transaction.commit()
    }

    fun setToolbarTitle(title: String, showBack: Boolean = true) {
        // Now handled by updateToolbar()
    }
}
