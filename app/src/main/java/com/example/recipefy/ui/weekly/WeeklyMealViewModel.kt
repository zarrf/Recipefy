package com.example.recipefy.ui.weekly

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipefy.data.models.DailyMeals
import com.example.recipefy.data.models.MealSuggestion
import com.example.recipefy.data.models.Recipe
import com.example.recipefy.data.models.Ingredient
import com.example.recipefy.data.models.WeeklyMealPlan
import com.example.recipefy.data.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class WeeklyMealViewModel @Inject constructor(
    private val repository: RecipeRepository
) : ViewModel() {

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _currentWeekStart = MutableLiveData<Date>()
    val currentWeekStart: LiveData<Date> = _currentWeekStart

    private val _selectedDay = MutableLiveData<DailyMeals>()
    val selectedDay: LiveData<DailyMeals> = _selectedDay

    private val _weeklyPlan = MutableLiveData<WeeklyMealPlan>()
    val weeklyPlan: LiveData<WeeklyMealPlan> = _weeklyPlan

    private val _mealSuggestions = MutableLiveData<List<MealSuggestion>>()
    val mealSuggestions: LiveData<List<MealSuggestion>> = _mealSuggestions

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val dayFormat = SimpleDateFormat("EEEE", Locale.getDefault())
    private val displayDateFormat = SimpleDateFormat("MMM d", Locale.getDefault())

    init {
        initializeCurrentWeek()
    }

    private fun initializeCurrentWeek() {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        _currentWeekStart.value = calendar.time
        loadWeekPlan()
    }

    fun previousWeek() {
        _currentWeekStart.value?.let { date ->
            val calendar = Calendar.getInstance()
            calendar.time = date
            calendar.add(Calendar.WEEK_OF_YEAR, -1)
            _currentWeekStart.value = calendar.time
            loadWeekPlan()
        }
    }

    fun nextWeek() {
        _currentWeekStart.value?.let { date ->
            val calendar = Calendar.getInstance()
            calendar.time = date
            calendar.add(Calendar.WEEK_OF_YEAR, 1)
            _currentWeekStart.value = calendar.time
            loadWeekPlan()
        }
    }

    private fun loadWeekPlan() {
        val weekStart = _currentWeekStart.value ?: return
        val mealsMap = mutableMapOf<String, DailyMeals>()
        val calendar = Calendar.getInstance()
        calendar.time = weekStart

        for (i in 0..6) {
            val date = dateFormat.format(calendar.time)
            val dayName = dayFormat.format(calendar.time)
            mealsMap[date] = DailyMeals(date = date, dayName = dayName)
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        _weeklyPlan.value = WeeklyMealPlan(
            id = "week_${dateFormat.format(weekStart)}",
            weekStartDate = weekStart,
            meals = mealsMap
        )
        selectDay(dateFormat.format(weekStart))
    }

    fun selectDay(date: String) {
        _weeklyPlan.value?.meals?.get(date)?.let {
            _selectedDay.value = it
        }
    }

    fun getRandomMealSuggestions(mealType: String) {
        viewModelScope.launch {
            _isLoading.value = true
            delay(800)
            val suggestions = when (mealType.lowercase()) {
                "breakfast" -> generateBreakfastSuggestions()
                "lunch" -> generateLunchSuggestions()
                "dinner" -> generateDinnerSuggestions()
                else -> generateRandomMeals()
            }
            _mealSuggestions.value = suggestions
            _isLoading.value = false
        }
    }

    fun generateRandomWeekPlan() {
        viewModelScope.launch {
            _isLoading.value = true
            delay(1000)
            val weekStart = _currentWeekStart.value ?: return@launch
            val updatedMealsMap = mutableMapOf<String, DailyMeals>()
            val calendar = Calendar.getInstance()
            calendar.time = weekStart

            val breakfasts = generateBreakfastSuggestions()
            val lunches = generateLunchSuggestions()
            val dinners = generateDinnerSuggestions()

            if (breakfasts.isEmpty() || lunches.isEmpty() || dinners.isEmpty()) {
                _isLoading.value = false
                return@launch
            }

            for (i in 0..6) {
                val date = dateFormat.format(calendar.time)
                val dayName = dayFormat.format(calendar.time)
                updatedMealsMap[date] = DailyMeals(
                    date = date,
                    dayName = dayName,
                    breakfast = breakfasts.random().recipe,
                    lunch = lunches.random().recipe,
                    dinner = dinners.random().recipe
                )
                calendar.add(Calendar.DAY_OF_MONTH, 1)
            }

            _weeklyPlan.value = _weeklyPlan.value?.copy(meals = updatedMealsMap)
            _selectedDay.value = updatedMealsMap[_selectedDay.value?.date ?: dateFormat.format(weekStart)]
            _isLoading.value = false
        }
    }

    fun addMealToDay(suggestion: MealSuggestion) {
        val date = _selectedDay.value?.date ?: return
        _weeklyPlan.value?.let { plan ->
            val updatedMeals = plan.meals.toMutableMap()
            val currentDay = updatedMeals[date] ?: return
            val updatedDay = when (suggestion.mealType) {
                "breakfast" -> currentDay.copy(breakfast = suggestion.recipe)
                "lunch" -> currentDay.copy(lunch = suggestion.recipe)
                "dinner" -> currentDay.copy(dinner = suggestion.recipe)
                else -> currentDay
            }
            updatedMeals[date] = updatedDay
            _weeklyPlan.value = plan.copy(meals = updatedMeals)
            _selectedDay.value = updatedDay
        }
    }

    fun toggleFavorite(recipe: Recipe) {
        viewModelScope.launch {
            repository.toggleFavorite(recipe)
        }
    }

    private fun generateBreakfastSuggestions() = listOf(
        Recipe(
            id = "b1", name = "Classic Pancakes", description = "Fluffy golden pancakes.",
            prepTime = 10, cookTime = 10, isAIGenerated = true,
            ingredients = listOf(
                Ingredient("Flour", "1.5 cups"), Ingredient("Milk", "1.25 cups"),
                Ingredient("Egg", "1 large"), Ingredient("Butter", "3 tbsp")
            ),
            instructions = listOf(
                "Whisk dry ingredients in a bowl.", "Mix in milk, egg, and melted butter.",
                "Heat a lightly oiled griddle or frying pan over medium-high heat.",
                "Pour batter onto the griddle and cook until brown on both sides."
            ),
            suggestedSides = listOf("Maple Syrup", "Fresh Berries")
        ),
        Recipe(
            id = "b2", name = "Avocado Toast", description = "Creamy avocado on toasted sourdough.",
            prepTime = 5, cookTime = 5, isAIGenerated = true,
            ingredients = listOf(
                Ingredient("Sourdough bread", "2 slices"), Ingredient("Ripe Avocado", "1"),
                Ingredient("Lemon juice", "1 tsp"), Ingredient("Red pepper flakes", "pinch")
            ),
            instructions = listOf(
                "Toast the sourdough slices until golden brown.",
                "Mash avocado in a bowl with lemon juice and salt.",
                "Spread avocado mixture onto toast.", "Sprinkle with red pepper flakes."
            ),
            suggestedSides = listOf("Poached Egg", "Cherry Tomatoes")
        ),
        Recipe(
            id = "b3", name = "Greek Yogurt Bowl", description = "Protein-packed yogurt with fruit.",
            prepTime = 5, cookTime = 0, isAIGenerated = true,
            ingredients = listOf(
                Ingredient("Greek Yogurt", "1 cup"), Ingredient("Honey", "1 tbsp"),
                Ingredient("Granola", "1/4 cup"), Ingredient("Blueberries", "1/2 cup")
            ),
            instructions = listOf(
                "Place yogurt in a serving bowl.", "Drizzle with honey.",
                "Top with granola and fresh blueberries.", "Serve immediately."
            ),
            suggestedSides = listOf("Walnuts", "Sliced Banana")
        ),
        Recipe(
            id = "b4", name = "Omelette", description = "Classic three-egg omelette.",
            prepTime = 5, cookTime = 5, isAIGenerated = true,
            ingredients = listOf(
                Ingredient("Eggs", "3 large"), Ingredient("Cheese", "1/4 cup"),
                Ingredient("Butter", "1 tbsp"), Ingredient("Chives", "1 tsp")
            ),
            instructions = listOf(
                "Beat eggs in a bowl with a pinch of salt.",
                "Melt butter in a non-stick pan over medium heat.",
                "Pour eggs into pan and cook until edges are set.",
                "Sprinkle cheese and chives, fold in half, and serve."
            ),
            suggestedSides = listOf("Whole Wheat Toast", "Green Salad")
        ),
        Recipe(
            id = "b5", name = "Smoothie Bowl", description = "Thick berry smoothie topped with seeds.",
            prepTime = 10, cookTime = 0, isAIGenerated = true,
            ingredients = listOf(
                Ingredient("Frozen Berries", "1 cup"), Ingredient("Banana", "1"),
                Ingredient("Almond Milk", "1/2 cup"), Ingredient("Chia Seeds", "1 tbsp")
            ),
            instructions = listOf(
                "Blend frozen berries, banana, and milk until thick and smooth.",
                "Pour into a bowl.", "Top with chia seeds and granola.", "Enjoy with a spoon."
            ),
            suggestedSides = listOf("Almond Butter", "Hemp Seeds")
        )
    ).map { recipe -> MealSuggestion(id = recipe.id, name = recipe.name, mealType = "breakfast", recipe = recipe, prepTime = recipe.prepTime) }

    private fun generateLunchSuggestions() = listOf(
        Recipe(
            id = "l1", name = "Chicken Caesar Salad", description = "Fresh romaine with grilled chicken.",
            prepTime = 10, cookTime = 10, isAIGenerated = true,
            ingredients = listOf(
                Ingredient("Grilled Chicken", "200g"), Ingredient("Romaine Lettuce", "2 cups"),
                Ingredient("Parmesan", "2 tbsp"), Ingredient("Caesar Dressing", "3 tbsp")
            ),
            instructions = listOf(
                "Chop romaine lettuce and place in a bowl.", "Slice grilled chicken breast.",
                "Toss lettuce with dressing and parmesan.", "Top with chicken and croutons."
            ),
            suggestedSides = listOf("Garlic Bread", "Lemonade")
        ),
        Recipe(
            id = "l2", name = "Turkey Sandwich", description = "Classic turkey and swiss on rye.",
            prepTime = 5, cookTime = 0, isAIGenerated = true,
            ingredients = listOf(
                Ingredient("Turkey Breast", "4 slices"), Ingredient("Swiss Cheese", "1 slice"),
                Ingredient("Rye Bread", "2 slices"), Ingredient("Mustard", "1 tbsp")
            ),
            instructions = listOf(
                "Spread mustard on both slices of bread.", "Layer turkey and cheese.",
                "Add lettuce and tomato if desired.", "Close sandwich and cut diagonally."
            ),
            suggestedSides = listOf("Potato Chips", "Pickle Spear")
        ),
        Recipe(
            id = "l3", name = "Quinoa Bowl", description = "Healthy quinoa with roasted veggies.",
            prepTime = 10, cookTime = 15, isAIGenerated = true,
            ingredients = listOf(
                Ingredient("Quinoa", "1 cup cooked"), Ingredient("Chickpeas", "1/2 cup"),
                Ingredient("Cucumber", "1/2 cup"), Ingredient("Tahini", "2 tbsp")
            ),
            instructions = listOf(
                "Place cooked quinoa in a bowl.", "Add chickpeas and diced cucumber.",
                "Drizzle with tahini dressing.", "Season with salt and lemon."
            ),
            suggestedSides = listOf("Hummus", "Pita Bread")
        ),
        Recipe(
            id = "l4", name = "Caprese Pasta", description = "Light pasta with basil and mozzarella.",
            prepTime = 5, cookTime = 10, isAIGenerated = true,
            ingredients = listOf(
                Ingredient("Pasta", "200g"), Ingredient("Cherry Tomatoes", "1 cup"),
                Ingredient("Fresh Mozzarella", "100g"), Ingredient("Fresh Basil", "handful")
            ),
            instructions = listOf(
                "Cook pasta according to package directions.", "Halve tomatoes and cube mozzarella.",
                "Toss hot pasta with tomatoes, mozzarella, and basil.", "Drizzle with olive oil."
            ),
            suggestedSides = listOf("Arugula Salad", "Iced Tea")
        ),
        Recipe(
            id = "l5", name = "Vegetable Wrap", description = "Fresh veggies in a whole wheat wrap.",
            prepTime = 10, cookTime = 0, isAIGenerated = true,
            ingredients = listOf(
                Ingredient("Tortilla", "1 large"), Ingredient("Hummus", "2 tbsp"),
                Ingredient("Spinach", "1/2 cup"), Ingredient("Bell Pepper", "1/2")
            ),
            instructions = listOf(
                "Spread hummus over the tortilla.", "Layer spinach and sliced bell peppers.",
                "Roll tightly.", "Cut in half to serve."
            ),
            suggestedSides = listOf("Apple Slices", "Yogurt")
        )
    ).map { recipe -> MealSuggestion(id = recipe.id, name = recipe.name, mealType = "lunch", recipe = recipe, prepTime = recipe.prepTime) }

    private fun generateDinnerSuggestions() = listOf(
        Recipe(
            id = "d1", name = "Grilled Salmon", description = "Omega-3 rich salmon with lemon.",
            prepTime = 5, cookTime = 15, isAIGenerated = true,
            ingredients = listOf(
                Ingredient("Salmon Fillet", "2 units"), Ingredient("Lemon", "1"),
                Ingredient("Asparagus", "1 bunch"), Ingredient("Olive Oil", "2 tbsp")
            ),
            instructions = listOf(
                "Preheat oven to 200°C.", "Place salmon and asparagus on a baking sheet.",
                "Drizzle with oil and lemon juice.", "Bake for 12-15 minutes."
            ),
            suggestedSides = listOf("Brown Rice", "Roasted Potatoes")
        ),
        Recipe(
            id = "d2", name = "Beef Stir Fry", description = "Quick beef and broccoli in ginger sauce.",
            prepTime = 10, cookTime = 10, isAIGenerated = true,
            ingredients = listOf(
                Ingredient("Beef Strips", "300g"), Ingredient("Broccoli", "2 cups"),
                Ingredient("Ginger", "1 tsp"), Ingredient("Soy Sauce", "3 tbsp")
            ),
            instructions = listOf(
                "Heat oil in a wok over high heat.", "Sear beef until browned, then remove.",
                "Stir-fry broccoli and ginger.", "Return beef to pan and toss with soy sauce."
            ),
            suggestedSides = listOf("Noodles", "Sesame Seeds")
        ),
        Recipe(
            id = "d3", name = "Chicken Parmesan", description = "Crispy chicken with melted mozzarella.",
            prepTime = 15, cookTime = 20, isAIGenerated = true,
            ingredients = listOf(
                Ingredient("Chicken Breast", "2 units"), Ingredient("Marinara Sauce", "1 cup"),
                Ingredient("Mozzarella", "1/2 cup"), Ingredient("Breadcrumbs", "1/2 cup")
            ),
            instructions = listOf(
                "Coat chicken in breadcrumbs.", "Fry in a pan until golden.",
                "Top with sauce and mozzarella.", "Broil until cheese is bubbly."
            ),
            suggestedSides = listOf("Spaghetti", "Zucchini Noodles")
        ),
        Recipe(
            id = "d4", name = "Vegetable Curry", description = "Flavorful coconut milk curry.",
            prepTime = 10, cookTime = 25, isAIGenerated = true,
            ingredients = listOf(
                Ingredient("Chickpeas", "1 can"), Ingredient("Coconut Milk", "1 can"),
                Ingredient("Curry Powder", "2 tbsp"), Ingredient("Spinach", "2 cups")
            ),
            instructions = listOf(
                "Sauté onions and curry powder.", "Add chickpeas and coconut milk.",
                "Simmer for 15 minutes.", "Stir in spinach until wilted."
            ),
            suggestedSides = listOf("Naan Bread", "Basmati Rice")
        ),
        Recipe(
            id = "d5", name = "Shrimp Pasta", description = "Garlic shrimp over linguine.",
            prepTime = 10, cookTime = 10, isAIGenerated = true,
            ingredients = listOf(
                Ingredient("Shrimp", "250g"), Ingredient("Garlic", "3 cloves"),
                Ingredient("Linguine", "200g"), Ingredient("Parsley", "1 tbsp")
            ),
            instructions = listOf(
                "Cook linguine in salted water.", "Sauté shrimp with garlic in butter.",
                "Toss pasta with shrimp mixture.", "Sprinkle with fresh parsley."
            ),
            suggestedSides = listOf("White Wine", "Caesar Salad")
        )
    ).map { recipe -> MealSuggestion(id = recipe.id, name = recipe.name, mealType = "dinner", recipe = recipe, prepTime = recipe.prepTime) }

    private fun generateRandomMeals() = (generateBreakfastSuggestions() + generateLunchSuggestions() + generateDinnerSuggestions()).shuffled()

    fun getWeekRangeDisplay(): String {
        val start = _currentWeekStart.value ?: return ""
        val calendar = Calendar.getInstance().apply { time = start }
        val end = calendar.apply { add(Calendar.DAY_OF_MONTH, 6) }.time
        return "${displayDateFormat.format(start)} - ${displayDateFormat.format(end)}"
    }

    fun getDayDate(dayOffset: Int): String {
        val start = _currentWeekStart.value ?: return ""
        val calendar = Calendar.getInstance().apply { 
            time = start
            add(Calendar.DAY_OF_MONTH, dayOffset)
        }
        return displayDateFormat.format(calendar.time)
    }

    fun clearMessages() { _error.value = null }
}
