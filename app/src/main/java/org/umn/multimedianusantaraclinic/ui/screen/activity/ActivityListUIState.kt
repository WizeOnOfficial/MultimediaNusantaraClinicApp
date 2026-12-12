package org.umn.multimedianusantaraclinic.ui.screen.activity

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import org.umn.multimedianusantaraclinic.data.components.ActivityStatus

data class ActivityItemData(
    val id: String,
    val title: String,
    val category: ActivityCategoryTab,
    val subCategory: String,
    val description: String,
    val status: ActivityStatus,
    val statusBgColor: Color,
    val lastUpdated: String,
    val icon: ImageVector,
    val iconBgColor: Color,
    val iconTint: Color
)

data class ActivityListUIState(
    val selectedTab: ActivityCategoryTab = ActivityCategoryTab.ALL,
    val searchQuery: String = "",
    val activities: List<ActivityItemData> = emptyList(),
    val isRefreshing: Boolean = false,
    val onEvent: (ActivityListEvent) -> Unit = {}
) {
    val filteredActivities: List<ActivityItemData>
        get() {
            val byTab = if (selectedTab == ActivityCategoryTab.ALL) {
                activities
            } else {
                activities.filter { it.category == selectedTab }
            }
            return if (searchQuery.isBlank()) {
                byTab
            } else {
                byTab.filter {
                    it.title.contains(searchQuery, ignoreCase = true) ||
                            it.description.contains(searchQuery, ignoreCase = true) ||
                            it.id.contains(searchQuery, ignoreCase = true)
                }
            }
        }
}