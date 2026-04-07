package com.example.recipefy.ui.recipes

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.bumptech.glide.Glide
import com.example.recipefy.MainActivity
import com.example.recipefy.R
import com.example.recipefy.data.models.Recipe
import com.example.recipefy.databinding.FragmentRecipeDetailBinding
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RecipeDetailFragment : Fragment() {

    private var _binding: FragmentRecipeDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RecipeViewModel by activityViewModels()
    private lateinit var recipe: Recipe

    companion object {
        private const val ARG_RECIPE = "recipe"

        fun newInstance(recipe: Recipe): RecipeDetailFragment {
            val fragment = RecipeDetailFragment()
            val args = Bundle()
            args.putParcelable(ARG_RECIPE, recipe)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        recipe = arguments?.getParcelable(ARG_RECIPE) ?: Recipe()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecipeDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.collapsingToolbar.title = recipe.name
        binding.toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        displayRecipe()
        setupFavoriteButton()
        setupShareButton()
    }

    private fun displayRecipe() {
        // Logic: Hide picture column if AI Generated
        if (recipe.isAIGenerated) {
            binding.appBar.setExpanded(false, false)
            binding.ivRecipeImage.visibility = View.GONE
        } else {
            Glide.with(requireContext())
                .load(recipe.imageUrl.ifEmpty { R.drawable.ic_placeholder })
                .placeholder(R.drawable.ic_placeholder)
                .into(binding.ivRecipeImage)
        }

        binding.tvRecipeName.text = recipe.name
        binding.tvDescription.text = recipe.description
        binding.chipTime.text = "${recipe.totalTime} min"
        binding.chipServings.text = "${recipe.servings} servings"

        if (recipe.isAIGenerated) {
            binding.chipSource.visibility = View.VISIBLE
            binding.chipSource.text = "AI Generated"
        }

        // Menu Extension: Suggested Sides
        if (recipe.suggestedSides.isNotEmpty()) {
            binding.cardSides.visibility = View.VISIBLE
            binding.chipGroupSides.removeAllViews()
            recipe.suggestedSides.forEach { side ->
                val chip = Chip(requireContext()).apply {
                    text = side
                    isClickable = false
                    setChipBackgroundColorResource(R.color.surface_variant)
                }
                binding.chipGroupSides.addView(chip)
            }
        }

        // AI Tips
        if (recipe.aiTips.isNotEmpty()) {
            binding.cardAiTips.visibility = View.VISIBLE
            binding.tvAiTips.text = recipe.aiTips.joinToString("\n") { "• $it" }
        }

        // Clear previous views
        binding.layoutIngredients.removeAllViews()
        binding.layoutInstructions.removeAllViews()

        // Ingredients
        recipe.ingredients.forEach { ingredient ->
            val row = layoutInflater.inflate(R.layout.item_ingredient_row, binding.layoutIngredients, false)
            row.findViewById<TextView>(R.id.tvIngredientName).text = ingredient.name
            row.findViewById<TextView>(R.id.tvIngredientAmount).text = ingredient.amount
            binding.layoutIngredients.addView(row)
        }

        // Instructions
        recipe.instructions.forEachIndexed { index, instruction ->
            val row = layoutInflater.inflate(R.layout.item_instruction_row, binding.layoutInstructions, false)
            row.findViewById<TextView>(R.id.tvStepNumber).text = "${index + 1}."
            row.findViewById<TextView>(R.id.tvInstruction).text = instruction
            binding.layoutInstructions.addView(row)
        }
    }

    private fun setupShareButton() {
        binding.btnShare.setOnClickListener {
            val shareText = buildString {
                append("Check out this recipe for ${recipe.name} on Recipefy!\n\n")
                append("Description: ${recipe.description}\n\n")
                append("Ingredients:\n")
                recipe.ingredients.forEach { append("- ${it.amount} ${it.name}\n") }
                append("\nInstructions:\n")
                recipe.instructions.forEachIndexed { i, step -> append("${i + 1}. $step\n") }
                if (recipe.suggestedSides.isNotEmpty()) {
                    append("\nSuggested Sides: ${recipe.suggestedSides.joinToString(", ")}\n")
                }
                append("\nShared via Recipefy")
            }

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Recipe: ${recipe.name}")
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            startActivity(Intent.createChooser(intent, "Share Recipe via"))
        }
    }

    private fun setupFavoriteButton() {
        // FIXED: Using the 'favorites' property instead of 'getFavorites()'
        viewModel.favorites.observe(viewLifecycleOwner) { favorites ->
            val isFavorite = favorites.any { it.id == recipe.id }
            binding.toolbar.menu.findItem(R.id.action_favorite)?.setIcon(
                if (isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border
            )
        }

        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_favorite -> {
                    viewModel.toggleFavorite(recipe)
                    true
                }
                else -> false
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
