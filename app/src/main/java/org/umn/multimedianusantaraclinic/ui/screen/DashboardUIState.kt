package org.umn.multimedianusantaraclinic.ui.screen

import org.umn.multimedianusantaraclinic.R
import org.umn.multimedianusantaraclinic.Screen

data class DashboardItemData(
    val id: String,
    val title: String,
    val icon: Int,
    val route: String? = null
)

val defaultDashboardItems = listOf(
    DashboardItemData("wheelchair", "Wheelchair Assistance", R.drawable.wheelchair_icon, Screen.WheelchairAssistance.route),
    DashboardItemData("medicine", "Request Medicine", R.drawable.medicine_request_icon, Screen.MedicineCatalog.route),
    DashboardItemData("misconduct", "Report Misconduct", R.drawable.report_misconduct_icon, Screen.ReportMisconduct.route),
    DashboardItemData("appointment", "Medical Checkup", R.drawable.medical_checkup_icon, Screen.MedicalAppointment.route),
    DashboardItemData("absence", "Leave of Absence", R.drawable.class_absence_icon, Screen.LeaveOfAbsence.route),
    DashboardItemData("service", "Medical Service", R.drawable.medical_service_request_icon, Screen.MedicalServiceRequest.route),
    DashboardItemData("tools", "Request Medic Tool", R.drawable.medical_tool_icon, Screen.MedicToolCatalog.route),
    DashboardItemData("all", "View All", R.drawable.viewall, Screen.ActivityList.route)
)

data class DashboardUIState(
    val firstName: String = "Username",
    val avatarUrl: String? = null,
    val isAdmin: Boolean = false,
    val services: List<DashboardItemData> = defaultDashboardItems
)