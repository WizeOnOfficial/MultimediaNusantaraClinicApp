package org.umn.multimedianusantaraclinic.data

import android.content.Context

object SessionManager {
    private const val PREF_NAME = "umn_clinic_session"
    private const val KEY_EMAIL = "logged_in_email"

    fun saveLoggedInEmail(context: Context, email: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_EMAIL, email)
            .apply()
    }

    fun getLoggedInEmail(context: Context): String {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_EMAIL, "admin@gmail.com") ?: "admin@gmail.com"
    }

    fun clearSession(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}
