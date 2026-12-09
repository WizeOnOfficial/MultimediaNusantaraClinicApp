package org.umn.multimedianusantaraclinic.ui.screen.activity

import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Instant

//data class ActivityDetailUiModel(
//    val id: Int,
//    val type: String,
//    val status: String,
//    val formattedDate: String, // e.g., "05 Dec 2026"
//    val formattedTime: String  // e.g., "11:08 WIB"
//)
//
//fun ActivityDetailEntity.toUiModel(): ActivityDetailUiModel {
//    val zonedDateTime = Instant.ofEpochMilli(activityDateMillis)
//        .atZone(ZoneId.systemDefault())
//
//    val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.getDefault())
//    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
//
//    return ActivityDetailUiModel(
//        id = activityId,
//        type = activityType,
//        status = activityStatus,
//        formattedDate = zonedDateTime.format(dateFormatter),
//        formattedTime = zonedDateTime.format(timeFormatter)
//    )
//}
//
//data class ActivityDetailsUiState(
//    val isLoading: Boolean = false,
//    val activities: List<ActivityDetailUiModel> = emptyList(),
//    val selectedFilter: String? = null,
//    val errorMessage: String? = null
//)