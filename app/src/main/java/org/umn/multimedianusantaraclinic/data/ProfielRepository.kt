package org.umn.multimedianusantaraclinic.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.IconButton

@Serializable
internal data class ProfileSetupUpdate(
    @SerialName("user_type") val userType: String?,
    val major: String?,
    val batch: String?,
    val nim: String?,
    @SerialName("birth_date") val birthDate: String?,
    @SerialName("health_conditions") val healthConditions: List<String>,
    val allergies: List<String>,
    @SerialName("emergency_contact") val emergencyContact: String,
    @SerialName("setup_completed") val setupCompleted: Boolean = true
)

class ProfileRepository(private val client: SupabaseClient = SupabaseProvider.client) {

    suspend fun saveSetup(data: SetupData) {
        // Throws if nobody is signed in, so the draft is kept for the next login
        val userId = client.auth.currentUserOrNull()?.id ?: error("Not signed in yet")
        val isStudent = data.userType == UserType.STUDENT

        client.from("profiles").update(
            ProfileSetupUpdate(
                userType = data.userType,
                major = data.major.takeIf { isStudent && it.isNotBlank() },
                batch = data.batch.takeIf { isStudent && it.isNotBlank() },
                nim = data.nim.takeIf { isStudent && it.isNotBlank() },
                birthDate = data.birthDate.takeIf { it.isNotBlank() },
                healthConditions = data.healthConditions,
                allergies = data.allergies,
                emergencyContact = data.emergencyContact
            )
        ) {
            filter { eq("id", userId) }
        }
    }
}