package org.umn.multimedianusantaraclinic.data.local.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    @SerialName("user_id") val userId: Int? = null,
    @SerialName("auth_id") val authId: String,
    val role: String = "Student",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    @SerialName("birth_date") val birthDate: String = "2000-01-01",
    @SerialName("avatar_url") val avatarUrl: String? = null
)

@Serializable
data class StudentInfoDto(
    @SerialName("user_id") val userId: Int,
    val nim: String,
    @SerialName("batch_year") val batchYear: Int,
    val major: String
)

@Serializable
data class AllergyLookupDto(
    @SerialName("allergy_id") val allergyId: Int? = null,
    @SerialName("allergy_name") val allergyName: String
)

@Serializable
data class UserAllergyDto(
    @SerialName("user_id") val userId: Int,
    @SerialName("allergy_id") val allergyId: Int
)

@Serializable
data class ConditionLookupDto(
    @SerialName("health_condition_id") val conditionId: Int? = null,
    @SerialName("health_condition_name") val conditionName: String
)

@Serializable
data class UserConditionDto(
    @SerialName("user_id") val userId: Int,
    @SerialName("health_condition_id") val conditionId: Int
)