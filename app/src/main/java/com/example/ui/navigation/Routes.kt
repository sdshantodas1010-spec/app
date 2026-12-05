package com.example.ui.navigation

import kotlinx.serialization.Serializable

sealed interface AppRoute {
    @Serializable data object Home : AppRoute
    @Serializable data object Schedule : AppRoute
    @Serializable data object Bus : AppRoute
    @Serializable data class Academic(val initialTab: String = "syllabus") : AppRoute
    @Serializable data object Board : AppRoute
    @Serializable data object Library : AppRoute
    @Serializable data object CoverMaker : AppRoute
    @Serializable data object DnaCard : AppRoute
    @Serializable data object Funds : AppRoute
    @Serializable data object Teachers : AppRoute
    @Serializable data object Community : AppRoute
    @Serializable data object Gallery : AppRoute
    @Serializable data object Profile : AppRoute
    @Serializable data object Settings : AppRoute
}

enum class AcademicTab(val key: String, val en: String, val bn: String) {
    SYLLABUS("syllabus", "Syllabus", "সিলেবাস"),
    PLANNER("planner", "Planner", "প্ল্যানার"),
    GPA("gpa", "GPA / CGPA", "CGPA হিসাব"),
    CALENDAR("calendar", "Calendar", "ক্যালেন্ডার"),
    PROGRAM("program", "Program", "প্রোগ্রাম"),
    EXAM("exam", "Exams", "পরীক্ষা ও অগ্রগতি")
}

enum class PrimaryNavItem(val route: AppRoute, val en: String, val bn: String) {
    HOME(AppRoute.Home, "Home", "হোম"),
    SCHEDULE(AppRoute.Schedule, "Schedule", "রুটিন"),
    BUS(AppRoute.Bus, "Bus", "বাস"),
    ACADEMIC(AppRoute.Academic(), "Academic", "একাডেমিক")
}
