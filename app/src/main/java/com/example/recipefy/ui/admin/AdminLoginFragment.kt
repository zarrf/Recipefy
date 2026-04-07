package com.example.recipefy.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.recipefy.MainActivity
import com.example.recipefy.databinding.FragmentAdminLoginBinding
import com.example.recipefy.ui.auth.AuthViewModel
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AdminLoginFragment : Fragment() {

    private var _binding: FragmentAdminLoginBinding? = null
    private val binding get() = _binding!!

    @Inject lateinit var auth: FirebaseAuth
    @Inject lateinit var firestore: FirebaseFirestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnLogin.setOnClickListener {
            val password = binding.etPassword.text.toString()
            val currentUser = auth.currentUser

            if (currentUser == null) {
                Snackbar.make(view, "Please login to your account first", Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // Secure Admin Check: 
            // 1. Check if password matches 'password123' (Basic layer)
            // 2. Check if the user's UID exists in the 'admins' collection in Firestore (Secure layer)
            if (password == "password123") {
                binding.btnLogin.isEnabled = false
                firestore.collection("admins").document(currentUser.uid).get()
                    .addOnSuccessListener { document ->
                        if (document.exists()) {
                            (activity as? MainActivity)?.loadFragment(AdminFragment())
                        } else {
                            Snackbar.make(view, "Access Denied: You are not authorized as an admin", Snackbar.LENGTH_LONG).show()
                            binding.btnLogin.isEnabled = true
                        }
                    }
                    .addOnFailureListener {
                        Snackbar.make(view, "Error verifying admin status", Snackbar.LENGTH_SHORT).show()
                        binding.btnLogin.isEnabled = true
                    }
            } else {
                Snackbar.make(view, "Incorrect admin password", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}