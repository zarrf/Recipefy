package com.example.recipefy.data.models

data class User(
    val uid: String = "",
    val name: String = "",
    val dob: String = "",
    val email: String = "",
    val isAdmin: Boolean = false
)