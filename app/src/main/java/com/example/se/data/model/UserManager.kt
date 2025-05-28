package com.example.se.data.model

import android.content.Context
import android.util.Log
import com.example.se.data.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray

/**
 * Objek singleton untuk mengelola data pengguna aplikasi
 */
object UserManager {
    private var currentUser: User? = null
    private lateinit var sessionManager: SessionManager
    private lateinit var db: AppDatabase

    /**
     * Inisialisasi UserManager
     */
    fun init(context: Context) {
        sessionManager = SessionManager(context)
        db = AppDatabase.getDatabase(context)

        // Muat data pengguna awal jika diperlukan
        setupInitialUsers(context)

        // Periksa jika pengguna sudah login
        if (sessionManager.isLoggedIn()) {
            val userDetails = sessionManager.getUserDetails()
            val userId = userDetails["userId"]?.toIntOrNull() ?: -1

            // Muat data pengguna dari database
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    currentUser = db.userDao().getUserById(userId)
                } catch (e: Exception) {
                    Log.e("UserManager", "Error loading current user", e)
                }
            }
        }
    }

    fun getCurrentUser(): User? = currentUser

    fun getCurrentUsername(): String {
        return currentUser?.username ?: "Unknown User"
    }

    /**
     * Melakukan proses login
     */
    suspend fun loginUser(context: Context, email: String, password: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val user = db.userDao().getUserByCredentials(email, password)
                if (user != null) {
                    currentUser = user
                    sessionManager = SessionManager(context)
                    sessionManager.createLoginSession(user.id, user.username, user.email)
                    true
                } else {
                    if (email == "admin@example.com" && password == "admin123") {
                        val adminUser = User(
                            id = 999,
                            username = "admin",
                            email = "admin@example.com",
                            password = "admin123"
                        )
                        currentUser = adminUser
                        sessionManager = SessionManager(context)
                        sessionManager.createLoginSession(
                            adminUser.id,
                            adminUser.username, adminUser.email
                        )
                        true
                    } else {
                        false
                    }
                }
            } catch (e: Exception) {
                Log.e("UserManager", "Error during login", e)
                if (email == "admin@example.com" && password == "admin123") {
                    val adminUser = User(
                        id = 999,
                        username = "admin",
                        email = "admin@example.com",
                        password = "admin123"
                    )
                    currentUser = adminUser
                    sessionManager = SessionManager(context)
                    sessionManager.createLoginSession(
                        adminUser.id,
                        adminUser.username, adminUser.email
                    )
                    true
                } else {
                    false
                }
            }
        }
    }

    /**
     * Menyiapkan data pengguna awal dari JSON
     */
    fun setupInitialUsers(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val userDao = AppDatabase.getDatabase(context).userDao()

                // Periksa apakah perlu memuat data pengguna awal
                val userCount = userDao.getUserCount()
                if (userCount == 0) {
                    try {
                        // Muat data pengguna dari JSON di assets
                        val inputStream = context.assets.open("users.json")
                        val size = inputStream.available()
                        val buffer = ByteArray(size)
                        inputStream.read(buffer)
                        inputStream.close()
                        val json = String(buffer, Charsets.UTF_8)

                        // Gunakan JSONArray untuk penanganan error yang lebih baik
                        val jsonArray = JSONArray(json)
                        for (i in 0 until jsonArray.length()) {
                            val jsonUser = jsonArray.getJSONObject(i)

                            // Buat pengguna dengan null check untuk semua field
                            val user = User(
                                id = jsonUser.optInt("id", i + 1),
                                username = jsonUser.optString("username", "user$i"),
                                email = jsonUser.optString("email", "user$i@example.com"),
                                password = jsonUser.optString("password", "password$i")
                            )

                            userDao.insertUser(user)
                        }

                        Log.d("UserManager", "Loaded ${jsonArray.length()} initial users from JSON")

                        // Tambahkan admin default sebagai cadangan
                        val adminUser = User(
                            id = 999,
                            username = "admin",
                            email = "admin@example.com",
                            password = "admin123"
                        )
                        userDao.insertUser(adminUser)
                        Log.d("UserManager", "Added default admin user")

                    } catch (e: Exception) {
                        Log.e("UserManager", "Error loading initial users", e)

                        // Buat pengguna admin sebagai fallback
                        try {
                            val adminUser = User(
                                id = 999,
                                username = "admin",
                                email = "admin@example.com",
                                password = "admin123"
                            )
                            userDao.insertUser(adminUser)
                            Log.d("UserManager", "Added fallback admin user")
                        } catch (e2: Exception) {
                            Log.e("UserManager", "Error creating fallback admin user", e2)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("UserManager", "Error setting up users", e)
            }
        }
    }

    /**
     * Logout pengguna
     */
    fun logout(context: Context) {
        sessionManager = SessionManager(context)
        sessionManager.logoutUser()
        currentUser = null
    }

    /**
     * Memeriksa status login pengguna
     */
    fun isLoggedIn(context: Context): Boolean {
        sessionManager = SessionManager(context)
        return sessionManager.isLoggedIn()
    }
}