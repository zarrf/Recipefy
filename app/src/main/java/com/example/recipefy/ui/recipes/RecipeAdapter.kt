package com.example.recipefy.ui.recipes

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.recipefy.R
import com.example.recipefy.data.models.Recipe

class RecipeAdapter(
    private val onItemClick: (Recipe) -> Unit,
    private val onFavoriteClick: (Recipe) -> Unit
) : ListAdapter<Recipe, RecipeAdapter.ViewHolder>(RecipeDiffCallback()) {

    fun updateList(newList: List<Recipe>) {
        submitList(newList)
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivRecipeImage: ImageView = itemView.findViewById(R.id.ivRecipeImage)
        val tvSource: TextView = itemView.findViewById(R.id.tvSource)
        val cardSource: View = itemView.findViewById(R.id.cardSource)
        val tvMatchPercentage: TextView = itemView.findViewById(R.id.tvMatchPercentage)
        val ivFavorite: ImageView = itemView.findViewById(R.id.ivFavorite)
        val tvRecipeName: TextView = itemView.findViewById(R.id.tvRecipeName)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        val tvServings: TextView = itemView.findViewById(R.id.tvServings)
        val cardAiTips: View = itemView.findViewById(R.id.cardAiTips)
        val tvAiTip: TextView = itemView.findViewById(R.id.tvAiTip)
        val cardView: View = itemView.findViewById(R.id.cardView)
        val tvCuisine: TextView = itemView.findViewById(R.id.tvCuisine)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recipe_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val recipe = getItem(position)

        Glide.with(holder.itemView.context)
            .load(recipe.imageUrl.ifEmpty { R.drawable.ic_placeholder })
            .placeholder(R.drawable.ic_placeholder)
            .into(holder.ivRecipeImage)

        if (recipe.isAIGenerated) {
            holder.cardSource.setBackgroundColor(holder.itemView.context.getColor(R.color.ai_badge))
            holder.tvSource.text = "AI Generated"
        } else {
            holder.cardSource.setBackgroundColor(holder.itemView.context.getColor(R.color.spoonacular_badge))
            holder.tvSource.text = "Recipe"
        }

        // Match Percentage logic
        holder.tvMatchPercentage.visibility = if (recipe.matchPercentage > 0) View.VISIBLE else View.GONE
        holder.tvMatchPercentage.text = "${recipe.matchPercentage}% Match"

        // Cuisine Badge
        holder.tvCuisine.text = recipe.cuisine
        holder.tvRecipeName.text = recipe.name
        holder.tvDescription.text = recipe.description
        holder.tvTime.text = "${recipe.totalTime} min"
        holder.tvServings.text = "${recipe.servings} servings"

        // AI Tips
        if (recipe.aiTips.isNotEmpty()) {
            holder.cardAiTips.visibility = View.VISIBLE
            holder.tvAiTip.text = "💡 ${recipe.aiTips.first()}"
        } else {
            holder.cardAiTips.visibility = View.GONE
        }

        holder.ivFavorite.setOnClickListener { onFavoriteClick(recipe) }
        holder.cardView.setOnClickListener { onItemClick(recipe) }
    }

    class RecipeDiffCallback : DiffUtil.ItemCallback<Recipe>() {
        override fun areItemsTheSame(oldItem: Recipe, newItem: Recipe) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Recipe, newItem: Recipe) = oldItem == newItem
    }
}