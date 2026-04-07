package com.example.recipefy.data.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Recipe(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val cuisine: String = "Various",
    val region: String = "",
    val ingredients: List<Ingredient> = emptyList(),
    val instructions: List<String> = emptyList(),
    val prepTime: Int = 0,
    val cookTime: Int = 0,
    val servings: Int = 4,
    val imageUrl: String = "",
    val dietaryTags: List<String> = emptyList(),
    val isAIGenerated: Boolean = false,
    val matchPercentage: Int = 100,
    val spiceLevel: String = "Medium",
    val authenticIngredientCount: Int = 0,
    val source: String = "spoonacular",
    val cachedAt: Long = 0,
    val aiTips: List<String> = emptyList(),
    val suggestedSides: List<String> = emptyList(),
    val calories: Int = 0,
    val protein: String = "",
    val carbs: String = "",
    val fat: String = ""
) : Parcelable {
    val totalTime: Int get() = prepTime + cookTime
}

@Parcelize
data class Ingredient(
    val name: String = "",
    val amount: String = "",
    val original: String = "",
    val isAuthentic: Boolean = false
) : Parcelable