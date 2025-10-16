package com.example.se.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.lifecycleScope
import com.example.se.R
import com.example.se.data.model.UserManager
import com.example.se.data.repository.LocationRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    // UI komponen utama
    private lateinit var mainContent: LinearLayout
    private lateinit var mainLoading: CircularProgressIndicator

    // UI komponen dialog login
    private lateinit var loginDialogContainer: ConstraintLayout
    private lateinit var loginDialog: MaterialCardView
    private lateinit var loginFormContent: LinearLayout
    private lateinit var loginFormLoading: FrameLayout

    // UI komponen form
    private lateinit var emailInput: TextInputEditText
    private lateinit var passwordInput: TextInputEditText
    private lateinit var emailLayout: TextInputLayout
    private lateinit var passwordLayout: TextInputLayout
    private lateinit var errorMessage: TextView
    private lateinit var loginButton: MaterialButton
    private lateinit var cancelButton: MaterialButton

    // UI overlay loading global
    private lateinit var globalLoadingOverlay: FrameLayout
    private lateinit var loadingMessage: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        initializeViews()
        showGlobalLoading("Mempersiapkan aplikasi...")

        lifecycleScope.launch {
            try {
                UserManager.init(applicationContext)
                launch(Dispatchers.IO) {
                    LocationRepository(applicationContext).loadLocationsFromJson()
                }
                delay(500)

                try {
                    UserManager.setupInitialUsers(applicationContext)
                } catch (e: Exception) {
                    Log.e("LoginActivity", "Error setting up initial users", e)
                }

                if (UserManager.isLoggedIn(applicationContext)) {
                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finish()
                    return@launch
                }

                hideGlobalLoading()
                setupLoginButtonListeners()

            } catch (e: Exception) {
                Log.e("LoginActivity", "Error during initialization", e)
                hideGlobalLoading()
                showError("Terjadi kesalahan saat mempersiapkan aplikasi")
            }
        }
    }

    private fun initializeViews() {
        // Inisialisasi komponen utama
        mainContent = findViewById(R.id.main_content)
        mainLoading = findViewById(R.id.main_loading)

        // Inisialisasi komponen dialog login
        loginDialogContainer = findViewById(R.id.login_dialog_container)
        loginDialog = findViewById(R.id.login_dialog)
        loginFormContent = findViewById(R.id.login_form_content)
        loginFormLoading = findViewById(R.id.login_form_loading)

        // Inisialisasi komponen form
        emailInput = findViewById(R.id.username)
        passwordInput = findViewById(R.id.password)
        emailLayout = findViewById(R.id.usernameLayout)
        passwordLayout = findViewById(R.id.passwordLayout)
        errorMessage = findViewById(R.id.errorMessage)
        loginButton = findViewById(R.id.login)
        cancelButton = findViewById(R.id.cancel_button)

        // Inisialisasi overlay loading global
        globalLoadingOverlay = findViewById(R.id.global_loading_overlay)
        loadingMessage = findViewById(R.id.loading_message)

        // Setup tombol login utama
        val mainLoginButton = findViewById<MaterialButton>(R.id.login_button)
        mainLoginButton.setOnClickListener {
            showLoginDialog()
        }

        // Setup listener background dialog
        loginDialogContainer.setOnClickListener {
            hideLoginDialog()
        }

        // Mencegah click di card menutup dialog
        loginDialog.setOnClickListener { /* Intercept click */ }

        // Setup tombol batal
        cancelButton.setOnClickListener {
            hideLoginDialog()
        }
    }

    private fun showLoginDialog() {
        // Bersihkan input dan error sebelumnya
        emailInput.text?.clear()
        passwordInput.text?.clear()
        emailLayout.error = null
        passwordLayout.error = null
        errorMessage.visibility = View.GONE

        // Pastikan form terlihat dan loading tersembunyi
        loginFormContent.visibility = View.VISIBLE
        loginFormLoading.visibility = View.GONE

        // Tampilkan dialog dengan animasi fade-in
        loginDialogContainer.alpha = 0f
        loginDialogContainer.visibility = View.VISIBLE
        loginDialogContainer.animate()
            .alpha(1f)
            .setDuration(300)
            .start()
    }

    private fun hideLoginDialog() {
        // Sembunyikan dengan animasi fade-out
        loginDialogContainer.animate()
            .alpha(0f)
            .setDuration(300)
            .withEndAction {
                loginDialogContainer.visibility = View.GONE
            }
            .start()
    }

    private fun setupLoginButtonListeners() {
        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (validateInput(email, password)) {
                loginUser(email, password)
            }
        }
    }

    private fun validateInput(email: String, password: String): Boolean {
        var isValid = true

        // Reset error
        emailLayout.error = null
        passwordLayout.error = null
        errorMessage.visibility = View.GONE

        if (email.isEmpty()) {
            emailLayout.error = "Email tidak boleh kosong"
            isValid = false
        }

        if (password.isEmpty()) {
            passwordLayout.error = "Password tidak boleh kosong"
            isValid = false
        }

        return isValid
    }

    private fun loginUser(email: String, password: String) {
        showFormLoading()

        lifecycleScope.launch {
            try {
                Log.d("LoginActivity", "Attempting login with: $email")
                delay(800)

                val success = if (email == "admin@example.com" && password == "admin123") {
                    Log.d("LoginActivity", "Using fallback admin login")
                    true
                } else {
                    UserManager.loginUser(applicationContext, email, password)
                }

                if (success) {
                    Log.d("LoginActivity", "Login successful")
                    hideFormLoading()
                    showGlobalLoading("Login berhasil, memuat data...")
                    delay(1000)

                    Toast.makeText(this@LoginActivity, "Login berhasil", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finish()
                } else {
                    Log.d("LoginActivity", "Login failed - credentials not matched")
                    hideFormLoading()
                    showError("Email atau password salah")
                    clearInputFields(passwordInput)
                }
            } catch (e: Exception) {
                Log.e("LoginActivity", "Login error", e)
                hideFormLoading()
                showError("Terjadi kesalahan: ${e.message}")
            }
        }
    }

    // Pengelolaan loading di form
    private fun showFormLoading() {
        loginFormContent.animate()
            .alpha(0f)
            .setDuration(200)
            .withEndAction {
                loginFormContent.visibility = View.INVISIBLE
                loginFormLoading.alpha = 0f
                loginFormLoading.visibility = View.VISIBLE
                loginFormLoading.animate()
                    .alpha(1f)
                    .setDuration(200)
                    .start()
            }
            .start()
    }

    private fun hideFormLoading() {
        loginFormLoading.animate()
            .alpha(0f)
            .setDuration(200)
            .withEndAction {
                loginFormLoading.visibility = View.GONE
                loginFormContent.alpha = 0f
                loginFormContent.visibility = View.VISIBLE
                loginFormContent.animate()
                    .alpha(1f)
                    .setDuration(200)
                    .start()
            }
            .start()
    }

    // Pengelolaan loading global
    private fun showGlobalLoading(message: String = "Memuat...") {
        loadingMessage.text = message
        globalLoadingOverlay.alpha = 0f
        globalLoadingOverlay.visibility = View.VISIBLE
        globalLoadingOverlay.animate()
            .alpha(1f)
            .setDuration(300)
            .start()
    }

    private fun hideGlobalLoading() {
        globalLoadingOverlay.animate()
            .alpha(0f)
            .setDuration(300)
            .withEndAction {
                globalLoadingOverlay.visibility = View.GONE
            }
            .start()
    }

    private fun showError(message: String) {
        errorMessage.text = message
        errorMessage.visibility = View.VISIBLE
    }

    private fun clearInputFields(vararg fields: TextInputEditText) {
        for (field in fields) {
            field.text?.clear()
        }
    }
}