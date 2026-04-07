package com.example.recipefy.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import com.example.recipefy.data.remote.FirebaseFunctionsClient
import com.example.recipefy.data.repository.RecipeRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFunctions(): FirebaseFunctions = FirebaseFunctions.getInstance()

    @Provides
    @Singleton
    fun provideFunctionsClient(): FirebaseFunctionsClient = FirebaseFunctionsClient()

    @Provides
    @Singleton
    fun provideRecipeRepository(
        functionsClient: FirebaseFunctionsClient,
        firestore: FirebaseFirestore,
        auth: FirebaseAuth
    ): RecipeRepository = RecipeRepository(functionsClient, firestore, auth)
}