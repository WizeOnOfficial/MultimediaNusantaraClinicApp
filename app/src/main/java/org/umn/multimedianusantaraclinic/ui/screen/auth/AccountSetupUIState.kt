package org.umn.multimedianusantaraclinic.ui.screen.auth

import android.net.Uri
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AccountSetupUIState(
    // Wizard step state
    val step: Int = 1,

    // 1. public.users / Auth entity fields
    val email: String = "",
    val role: String = "", // "Student" or "Staff"
    val name: String = "",
    val phone: String = "", // Emergency / primary contact number
    val birthDateMillis: Long? = null,

    // 2. public.student_info / StudentInfo entity fields
    val nim: String = "",
    val batchYear: String = "",
    val major: String = "",

    // 3. Master catalog options (from Room + Supabase) & user selections
    val availableMajors: List<String> = DEFAULT_MAJORS,
    val availableBatches: List<String> = listOf("2021", "2022", "2023", "2024", "2025", "2026"),

    val allergySearch: String = "",
    val selectedAllergies: List<String> = emptyList(),
    val availableAllergies: List<String> = DEFAULT_ALLERGIES,

    val conditionSearch: String = "",
    val selectedConditions: List<String> = emptyList(),
    val availableConditions: List<String> = DEFAULT_CONDITIONS,

    // 4. Field-level validation errors
    val nameError: String? = null,
    val majorError: String? = null,
    val batchYearError: String? = null,
    val nimError: String? = null,
    val birthDateError: String? = null,
    val phoneError: String? = null,

    // 5. Async operation flags
    val showExitDialog: Boolean = false,
    val isSubmitting: Boolean = false,
    val isSetupComplete: Boolean = false,
    val isSignedOut: Boolean = false,
    val errorMessage: String? = null
) {
    val isStudent: Boolean
        get() = !role.equals("Staff", ignoreCase = true)

    val totalSteps: Int
        get() = if (role == "Staff") 6 else 9

    val logicalStep: Int
        get() = if (role == "Staff") {
            when (step) {
                1 -> 1 // Role
                2 -> 2 // Full Name
                3 -> 6 // Birth Date
                4 -> 7 // Body Conditions
                5 -> 8 // Allergies
                6 -> 9 // Emergency Contact
                else -> 1
            }
        } else {
            step
        }

    val formattedBirthDate: String
        get() = birthDateMillis?.let {
            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it))
        }.orEmpty()

    companion object {
        val DEFAULT_MAJORS = listOf(
            "Informatics (S1)",
            "Information Systems (S1)",
            "Computer Engineering (S1)",
            "Electrical Engineering (S1)",
            "Engineering Physics (S1)",
            "Artificial Intelligence (S1)",
            "Management (S1)",
            "Accounting (S1)",
            "Strategic Communication (S1)",
            "Journalism (S1)",
            "Distance Learning Communication Science (S1)",
            "Visual Communication Design (S1)",
            "Architecture (S1)",
            "Film & Animation (S1)",
            "Professional Architecture Program",
            "Master of Technology Management (S2)",
            "Master of Communication Science (S2)",
            "Doctor of Technology Management (S3)",
            "Hospitality (D3)"
        )

        val DEFAULT_CONDITIONS = listOf(
            "Diabetes", "Prediabetes", "Hypertension", "Hypotension", "Cholesterol",
            "Heart Disease", "Arrhythmia", "Stroke History", "Thyroid Disorder",
            "Asthma", "Allergic Rhinitis", "Sinusitis", "Bronchitis", "COPD", "Sleep Apnea",
            "Gastritis", "GERD (Acid Reflux)", "IBS (Irritable Bowel Syndrome)",
            "Peptic Ulcer", "Fatty Liver Disease", "Migraine", "Epilepsy", "Vertigo",
            "Insomnia", "Anxiety", "Depression", "Arthritis", "Gout", "Osteoporosis",
            "Back Pain", "Anemia", "Kidney Disease", "Eczema", "Psoriasis"
        )

        val DEFAULT_ALLERGIES = listOf(
            "Peanuts", "Tree Nuts", "Dairy", "Eggs", "Fish", "Shellfish", "Soy",
            "Gluten", "Wheat", "Sesame", "Corn", "Mustard", "Sulfites",
            "Antibiotics", "Penicillin", "Sulfa Drugs", "NSAIDs", "Aspirin",
            "Ibuprofen", "Local Anesthetics", "Contrast Dye", "Latex",
            "Dust", "Dust Mites", "Pollen", "Mold", "Pet Dander",
            "Cockroaches", "Insect Stings", "Bee Venom"
        )
    }
}