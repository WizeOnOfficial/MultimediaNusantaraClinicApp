package org.umn.multimedianusantaraclinic.data
//
//import androidx.compose.runtime.mutableStateListOf
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.automirrored.filled.Accessible
//import androidx.compose.material.icons.filled.HomeRepairService
//import androidx.compose.material.icons.filled.Medication
//import androidx.compose.ui.graphics.Color
//import org.umn.multimedianusantaraclinic.data.components.ActivityStatus
//import org.umn.multimedianusantaraclinic.ui.screen.ActivityDetailData
//import org.umn.multimedianusantaraclinic.ui.screen.activity.ActivityCategoryTab
//import org.umn.multimedianusantaraclinic.ui.screen.activity.ActivityItemData
//
//val initialSampleActivities = listOf(
//    ActivityItemData(
//        id = "ID-1234-5678",
//        title = "Wheelchair Request",
//        category = ActivityCategoryTab.SERVICES,
//        subCategory = "Wheelchair Service",
//        description = "A staff is on their way with the wheelchair!",
//        status = ActivityStatus.ONGOING,
//        statusBgColor = Color(0xFFE8F5E9),
//        lastUpdated = "14:00",
//        icon = Icons.AutoMirrored.Filled.Accessible,
//        iconBgColor = Color(0xFFC6EBBE),
//        iconTint = Color(0xFF338111)
//    ),
//    ActivityItemData(
//        id = "ID-5678-1234",
//        title = "Medicine Request",
//        category = ActivityCategoryTab.REQUESTS,
//        subCategory = "Medicine Request",
//        description = "Procold Flu & Batuk And Methylprednisolone package prepared by pharmacy desk",
//        status = ActivityStatus.COMPLETED,
//        statusBgColor = Color(0xFFE1F5FE),
//        lastUpdated = "12:30",
//        icon = Icons.Default.Medication,
//        iconBgColor = Color(0xFFE8F5E9),
//        iconTint = Color(0xFF338111)
//    ),
//    ActivityItemData(
//        id = "ID-4321-5678",
//        title = "Clinic Tools Request",
//        category = ActivityCategoryTab.REQUESTS,
//        subCategory = "Clinic Tools Request",
//        description = "First aid kit and BP monitor dispatched to Building C Room 308",
//        status = ActivityStatus.ONGOING,
//        statusBgColor = Color(0xFFE8F5E9),
//        lastUpdated = "11:15",
//        icon = Icons.Default.HomeRepairService,
//        iconBgColor = Color(0xFFE0F7FA),
//        iconTint = Color(0xFF1B9AAA)
//    )
//)
//
//object ActivityRepository {
//    val activities = mutableStateListOf<ActivityItemData>().apply {
//        addAll(initialSampleActivities)
//    }
//
//    val detailMap = mutableMapOf<String, ActivityDetailData>().apply {
//        putAll(mockActivityDetailMap)
//    }
//
//    fun addRequest(item: ActivityItemData, detail: ActivityDetailData) {
//        activities.add(0, item)
//        detailMap[item.id] = detail
//    }
//}
//
//val sampleActivities get() = ActivityRepository.activities
//// mockActivityDetailMap is defined in ActivityDetailData.kt as a mutable map or normal map, let's export detailMap or update mockActivityDetailMap
