package org.umn.multimedianusantaraclinic.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

object UserType {
    const val STUDENT = "student"
    const val STAFF = "staff"
}

@Serializable
data class SetupData(
    val userType: String? = null,
    val major: String = "",
    val batch: String = "",
    val nim: String = "",
    val birthDate: String = "",              // ISO format: yyyy-MM-dd
    val healthConditions: List<String> = emptyList(),
    val allergies: List<String> = emptyList(),
    val emergencyContact: String = ""
)

/** Keeps the setup answers on the device until the account exists. */
object SetupStorage {
    private lateinit var prefs: SharedPreferences
    private val json = Json { ignoreUnknownKeys = true }

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences("setup_prefs", Context.MODE_PRIVATE)
    }

    /** True once the setup flow has been finished on this device. */
    fun isSetupDone() = prefs.getBoolean("done", false)

    fun saveDraft(data: SetupData) {
        prefs.edit()
            .putString("draft", json.encodeToString(SetupData.serializer(), data))
            .putBoolean("done", true)
            .apply()
    }

    fun load(): SetupData? = prefs.getString("draft", null)?.let {
        runCatching { json.decodeFromString(SetupData.serializer(), it) }.getOrNull()
    }

    fun clearDraft() = prefs.edit().remove("draft").apply()
}