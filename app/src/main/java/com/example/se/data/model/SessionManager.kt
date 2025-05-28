package com.example.se.data.model

import android.content.Context
import android.content.SharedPreferences

/**
 * Kelas untuk mengelola sesi pengguna menggunakan SharedPreferences
 */
class SessionManager(context: Context) {
    private val preferences: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val editor: SharedPreferences.Editor = preferences.edit()

    companion object {
        private const val PREF_NAME = "UserSession"
        private const val KEY_IS_LOGGED_IN = "isLoggedIn"
        private const val KEY_USER_ID = "userId"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
    }

    /**
     * Membuat sesi login baru
     */
    fun createLoginSession(userId: Int, username: String, email: String) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        editor.putInt(KEY_USER_ID, userId)
        editor.putString(KEY_USERNAME, username)
        editor.putString(KEY_EMAIL, email)
        editor.apply()
    }

    /**
     * Mendapatkan detail pengguna yang sedang login
     */
    fun getUserDetails(): HashMap<String, String> {
        val user = HashMap<String, String>()
        user["userId"] = preferences.getInt(KEY_USER_ID, -1).toString()
        user["username"] = preferences.getString(KEY_USERNAME, "") ?: ""
        user["email"] = preferences.getString(KEY_EMAIL, "") ?: ""
        return user
    }

    /**
     * Memeriksa status login pengguna
     */
    fun isLoggedIn(): Boolean {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    /**
     * Menghapus sesi login pengguna
     */
    fun logoutUser() {
        editor.clear()
        editor.apply()
    }
}