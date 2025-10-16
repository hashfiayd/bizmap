package com.example.se.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.se.R
import com.example.se.data.model.UserManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textview.MaterialTextView

class ProfileFragment : Fragment() {
    private lateinit var usernameTextView: MaterialTextView
    private lateinit var nameTextView: MaterialTextView
    private lateinit var logoutButton: MaterialButton

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        initViews(view)
        setupLogoutButton()

        return view
    }

    private fun initViews(view: View) {
        usernameTextView = view.findViewById(R.id.username)
        nameTextView = view.findViewById(R.id.user_name)
        logoutButton = view.findViewById(R.id.login)
    }

    private fun setupLogoutButton() {
        logoutButton.setOnClickListener {
            UserManager.logout(requireContext())
            Toast.makeText(requireContext(), "Successfully logged out", Toast.LENGTH_SHORT).show()
            navigateToLogin()
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        loadUserData()
    }

    private fun loadUserData() {
        val currentUser = UserManager.getCurrentUser()

        if (currentUser != null) {
            usernameTextView.text = currentUser.email
            nameTextView.text = currentUser.username
        } else {
            usernameTextView.text = "Not logged in"
            nameTextView.text = "Guest"
            navigateToLogin()
        }
    }

    companion object {
        @JvmStatic
        fun newInstance() = ProfileFragment()
    }
}