package com.example.recipefy.ui.weekly

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.recipefy.MainActivity
import com.example.recipefy.R
import com.example.recipefy.data.models.DailyMeals
import com.example.recipefy.data.models.MealSuggestion
import com.example.recipefy.data.models.Recipe
import com.example.recipefy.databinding.FragmentWeeklyMealBinding
import com.example.recipefy.databinding.DialogMealSuggestionsBinding
import com.example.recipefy.ui.recipes.RecipeDetailFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.*

@AndroidEntryPoint
class WeeklyMealFragment : Fragment() {

    private var _binding: FragmentWeeklyMealBinding? = null
    private val binding get() = _binding!!

    private val viewModel: WeeklyMealViewModel by viewModels()

    private val dayViews = mutableListOf<View>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWeeklyMealBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        initializeDayViews()
        setupClickListeners()
        setupObservers()
    }

    private fun setupToolbar() {
        (activity as? MainActivity)?.setToolbarTitle("Meal Plan", true)
    }

    private fun initializeDayViews() {
        dayViews.clear()
        dayViews.addAll(listOf(
            binding.itemMonday.root,
            binding.itemTuesday.root,
            binding.itemWednesday.root,
            binding.itemThursday.root,
            binding.itemFriday.root,
            binding.itemSaturday.root,
            binding.itemSunday.root
        ))

        val dayLetters = listOf("M", "T", "W", "T", "F", "S", "S")
        dayViews.forEachIndexed { index, view ->
            view.findViewById<TextView>(R.id.tvDayLetter).text = dayLetters[index]
        }
    }

    private fun setupClickListeners() {
        binding.btnPrevWeek.setOnClickListener { viewModel.previousWeek() }
        binding.btnNextWeek.setOnClickListener { viewModel.nextWeek() }

        dayViews.forEachIndexed { index, view ->
            view.setOnClickListener {
                viewModel.currentWeekStart.value?.let { weekStart ->
                    val calendar = Calendar.getInstance()
                    calendar.time = weekStart
                    calendar.add(Calendar.DAY_OF_MONTH, index)
                    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    viewModel.selectDay(dateFormat.format(calendar.time))
                }
            }
        }

        // Logic: Click card to view recipe if exists, otherwise show suggestions
        binding.cardBreakfast.setOnClickListener {
            val recipe = viewModel.selectedDay.value?.breakfast
            if (recipe != null) openRecipeDetail(recipe) else showMealSuggestionsDialog("breakfast")
        }
        
        binding.cardLunch.setOnClickListener {
            val recipe = viewModel.selectedDay.value?.lunch
            if (recipe != null) openRecipeDetail(recipe) else showMealSuggestionsDialog("lunch")
        }
        
        binding.cardDinner.setOnClickListener {
            val recipe = viewModel.selectedDay.value?.dinner
            if (recipe != null) openRecipeDetail(recipe) else showMealSuggestionsDialog("dinner")
        }

        binding.fabRandomMeals.setOnClickListener {
            viewModel.generateRandomWeekPlan()
        }
    }

    private fun openRecipeDetail(recipe: Recipe) {
        val fragment = RecipeDetailFragment.newInstance(recipe)
        (activity as? MainActivity)?.loadFragment(fragment)
    }

    private fun setupObservers() {
        viewModel.currentWeekStart.observe(viewLifecycleOwner) {
            binding.tvWeekRange.text = viewModel.getWeekRangeDisplay()
            updateDayDates()
        }

        viewModel.selectedDay.observe(viewLifecycleOwner) { dailyMeals ->
            updateSelectedDayDisplay(dailyMeals)
            highlightSelectedDay(dailyMeals.date)
        }
        
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    private fun updateDayDates() {
        dayViews.forEachIndexed { index, view ->
            view.findViewById<TextView>(R.id.tvDayNumber).text = viewModel.getDayDate(index)
        }
    }

    private fun updateSelectedDayDisplay(dailyMeals: DailyMeals) {
        binding.tvSelectedDay.text = "${dailyMeals.dayName}, ${formatDisplayDate(dailyMeals.date)}"

        binding.tvBreakfast.text = dailyMeals.breakfast?.name ?: "Select breakfast"
        binding.tvBreakfast.alpha = if (dailyMeals.breakfast != null) 1.0f else 0.5f

        binding.tvLunch.text = dailyMeals.lunch?.name ?: "Select lunch"
        binding.tvLunch.alpha = if (dailyMeals.lunch != null) 1.0f else 0.5f

        binding.tvDinner.text = dailyMeals.dinner?.name ?: "Select dinner"
        binding.tvDinner.alpha = if (dailyMeals.dinner != null) 1.0f else 0.5f
    }

    private fun highlightSelectedDay(dateString: String) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val selectedDate = try { dateFormat.parse(dateString) } catch (e: Exception) { null } ?: return

        dayViews.forEachIndexed { index, view ->
            viewModel.currentWeekStart.value?.let { weekStart ->
                val calendar = Calendar.getInstance().apply { 
                    time = weekStart
                    add(Calendar.DAY_OF_MONTH, index)
                }
                view.isSelected = isSameDay(calendar.time, selectedDate)
            }
        }
    }

    private fun isSameDay(d1: Date, d2: Date): Boolean {
        val c1 = Calendar.getInstance().apply { time = d1 }
        val c2 = Calendar.getInstance().apply { time = d2 }
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) && 
               c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
    }

    private fun formatDisplayDate(dateString: String): String {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("MMM d", Locale.getDefault())
        return try {
            val date = inputFormat.parse(dateString)
            outputFormat.format(date!!)
        } catch (e: Exception) {
            dateString
        }
    }

    private fun showMealSuggestionsDialog(mealType: String) {
        viewModel.getRandomMealSuggestions(mealType)

        val dialogBinding = DialogMealSuggestionsBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialogBinding.rvSuggestions.layoutManager = LinearLayoutManager(requireContext())
        
        viewModel.mealSuggestions.observe(viewLifecycleOwner) { suggestions ->
            dialogBinding.rvSuggestions.adapter = MealSuggestionAdapter(
                suggestions = suggestions,
                onAddClick = { suggestion ->
                    viewModel.addMealToDay(suggestion)
                    dialog.dismiss()
                },
                onInfoClick = { suggestion ->
                    // View full recipe detail
                    openRecipeDetail(suggestion.recipe)
                    dialog.dismiss()
                },
                onFavoriteClick = { suggestion ->
                    // Heart it!
                    viewModel.toggleFavorite(suggestion.recipe)
                    Toast.makeText(requireContext(), "Added to Favorites!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}