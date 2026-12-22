package com.rooted.app.core.navigation

import androidx.navigation.NavController

sealed interface RootedDestination {
    val route: String
    val label: String
    val outlinedIconRes: Int
    val filledIconRes: Int

    fun navigate(navController: NavController) {
        navController.navigate(route) {
            popUpTo(navController.graph.startDestinationId) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    companion object {
        val all = listOf(HomeDestination, FaithDestination, FitnessDestination, NutritionDestination, JournalDestination)
        val withSettings = listOf(HomeDestination, FaithDestination, FitnessDestination, NutritionDestination, JournalDestination, SettingsDestination)

        fun fromRoute(route: String): RootedDestination? {
            return when {
                route == "home" -> HomeDestination
                route == "faith" -> FaithDestination
                route == "faith/rosary" -> RosaryDestination
                route.startsWith("faith/readings") -> DailyReadingsDestination
                route == "faith/books" -> BibleBooksDestination
                route.startsWith("faith/chapters") -> ChapterPickerDestination
                route.startsWith("faith/read") -> ChapterReaderDestination
                route == "fitness" -> FitnessDestination
                route == "nutrition" -> NutritionDestination
                route == "journal" -> JournalDestination
                route.startsWith("journal/edit") -> JournalEditDestination
                route == "academics" -> AcademicsDestination
                route == "academics/units" -> AcademicUnitsDestination
                route.startsWith("academics/units/") -> AcademicUnitDestination
                route == "academics/labs" -> AcademicLabsDestination
                route == "academics/open" -> AcademicOpenItemsDestination
                route == "reminders" -> RemindersDestination
                route == "settings" -> SettingsDestination
                route == "appearance" -> AppearanceDestination
                route == "privacy" -> PrivacyDestination
                route == "nutrition_goals" -> NutritionGoalsDestination
                else -> null
            }
        }
    }
}

object HomeDestination : RootedDestination {
    override val route = "home"
    override val label = "Home"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_home_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_home_filled
}

object FaithDestination : RootedDestination {
    override val route = "faith"
    override val label = "Faith"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_menu_book_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_menu_book_filled
}

object RosaryDestination : RootedDestination {
    override val route = "faith/rosary"
    override val label = "Rosary"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_menu_book_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_menu_book_filled
}

object DailyReadingsDestination : RootedDestination {
    override val route = "faith/readings?date={date}"
    override val label = "Daily Readings"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_menu_book_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_menu_book_filled

    fun createRoute(date: java.time.LocalDate? = null): String {
        return if (date != null) "faith/readings?date=$date" else "faith/readings"
    }
}

object BibleBooksDestination : RootedDestination {
    override val route = "faith/books"
    override val label = "Bible Books"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_menu_book_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_menu_book_filled
}

object ChapterPickerDestination : RootedDestination {
    override val route = "faith/chapters/{bookId}"
    override val label = "Chapter Picker"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_menu_book_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_menu_book_filled

    fun createRoute(bookId: Long) = "faith/chapters/$bookId"
}

object ChapterReaderDestination : RootedDestination {
    override val route = "faith/read/{bookId}/{chapter}?startVerse={startVerse}&endVerse={endVerse}"
    override val label = "Bible Reader"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_menu_book_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_menu_book_filled

    fun createRoute(
        bookId: Long,
        chapter: Int,
        startVerse: Int? = null,
        endVerse: Int? = null
    ): String {
        val start = startVerse ?: -1
        val end = endVerse ?: -1
        return "faith/read/$bookId/$chapter?startVerse=$start&endVerse=$end"
    }
}

object FitnessDestination : RootedDestination {
    override val route = "fitness"
    override val label = "Fitness"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_fitness_center_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_fitness_center_filled
}

object NutritionDestination : RootedDestination {
    override val route = "nutrition"
    override val label = "Nutrition"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_restaurant_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_restaurant_filled
}

object JournalDestination : RootedDestination {
    override val route = "journal"
    override val label = "Journal"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_edit_note_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_edit_note_filled
}

object JournalEditDestination : RootedDestination {
    override val route = "journal/edit?entryId={entryId}"
    override val label = "Journal Editor"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_edit_note_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_edit_note_filled

    fun createRoute(entryId: Long? = null): String {
        return if (entryId != null) "journal/edit?entryId=$entryId" else "journal/edit?entryId=-1"
    }
}

object SettingsDestination : RootedDestination {
    override val route = "settings"
    override val label = "Settings"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_settings_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_settings_filled
}

object AppearanceDestination : RootedDestination {
    override val route = "appearance"
    override val label = "Appearance"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_settings_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_settings_filled
}

object PrivacyDestination : RootedDestination {
    override val route = "privacy"
    override val label = "Privacy"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_settings_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_settings_filled
}

object NutritionGoalsDestination : RootedDestination {
    override val route = "nutrition_goals"
    override val label = "Nutrition Goals"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_settings_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_settings_filled
}

object AcademicsDestination : RootedDestination {
    override val route = "academics"
    override val label = "Academics"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_home_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_home_filled
}

object RemindersDestination : RootedDestination {
    override val route = "reminders"
    override val label = "Reminders"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_settings_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_settings_filled
}

object AcademicUnitsDestination : RootedDestination {
    override val route = "academics/units"
    override val label = "Units"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_home_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_home_filled
}

object AcademicUnitDestination : RootedDestination {
    override val route = "academics/units/{unitKey}"
    override val label = "Unit"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_home_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_home_filled

    fun createRoute(unitKey: String): String = "academics/units/$unitKey"
}

object AcademicLabsDestination : RootedDestination {
    override val route = "academics/labs"
    override val label = "Mobile labs"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_home_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_home_filled
}

object AcademicOpenItemsDestination : RootedDestination {
    override val route = "academics/open"
    override val label = "Open items"
    override val outlinedIconRes = com.rooted.app.R.drawable.ic_home_outlined
    override val filledIconRes = com.rooted.app.R.drawable.ic_home_filled
}
