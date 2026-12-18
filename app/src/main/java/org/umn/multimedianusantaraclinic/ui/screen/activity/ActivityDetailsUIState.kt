package org.umn.multimedianusantaraclinic.ui.screen.activity

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import org.umn.multimedianusantaraclinic.data.components.ActivityStatus
import org.umn.multimedianusantaraclinic.data.components.ActivityType
import org.umn.multimedianusantaraclinic.ui.component.activity.ProgressStep
import org.umn.multimedianusantaraclinic.ui.screen.ActivityDetailContent


data class ActivityDetailData(
    val requestId: String,
    val title: String,
    val date: String,
    val status: ActivityStatus,
    @DrawableRes val bannerResId: Int,
    val bannerDescription: String,
    val bannerBgColor: Color,
    val profileTitle: String,
    val profileName: String,
    val profileId: String,
    @DrawableRes val profileResId: Int,
    val detailContent: ActivityDetailContent,
    val progressSteps: List<ProgressStep>,
    val attachmentUrl: String? = null,
    val attachmentName: String? = null
)

sealed interface ActivityDetailsEvent {
    data object CancelRequestClicked : ActivityDetailsEvent
    data object DismissCancelDialog : ActivityDetailsEvent
    data object ConfirmCancelRequest : ActivityDetailsEvent
    data object AdminAcceptClicked : ActivityDetailsEvent
    data class AdminRejectConfirmed(val reason: String) : ActivityDetailsEvent
    data class AdminAssignStaff(val staffName: String, val staffAvatarUri: String? = null) : ActivityDetailsEvent
    data object AdminCompleteClicked : ActivityDetailsEvent
}

data class ActivityDetailsUIState(
    val detailData: ActivityDetailData? = null,
    val activityType: ActivityType? = null,
    val isAdmin: Boolean = false,
    val staffList: List<Pair<String, String>> = emptyList(),
    val rejectionReason: String? = null,
    val canCancel: Boolean = false,
    val showCancelConfirmDialog: Boolean = false,
    val isCancelling: Boolean = false,
    val isUpdating: Boolean = false,
    val errorMessage: String? = null,
    val onEvent: (ActivityDetailsEvent) -> Unit = {}
)