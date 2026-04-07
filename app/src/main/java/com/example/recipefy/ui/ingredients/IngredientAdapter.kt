package com.example.recipefy.ui.ingredients

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.recipefy.R

class IngredientAdapter(
    private val ingredients: MutableList<String>,
    private val isRemovable: Boolean = false,
    private val onItemClick: ((String) -> Unit)? = null,
    private val onRemoveClick: ((String) -> Unit)? = null
) : RecyclerView.Adapter<IngredientAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvIngredient: TextView = itemView.findViewById(R.id.tvIngredient)
        val ivRemove: ImageView? = itemView.findViewById(R.id.ivRemove)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val layoutId = if (isRemovable) R.layout.item_selected_ingredient else R.layout.item_ingredient_chip
        val view = LayoutInflater.from(parent.context).inflate(layoutId, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ingredient = ingredients[position]
        holder.tvIngredient.text = ingredient

        holder.itemView.setOnClickListener {
            onItemClick?.invoke(ingredient)
        }

        if (isRemovable) {
            holder.ivRemove?.setOnClickListener {
                onRemoveClick?.invoke(ingredient)
            }
        }
    }

    override fun getItemCount() = ingredients.size

    fun updateList(newList: List<String>) {
        ingredients.clear()
        ingredients.addAll(newList)
        notifyDataSetChanged()
    }
}