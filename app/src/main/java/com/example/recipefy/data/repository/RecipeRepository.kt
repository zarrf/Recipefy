package com.example.recipefy.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.recipefy.data.models.Recipe
import com.example.recipefy.data.models.Ingredient
import com.example.recipefy.data.remote.FirebaseFunctionsClient
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecipeRepository @Inject constructor(
    private val functionsClient: FirebaseFunctionsClient,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val TAG = "RecipeRepository"

    suspend fun suggestRecipes(ingredients: List<String>, cuisine: String, strict: Boolean): Result<List<Recipe>> {
        return try {
            // UPDATED: Now passing 'cuisine' to the Cloud Function client
            val recipes = functionsClient.getRecipeSuggestions(ingredients, cuisine, strict)
            
            if (recipes.isEmpty()) {
                Log.d(TAG, "Backend returned no recipes, using fallback mocks")
                Result.success(getMockRecipes(ingredients))
            } else {
                Result.success(recipes)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Backend call failed: ${e.message}", e)
            // Still provide mock data if the network/server is completely down
            Result.success(getMockRecipes(ingredients))
        }
    }

    private fun getMockRecipes(inputIngredients: List<String>): List<Recipe> {
        val mainIngred = inputIngredients.firstOrNull() ?: "Ingredient"
        return listOf(
            Recipe(
                id = "mock_1",
                name = "Delicious $mainIngred Stir-Fry",
                description = "A quick and healthy meal made with your $mainIngred and fresh vegetables.",
                cuisine = "Various",
                ingredients = listOf(
                    Ingredient(name = mainIngred, amount = "500g"),
                    Ingredient(name = "Soy Sauce", amount = "2 tbsp"),
                    Ingredient(name = "Garlic", amount = "2 cloves")
                ),
                instructions = listOf(
                    "Wash and prep your $mainIngred.",
                    "Heat oil in a large pan or wok.",
                    "Stir-fry ingredients for 10-15 minutes until golden.",
                    "Serve hot with rice or noodles."
                ),
                isAIGenerated = true,
                prepTime = 10,
                cookTime = 15,
                imageUrl = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c"
            )
        )
    }

    suspend fun getFavorites(): List<Recipe> {
        val userId = auth.currentUser?.uid ?: return emptyList()
        return try {
            firestore.collection("users").document(userId).collection("favorites")
                .get().await().toObjects(Recipe::class.java)
        } catch (e: Exception) { emptyList() }
    }

    suspend fun toggleFavorite(recipe: Recipe) {
        val userId = auth.currentUser?.uid ?: return
        val docRef = firestore.collection("users").document(userId).collection("favorites").document(recipe.id)
        if (docRef.get().await().exists()) docRef.delete().await() else docRef.set(recipe).await()
    }

    suspend fun getAllCachedRecipes(): List<Recipe> = emptyList()
}
