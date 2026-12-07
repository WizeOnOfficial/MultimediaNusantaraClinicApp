package org.umn.multimedianusantaraclinic.ui.screen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import org.umn.multimedianusantaraclinic.data.SetupData
import org.umn.multimedianusantaraclinic.data.SetupStorage
import org.umn.multimedianusantaraclinic.data.UserType

enum class SetupStep { ROLE, MAJOR, BATCH, NIM, BIRTH_DATE, CONDITIONS, ALLERGIES, EMERGENCY }

private val STUDENT_STEPS = SetupStep.entries
private val STAFF_STEPS = listOf(
    SetupStep.ROLE, SetupStep.BIRTH_DATE, SetupStep.CONDITIONS,
    SetupStep.ALLERGIES, SetupStep.EMERGENCY
)

class SetupViewModel : ViewModel() {
    var data by mutableStateOf(SetupData())
        private set
    var stepIndex by mutableIntStateOf(0)
        private set

    val steps: List<SetupStep>
        get() = if (data.userType == UserType.STAFF) STAFF_STEPS else STUDENT_STEPS
    val currentStep: SetupStep
        get() = steps[stepIndex.coerceAtMost(steps.lastIndex)]
    val progress: Float
        get() = (stepIndex + 1f) / steps.size

    fun update(block: SetupData.() -> SetupData) {
        data = data.block()
    }

    fun next(onFinished: () -> Unit) {
        if (stepIndex < steps.lastIndex) {
            stepIndex++
        } else {
            SetupStorage.saveDraft(data)
            onFinished()
        }
    }

    fun back() {
        if (stepIndex > 0) stepIndex--
    }
}