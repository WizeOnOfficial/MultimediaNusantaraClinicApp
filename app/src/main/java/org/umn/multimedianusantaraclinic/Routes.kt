package org.umn.multimedianusantaraclinic

sealed class Screen(val route: String, val title: String) {
    object Introduction : Screen("introduction", "Introduction")
    object Dashboard : Screen("dashboard", "Dashboard")
    object SignIn : Screen("signin", "Sign In")
    object SignUp : Screen("signup", "Sign Up")
    object Profile : Screen("profile", "Profile")
    object Settings : Screen("settings", "Settings")
    object AccountSetup : Screen("account_setup/{email}", "Account Setup") {
        fun createRoute(email: String) = "account_setup/$email"
    }
    object Hotline : Screen("hotline", "Hotline")

    object ActivityList : Screen("activity", "Activity")

    object ActivityDetail : Screen("activity_detail/{activityId}", "Activity Detail") {
        fun createRoute(activityId: String) = "activity_detail/$activityId"
    }

    object WheelchairAssistance : Screen("wheelchair_assistance", "Wheelchair Assistance")
    object ReportMisconduct : Screen("report_misconduct", "Report Misconduct")
    object LeaveOfAbsence : Screen("leave_of_absence", "Leave of Absence")
    object MedicalAppointment : Screen("medical_appointment", "Medical Appointment")
    object MedicToolCatalog : Screen("medic_tool_catalog", "Medic Tool Catalog")
    object MedicToolCheckout : Screen("medic_tool_checkout/{toolId}", "Medic Tool Checkout") {
        fun createRoute(toolId: Int) = "medic_tool_checkout/$toolId"
    }
    object MedicalServiceRequest : Screen("medical_service_request", "Medical Service Request")

    object HighlightDetail : Screen("highlight_detail/{highlightId}", "Highlight Detail") {
        fun createRoute(highlightId: String) = "highlight_detail/$highlightId"
    }
    object MedicineCatalog : Screen("medicine_catalog", "Request Medicine")
    object MedicineDetails : Screen("medicine_detail/{medicineId}", "Medicine Detail") {
        fun createRoute(medicineId: Int) = "medicine_detail/$medicineId"
    }
    object ShoppingCart : Screen("shopping_cart", "Shopping Cart")
    object AccountManagement : Screen("account_management_admin", "Account Management")
    object AccountDetail : Screen("account_detail/{userId}", "Account Detail") {
        fun createRoute(userId: String) = "account_detail/$userId"
    }
}

sealed class Graph(val route: String) {
    object Root : Graph("root_graph")
    object Auth : Graph("auth_graph")
    object Home : Graph("home_graph")
    object Services : Graph("services_graph")
    object Medicine : Graph("medicine_graph")
}