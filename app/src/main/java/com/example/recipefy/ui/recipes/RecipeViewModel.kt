package com.example.recipefy.ui.recipes

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipefy.data.models.Recipe
import com.example.recipefy.data.repository.RecipeRepository
import com.example.recipefy.data.remote.FirebaseFunctionsClient
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipeViewModel @Inject constructor(
    private val repository: RecipeRepository,
    private val functionsClient: FirebaseFunctionsClient
) : ViewModel() {

    private val _selectedIngredients = MutableLiveData<List<String>>(emptyList())
    val selectedIngredients: LiveData<List<String>> = _selectedIngredients

    private val _recipes = MutableLiveData<List<Recipe>>(emptyList())
    val recipes: LiveData<List<Recipe>> = _recipes

    private val _favorites = MutableLiveData<List<Recipe>>(emptyList())
    val favorites: LiveData<List<Recipe>> = _favorites

    private val _cachedRecipes = MutableLiveData<List<Recipe>>(emptyList())
    val cachedRecipes: LiveData<List<Recipe>> = _cachedRecipes

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _adminActionResult = MutableLiveData<String?>(null)
    val adminActionResult: LiveData<String?> = _adminActionResult

    private val _selectedCuisine = MutableLiveData<String>("All")
    val selectedCuisine: LiveData<String> = _selectedCuisine

    fun addIngredient(ingredient: String) {
        val current = _selectedIngredients.value.orEmpty().toMutableList()
        if (!current.contains(ingredient)) {
            current.add(ingredient)
            _selectedIngredients.value = current
        }
    }

    fun removeIngredient(ingredient: String) {
        val current = _selectedIngredients.value.orEmpty().toMutableList()
        current.remove(ingredient)
        _selectedIngredients.value = current
    }

    fun clearIngredients() {
        _selectedIngredients.value = emptyList()
        _recipes.value = emptyList()
    }

    fun setCuisine(cuisine: String) {
        _selectedCuisine.value = cuisine
    }

    fun searchRecipes() {
        val ingredients = _selectedIngredients.value.orEmpty()
        val cuisine = _selectedCuisine.value ?: "All"
        
        if (ingredients.isEmpty()) return

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            // Pass both ingredients and the selected cuisine
            val result = repository.suggestRecipes(ingredients, cuisine, strict = false)
            if (result.isSuccess) {
                _recipes.value = result.getOrNull().orEmpty()
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Failed to find recipes"
            }
            _isLoading.value = false
        }
    }

    fun loadFavorites() {
        viewModelScope.launch {
            _isLoading.value = true
            _favorites.value = repository.getFavorites()
            _isLoading.value = false
        }
    }

    fun loadAllCachedRecipes() {
        viewModelScope.launch {
            _isLoading.value = true
            _cachedRecipes.value = repository.getAllCachedRecipes()
            _isLoading.value = false
        }
    }

    fun setAdminRole(email: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = functionsClient.setAdminRole(email)
            _adminActionResult.value = if (result.isSuccess) result.getOrNull() else result.exceptionOrNull()?.message
            _isLoading.value = false
        }
    }

    fun retry() {
        searchRecipes()
    }

    fun toggleFavorite(recipe: Recipe) {
        viewModelScope.launch {
            repository.toggleFavorite(recipe)
            loadFavorites()
            loadAllCachedRecipes()
        }
    }
}
