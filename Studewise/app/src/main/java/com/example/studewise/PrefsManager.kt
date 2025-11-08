package com.example.studewise

import android.content.Context
import android.content.SharedPreferences


class PrefsManager(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("StudyWisePrefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_LANGUAGE = "user_language"
        private const val KEY_USER_POINTS = "user_points"
    }

    fun saveUser(user: User) {
        with(sharedPreferences.edit()) {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putInt(KEY_USER_ID, user.id)
            putString(KEY_USER_EMAIL, user.email)
            putString(KEY_USER_NAME, user.displayName)
            putString(KEY_USER_LANGUAGE, user.language)
            putInt(KEY_USER_POINTS, user.points)
            apply()
        }
    }

    fun getCurrentUser(): User? {
        return if (sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)) {
            User(
                id = sharedPreferences.getInt(KEY_USER_ID, 0),
                email = sharedPreferences.getString(KEY_USER_EMAIL, "") ?: "",
                displayName = sharedPreferences.getString(KEY_USER_NAME, "") ?: "",
                language = sharedPreferences.getString(KEY_USER_LANGUAGE, "en") ?: "en",
                points = sharedPreferences.getInt(KEY_USER_POINTS, 0)
            )
        } else {
            null
        }
    }

    fun updateLanguage(language: String) {
        sharedPreferences.edit().putString(KEY_USER_LANGUAGE, language).apply()
    }

    fun updatePoints(points: Int) {
        sharedPreferences.edit().putInt(KEY_USER_POINTS, points).apply()
    }

    fun logout() {
        sharedPreferences.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)
    }
}