package com.example.recipefy.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.recipefy.MainActivity
import com.example.recipefy.databinding.FragmentAdminBinding
import com.example.recipefy.ui.recipes.RecipeAdapter
import com.example.recipefy.ui.recipes.RecipeDetailFragment
import com.example.recipefy.ui.recipes.RecipeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AdminFragment : Fragment() {

    private var _binding: FragmentAdminBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RecipeViewModel by viewModels()
    private lateinit var recipeAdapter: RecipeAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.setToolbarTitle("Admin Dashboard")

        setupRecyclerView()
        setupClickListeners()
        setupObservers()

        // Load all cached recipes for management
        viewModel.loadAllCachedRecipes()
    }

    private fun setupRecyclerView() {
        recipeAdapter = RecipeAdapter(
            onItemClick = { recipe ->
                val fragment = RecipeDetailFragment.newInstance(recipe)
                (activity as? MainActivity)?.loadFragment(fragment)
            },
            onFavoriteClick = { recipe ->
                // In admin view, maybe toggle favorite or show options
                viewModel.toggleFavorite(recipe)
            }
        )
        binding.rvCachedRecipes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCachedRecipes.adapter = recipeAdapter
    }

    private fun setupClickListeners() {
        binding.btnSetAdmin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            if (email.isNotEmpty()) {
                viewModel.setAdminRole(email)
            } else {
                binding.tilEmail.error = "Email is required"
            }
        }
    }

    private fun setupObservers() {
        viewModel.cachedRecipes.observe(viewLifecycleOwner) { recipes ->
            recipeAdapter.updateList(recipes)
        }

        viewModel.adminActionResult.observe(viewLifecycleOwner) { result ->
            result?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                binding.etEmail.text?.clear()
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}