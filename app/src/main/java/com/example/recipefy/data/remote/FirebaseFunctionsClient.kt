package com.example.recipefy.data.remote

import android.util.Log
import com.google.firebase.functions.FirebaseFunctions
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.recipefy.data.models.Recipe
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import javax.inject.Singleton
import com.google.firebase.ktx.Firebase
import com.google.firebase.functions.ktx.functions

@Singleton
class FirebaseFunctionsClient @Inject constructor() {

    private val functions: FirebaseFunctions = Firebase.functions
    private val gson = Gson()
    private val timeoutMs = 25000L // Increased to 25s for Spoonacular's multiple calls

    companion object {
        private const val TAG = "FunctionsClient"
    }

    suspend fun getRecipeSuggestions(ingredients: List<String>, cuisine: String, strict: Boolean): List<Recipe> {
        return try {
            withTimeout(timeoutMs) {
                // Pass ingredients AND cuisine to the cloud function
                val data = hashMapOf(
                    "ingredients" to ingredients,
                    "cuisine" to cuisine,
                    "strict" to strict
                )

                Log.d(TAG, "📡 Calling Spoonacular Function: $ingredients, Cuisine: $cuisine")

                val result = functions
                    .getHttpsCallable("suggestRecipes")
                    .call(data)
                    .await()

                val responseMap = result.data as? Map<*, *>
                val recipesRaw = responseMap?.get("recipes") ?: emptyList<Any>()
                val recipesJson = gson.toJson(recipesRaw)

                val type = object : TypeToken<List<Recipe>>() {}.type
                val recipes: List<Recipe> = gson.fromJson(recipesJson, type) ?: emptyList()

                Log.d(TAG, "✅ Received ${recipes.size} recipes")
                recipes
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error in Functions call: ${e.message}")
            throw e
        }
    }

    suspend fun setAdminRole(email: String): Result<String> {
        return try {
            val data = hashMapOf("email" to email)
            val result = functions
                .getHttpsCallable("setAdminRole")
                .call(data)
                .await()

            val message = (result.data as? Map<*, *>)?.get("message") as? String ?: "Success"
            Result.success(message)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
