package com.example.recipefy.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipefy.data.models.User
import com.example.recipefy.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _userProfile = MutableLiveData<User?>(null)
    val userProfile: LiveData<User?> = _userProfile

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _isLoggedIn = MutableLiveData<Boolean>()
    val isLoggedIn: LiveData<Boolean> = _isLoggedIn

    companion object {
        // This static variable stays true as long as the app process is alive
        private var sessionVerifiedThisRun = false
    }

    init {
        checkInitialLoginStatus()
    }

    private fun checkInitialLoginStatus() {
        val currentFirebaseUser = authRepository.currentUser
        if (currentFirebaseUser != null && sessionVerifiedThisRun) {
            // Already logged in AND verified for this app session
            viewModelScope.launch {
                val profile = authRepository.getUserProfile(currentFirebaseUser.uid)
                _userProfile.value = profile
                _isLoggedIn.value = true
            }
        } else {
            // Not logged in OR first time opening the app this run
            // We force a logout to satisfy your "Login Every Time" requirement
            logout()
        }
    }

    fun login(email: String, pass: String) {
        if (email.isEmpty() || pass.isEmpty()) {
            _error.value = "Please fill all fields"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = authRepository.login(email, pass)
            if (result.isSuccess) {
                sessionVerifiedThisRun = true // Mark session as verified
                _userProfile.value = result.getOrNull()
                _isLoggedIn.value = true
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Login failed"
            }
            _isLoading.value = false
        }
    }

    fun register(name: String, dob: String, email: String, pass: String, confirmPass: String, adminCode: String) {
        if (name.isEmpty() || dob.isEmpty() || email.isEmpty() || pass.isEmpty() || confirmPass.isEmpty()) {
            _error.value = "Please fill all fields"
            return
        }
        if (pass != confirmPass) {
            _error.value = "Passwords do not match"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = authRepository.register(name, dob, email, pass, adminCode)
            if (result.isSuccess) {
                sessionVerifiedThisRun = true // Mark session as verified
                _userProfile.value = result.getOrNull()
                _isLoggedIn.value = true
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Registration failed"
            }
            _isLoading.value = false
        }
    }

    fun logout() {
        authRepository.logout()
        sessionVerifiedThisRun = false
        _userProfile.value = null
        _isLoggedIn.value = false
    }
}