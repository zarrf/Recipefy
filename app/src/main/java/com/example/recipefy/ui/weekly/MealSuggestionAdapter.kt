package com.example.recipefy.ui.weekly

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.recipefy.R
import com.example.recipefy.data.models.MealSuggestion

class MealSuggestionAdapter(
    private val suggestions: List<MealSuggestion>,
    private val onAddClick: (MealSuggestion) -> Unit,
    private val onInfoClick: (MealSuggestion) -> Unit,
    private val onFavoriteClick: (MealSuggestion) -> Unit
) : RecyclerView.Adapter<MealSuggestionAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvMealName: TextView = itemView.findViewById(R.id.tvMealName)
        val tvMealTime: TextView = itemView.findViewById(R.id.tvMealTime)
        val ivAdd: ImageView = itemView.findViewById(R.id.ivAdd)
        val ivInfo: ImageView = itemView.findViewById(R.id.ivInfo)
        val ivFavorite: ImageView = itemView.findViewById(R.id.ivFavorite)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_meal_suggestions, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val suggestion = suggestions[position]
        holder.tvMealName.text = suggestion.name
        holder.tvMealTime.text = "${suggestion.prepTime} min"

        holder.ivAdd.setOnClickListener { onAddClick(suggestion) }
        holder.ivInfo.setOnClickListener { onInfoClick(suggestion) }
        holder.ivFavorite.setOnClickListener { onFavoriteClick(suggestion) }
        
        // Also allow clicking the name to see info
        holder.tvMealName.setOnClickListener { onInfoClick(suggestion) }
    }

    override fun getItemCount() = suggestions.size
}