package org.umn.multimedianusantaraclinic.ui.screen.auth

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.io.IOException
import org.umn.multimedianusantaraclinic.data.local.auth.AuthDao
import org.umn.multimedianusantaraclinic.data.repository.AuthRepository
import java.nio.channels.UnresolvedAddressException
import javax.inject.Inject


@HiltViewModel
class AccountSetupVM @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val authRepository: AuthRepository,
    private val authDao: AuthDao
) : ViewModel() {

    private val initialEmail: String = savedStateHandle.get<String>("email").orEmpty()

    private val _uiState = MutableStateFlow(AccountSetupUIState(email = initialEmail))
    val uiState: StateFlow<AccountSetupUIState> = _uiState.asStateFlow()

    init {
        observeCatalogs()
        viewModelScope.launch {
            authRepository.refreshReferenceCatalogs()
        }
    }

    private fun observeCatalogs() {
        viewModelScope.launch {
            authDao.observeMajors().collect { majors ->
                if (majors.isNotEmpty()) {
                    _uiState.update { it.copy(availableMajors = majors.map { m -> m.name }) }
                }
            }
        }
        viewModelScope.launch {
            authDao.observeAllergies().collect { allergies ->
                if (allergies.isNotEmpty()) {
                    _uiState.update { it.copy(availableAllergies = allergies.map { a -> a.name }) }
                }
            }
        }
        viewModelScope.launch {
            authDao.observeHealthConditions().collect { conditions ->
                if (conditions.isNotEmpty()) {
                    _uiState.update { it.copy(availableConditions = conditions.map { c -> c.name }) }
                }
            }
        }
    }

    fun onBackPressed() {
        val state = _uiState.value
        when {
            state.isSubmitting || state.showExitDialog -> Unit
            state.step > 1 -> previousStep()
            else -> _uiState.update { it.copy(showExitDialog = true) }
        }
    }

    fun dismissExitDialog() {
        _uiState.update { it.copy(showExitDialog = false) }
    }

    fun cancelSetupAndSignOut() {
        viewModelScope.launch {
            runCatching { authRepository.signOut() }
        }
    }
    fun confirmExitToSignIn() {
        viewModelScope.launch {
            _uiState.update { it.copy(showExitDialog = false, isSubmitting = true) }
            try {
                authRepository.signOut()
                _uiState.update { it.copy(isSignedOut = true) }
            } finally {
                _uiState.update { it.copy(isSubmitting = false) }
            }
        }
    }

    fun consumeSignOutNavigation() {
        _uiState.update { it.copy(isSignedOut = false) }
    }

    fun selectRole(role: String) {
        _uiState.update { it.copy(role = role, step = 2, errorMessage = null) }
    }

    fun onNameChanged(value: String) {
        _uiState.update { it.copy(name = value, nameError = null) }
    }

    fun onMajorChanged(value: String) {
        _uiState.update { it.copy(major = value, majorError = null) }
    }

    fun onBatchYearChanged(value: String) {
        _uiState.update { it.copy(batchYear = value, batchYearError = null) }
    }

    fun onNimChanged(value: String) {
        if (value.all { it.isDigit() } && value.length <= 11) {
            _uiState.update {
                it.copy(
                    nim = value,
                    nimError = if (value.isNotEmpty() && value.length != 11) {
                        "NIM must be exactly 11 numeric characters"
                    } else null
                )
            }
        }
    }

    fun onBirthDateSelected(millis: Long) {
        _uiState.update { it.copy(birthDateMillis = millis, birthDateError = null) }
    }

    fun onConditionSearchChanged(query: String) {
        _uiState.update { it.copy(conditionSearch = query) }
    }

    fun addCondition(condition: String) {
        _uiState.update { state ->
            if (condition in state.selectedConditions) state
            else state.copy(
                selectedConditions = state.selectedConditions + condition,
                conditionSearch = ""
            )
        }
    }

    fun removeCondition(condition: String) {
        _uiState.update { state ->
            state.copy(selectedConditions = state.selectedConditions - condition)
        }
    }

    fun onAllergySearchChanged(query: String) {
        _uiState.update { it.copy(allergySearch = query) }
    }

    fun addAllergy(allergy: String) {
        _uiState.update { state ->
            if (allergy in state.selectedAllergies) state
            else state.copy(
                selectedAllergies = state.selectedAllergies + allergy,
                allergySearch = ""
            )
        }
    }

    fun removeAllergy(allergy: String) {
        _uiState.update { state ->
            state.copy(selectedAllergies = state.selectedAllergies - allergy)
        }
    }

    fun onPhoneChanged(value: String) {
        if (value.all { c -> c.isDigit() || c == ' ' || c == '-' || c == '+' }) {
            _uiState.update { it.copy(phone = value, phoneError = null) }
        }
    }

    fun previousStep() {
        _uiState.update { state ->
            if (state.step > 1) state.copy(step = state.step - 1, errorMessage = null) else state
        }
    }

    fun nextStep() {
        val state = _uiState.value
        when (state.logicalStep) {
            2 -> {
                if (state.name.isBlank()) {
                    _uiState.update { it.copy(nameError = "Full name is required") }
                    return
                }
            }
            3 -> {
                val matchedMajor = state.availableMajors.firstOrNull {
                    it.equals(state.major.trim(), ignoreCase = true)
                }
                if (matchedMajor == null) {
                    _uiState.update { it.copy(majorError = "Please select a valid major from the list") }
                    return
                }
                _uiState.update { it.copy(major = matchedMajor) }
            }
            4 -> {
                if (state.batchYear.toIntOrNull() == null) {
                    _uiState.update { it.copy(batchYearError = "Please select your batch year") }
                    return
                }
            }
            5 -> {
                if (state.nim.length != 11) {
                    _uiState.update { it.copy(nimError = "NIM must be exactly 11 numeric characters") }
                    return
                }
            }
            6 -> {
                if (state.birthDateMillis == null) {
                    _uiState.update { it.copy(birthDateError = "Please select your birth date") }
                    return
                }
            }
        }
        _uiState.update { it.copy(step = it.step + 1, errorMessage = null) }
    }

    fun submitAccountSetup(fallbackEmail: String = "") {
        val state = _uiState.value
        if (state.phone.isBlank()) {
            _uiState.update { it.copy(phoneError = "Emergency contact is required") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            try {
                authRepository.completeAccountSetup(
                    fallbackEmail = state.email.ifBlank { fallbackEmail },
                    role = state.role.ifBlank { "Student" },
                    name = state.name,
                    phone = state.phone,
                    birthDateMillis = state.birthDateMillis ?: 0L,
                    major = state.major,
                    batchYear = state.batchYear.toIntOrNull(),
                    nim = state.nim,
                    selectedConditions = state.selectedConditions,
                    selectedAllergies = state.selectedAllergies
                )
                _uiState.update { it.copy(isSetupComplete = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("AccountSetupVM", "Setup failed: ${e::class.simpleName}")
                val readableError = when {
                    e is IOException ||
                            e.cause is IOException ||
                            e is HttpRequestException ||
                            e is UnresolvedAddressException ->
                        "No internet connection. Please connect to the internet to complete registration."

                    e is RestException &&
                            e.message?.contains("User already registered", ignoreCase = true) == true ->
                        "This email is already registered. Please return to Sign In."

                    else -> "Failed to save profile. Please try again."
                }
                _uiState.update { it.copy(errorMessage = readableError) }
            }
        }
    }

    fun consumeNavigation() {
        _uiState.update { it.copy(isSetupComplete = false) }
    }
}