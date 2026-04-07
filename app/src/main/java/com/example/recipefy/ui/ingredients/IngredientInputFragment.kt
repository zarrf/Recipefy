package com.example.recipefy.ui.ingredients

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.recipefy.MainActivity
import com.example.recipefy.R
import com.example.recipefy.databinding.FragmentIngredientInputBinding
import com.example.recipefy.ui.recipes.RecipeSuggestionsFragment
import com.example.recipefy.ui.recipes.RecipeViewModel
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class IngredientInputFragment : Fragment() {

    private var _binding: FragmentIngredientInputBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RecipeViewModel by activityViewModels()

    private lateinit var popularAdapter: IngredientAdapter
    private lateinit var selectedAdapter: IngredientAdapter

    private val popularIngredients = listOf(
        "Chicken", "Rice", "Tomato", "Onion", "Garlic",
        "Pasta", "Eggs", "Milk", "Butter", "Potato"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIngredientInputBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.setToolbarTitle("Recipefy", false)

        setupRecyclerViews()
        setupCuisineFilter()
        setupObservers()
        setupClickListeners()
    }

    private fun setupRecyclerViews() {
        popularAdapter = IngredientAdapter(
            ingredients = mutableListOf(),
            isRemovable = false,
            onItemClick = { ingredient ->
                viewModel.addIngredient(ingredient)
            }
        )
        binding.rvPopularIngredients.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = popularAdapter
        }

        selectedAdapter = IngredientAdapter(
            ingredients = mutableListOf(),
            isRemovable = true,
            onRemoveClick = { ingredient ->
                viewModel.removeIngredient(ingredient)
            }
        )
        binding.rvSelectedIngredients.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = selectedAdapter
        }
    }

    private fun setupCuisineFilter() {
        binding.cgCuisine.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedChipId = checkedIds.firstOrNull()
            if (checkedChipId != null) {
                val chip = group.findViewById<Chip>(checkedChipId)
                viewModel.setCuisine(chip.text.toString())
            }
        }
    }

    private fun setupObservers() {
        viewModel.selectedIngredients.observe(viewLifecycleOwner) { ingredients ->
            selectedAdapter.updateList(ingredients)

            val isEmpty = ingredients.isEmpty()

            binding.tvSelectedTitle.visibility = if (isEmpty) View.GONE else View.VISIBLE
            binding.rvSelectedIngredients.visibility = if (isEmpty) View.GONE else View.VISIBLE
            binding.btnClearAll.visibility = if (isEmpty) View.GONE else View.VISIBLE

            binding.btnFindRecipes.isEnabled = !isEmpty

            if (isEmpty) {
                popularAdapter.updateList(popularIngredients)
            }
        }
    }

    private fun setupClickListeners() {
        binding.etIngredient.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addIngredientFromInput()
                true
            } else {
                false
            }
        }

        binding.btnClearAll.setOnClickListener {
            viewModel.clearIngredients()
        }

        binding.btnFindRecipes.setOnClickListener {
            viewModel.searchRecipes() 
            (activity as? MainActivity)?.loadFragment(RecipeSuggestionsFragment())
        }
    }

    private fun addIngredientFromInput() {
        val ingredient = binding.etIngredient.text.toString().trim()
        if (ingredient.isNotEmpty()) {
            viewModel.addIngredient(ingredient)
            binding.etIngredient.text?.clear()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
