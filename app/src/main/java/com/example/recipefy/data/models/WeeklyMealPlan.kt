package com.example.recipefy.data.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class WeeklyMealPlan(
    val id: String = "",
    val weekStartDate: Date = Date(),
    val meals: Map<String, DailyMeals> = emptyMap(),
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable

@Parcelize
data class DailyMeals(
    val date: String = "",
    val dayName: String = "",
    val breakfast: Recipe? = null,
    val lunch: Recipe? = null,
    val dinner: Recipe? = null
) : Parcelable

@Parcelize
data class MealSuggestion(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val prepTime: Int = 0,
    val mealType: String = "", // breakfast, lunch, dinner
    val recipe: Recipe = Recipe() // Link to full recipe
) : Parcelable