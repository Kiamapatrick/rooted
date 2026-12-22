package com.rooted.app.core.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rooted.app.MainActivity
import com.rooted.app.RootedApplication
import com.rooted.app.core.design.RootedMotion
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.rememberReducedMotion
import com.rooted.app.feature.academics.AcademicLabsScreen
import com.rooted.app.feature.academics.AcademicOpenItemsScreen
import com.rooted.app.feature.academics.AcademicPlanViewModel
import com.rooted.app.feature.academics.AcademicUnitScreen
import com.rooted.app.feature.academics.AcademicUnitsScreen
import com.rooted.app.feature.academics.AcademicsScreen
import com.rooted.app.feature.academics.AcademicsViewModel
import com.rooted.app.feature.faith.BibleBookListScreen
import com.rooted.app.feature.faith.ChapterPickerScreen
import com.rooted.app.feature.faith.ChapterReaderScreen
import com.rooted.app.feature.faith.ChapterReaderViewModel
import com.rooted.app.feature.faith.DailyReadingsScreen
import com.rooted.app.feature.faith.DailyReadingsViewModel
import com.rooted.app.feature.faith.FaithScreen
import com.rooted.app.feature.faith.FaithViewModel
import com.rooted.app.feature.faith.rosary.RosaryScreen
import com.rooted.app.feature.faith.rosary.RosaryViewModel
import java.time.LocalDate
import com.rooted.app.feature.fitness.FitnessScreen
import com.rooted.app.feature.fitness.FitnessViewModel
import com.rooted.app.feature.home.HomeScreen
import com.rooted.app.feature.home.HomeTodayViewModel
import com.rooted.app.feature.home.HomeViewModel
import com.rooted.app.feature.journal.JournalEditorScreen
import com.rooted.app.feature.journal.JournalEditorViewModel
import com.rooted.app.feature.journal.JournalListViewModel
import com.rooted.app.feature.journal.JournalScreen
import com.rooted.app.feature.nutrition.NutritionScreen
import com.rooted.app.feature.nutrition.NutritionViewModel
import com.rooted.app.feature.settings.AppearanceScreen
import com.rooted.app.feature.settings.NutritionGoalsScreen
import com.rooted.app.feature.settings.PrivacyScreen
import com.rooted.app.feature.settings.RemindersScreen
import com.rooted.app.feature.settings.RemindersViewModel
import com.rooted.app.feature.settings.SettingsScreen
import com.rooted.app.feature.settings.SettingsViewModel

@Composable
fun RootedNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val reducedMotion = rememberReducedMotion()
    val dur = if (reducedMotion) 0 else RootedMotion.durationMedium
    val easing = RootedMotion.standard
    val density = LocalDensity.current
    val slideUpPx = with(density) { 12.dp.toPx().toInt() }
    val slideInPx = with(density) { 24.dp.toPx().toInt() }

    NavHost(
        navController = navController,
        startDestination = HomeDestination.route,
        modifier = modifier.fillMaxSize(),
        enterTransition = {
            if (targetState.destination.route?.startsWith("journal/edit") == true ||
                targetState.destination.route?.startsWith("faith/readings") == true ||
                targetState.destination.route == RosaryDestination.route ||
                targetState.destination.route == BibleBooksDestination.route ||
                targetState.destination.route?.startsWith("faith/chapters") == true ||
                targetState.destination.route?.startsWith("faith/read") == true ||
                targetState.destination.route == SettingsDestination.route ||
                targetState.destination.route == AcademicsDestination.route ||
                targetState.destination.route == AcademicUnitsDestination.route ||
                targetState.destination.route?.startsWith("academics/units/") == true ||
                targetState.destination.route == AcademicLabsDestination.route ||
                targetState.destination.route == AcademicOpenItemsDestination.route ||
                targetState.destination.route == RemindersDestination.route ||
                targetState.destination.route == AppearanceDestination.route ||
                targetState.destination.route == PrivacyDestination.route ||
                targetState.destination.route == NutritionGoalsDestination.route
            ) {
                fadeIn(animationSpec = tween(dur, easing = easing)) +
                        slideInHorizontally(animationSpec = tween(dur, easing = easing)) { slideInPx }
            } else {
                fadeIn(animationSpec = tween(dur, easing = easing)) +
                        slideInVertically(animationSpec = tween(dur, easing = easing)) { slideUpPx }
            }
        },
        exitTransition = {
            fadeOut(animationSpec = tween(dur, easing = easing))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(dur, easing = easing))
        },
        popExitTransition = {
            if (initialState.destination.route?.startsWith("journal/edit") == true ||
                initialState.destination.route?.startsWith("faith/readings") == true ||
                initialState.destination.route == RosaryDestination.route ||
                initialState.destination.route == BibleBooksDestination.route ||
                initialState.destination.route?.startsWith("faith/chapters") == true ||
                initialState.destination.route?.startsWith("faith/read") == true ||
                initialState.destination.route == SettingsDestination.route ||
                initialState.destination.route == AcademicsDestination.route ||
                initialState.destination.route == AcademicUnitsDestination.route ||
                initialState.destination.route?.startsWith("academics/units/") == true ||
                initialState.destination.route == AcademicLabsDestination.route ||
                initialState.destination.route == AcademicOpenItemsDestination.route ||
                initialState.destination.route == RemindersDestination.route ||
                initialState.destination.route == AppearanceDestination.route ||
                initialState.destination.route == PrivacyDestination.route ||
                initialState.destination.route == NutritionGoalsDestination.route
            ) {
                fadeOut(animationSpec = tween(dur, easing = easing)) +
                        slideOutHorizontally(animationSpec = tween(dur, easing = easing)) { slideInPx }
            } else {
                fadeOut(animationSpec = tween(dur, easing = easing)) +
                        slideOutVertically(animationSpec = tween(dur, easing = easing)) { slideUpPx }
            }
        }
    ) {
        composable(route = HomeDestination.route) {
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.provideFactory(
                    app.container.sobrietyRepository,
                    app.container.nutritionRepository,
                    app.container.faithRepository,
                    app.container.clockProvider
                )
            )
            val todayViewModel: HomeTodayViewModel = viewModel(
                factory = HomeTodayViewModel.provideFactory(
                    app.container.nutritionRepository,
                    app.container.workoutRepository,
                    app.container.journalRepository,
                    app.container.academicRepository,
                    app.container.clockProvider
                )
            )
            HomeScreen(
                viewModel = homeViewModel,
                todayViewModel = todayViewModel,
                modifier = Modifier.fillMaxSize(),
                onSettingsClick = { SettingsDestination.navigate(navController) },
                onNavigateToFaith = { FaithDestination.navigate(navController) },
                onNavigateToFitness = { FitnessDestination.navigate(navController) },
                onNavigateToNutrition = { NutritionDestination.navigate(navController) },
                onNavigateToJournal = { JournalDestination.navigate(navController) },
                onNavigateToReadings = { date ->
                    navController.navigate(DailyReadingsDestination.createRoute(date))
                },
                onNavigateToReader = { bookId, chapter, startVerse, endVerse ->
                    navController.navigate(
                        ChapterReaderDestination.createRoute(bookId, chapter, startVerse, endVerse)
                    )
                },
                onNavigateToAcademics = { AcademicsDestination.navigate(navController) }
            )
        }
        composable(FaithDestination.route) {
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val faithViewModel: FaithViewModel = viewModel(
                factory = FaithViewModel.provideFactory(app.container.faithRepository)
            )
            FaithScreen(
                viewModel = faithViewModel,
                onDailyReadingsClick = { navController.navigate(DailyReadingsDestination.createRoute()) },
                onReadBibleClick = { navController.navigate(BibleBooksDestination.route) },
                onRosaryClick = { navController.navigate(RosaryDestination.route) },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(RosaryDestination.route) {
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val rosaryViewModel: RosaryViewModel = viewModel(
                factory = RosaryViewModel.provideFactory(app.container.clockProvider)
            )
            RosaryScreen(
                viewModel = rosaryViewModel,
                onBack = { navController.popBackStack() },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(
            route = DailyReadingsDestination.route,
            arguments = listOf(
                navArgument("date") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val dateArg = backStackEntry.arguments?.getString("date")
            val initialDate = dateArg?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            val readingsViewModel: DailyReadingsViewModel = viewModel(
                factory = DailyReadingsViewModel.provideFactory(
                    initialDate = initialDate,
                    faithRepository = app.container.faithRepository,
                    clockProvider = app.container.clockProvider
                )
            )
            DailyReadingsScreen(
                viewModel = readingsViewModel,
                onBack = { navController.popBackStack() },
                onOpenChapterReader = { bookId, chapter, startVerse, endVerse ->
                    navController.navigate(
                        ChapterReaderDestination.createRoute(bookId, chapter, startVerse, endVerse)
                    )
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(BibleBooksDestination.route) {
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val faithViewModel: FaithViewModel = viewModel(
                factory = FaithViewModel.provideFactory(app.container.faithRepository)
            )
            BibleBookListScreen(
                viewModel = faithViewModel,
                onBookClick = { bookId -> navController.navigate(ChapterPickerDestination.createRoute(bookId)) },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(
            route = "faith/chapters/{bookId}",
            arguments = listOf(navArgument("bookId") { type = NavType.LongType })
        ) { backStackEntry ->
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val bookId = backStackEntry.arguments?.getLong("bookId") ?: 1L
            val faithViewModel: FaithViewModel = viewModel(
                factory = FaithViewModel.provideFactory(app.container.faithRepository)
            )
            ChapterPickerScreen(
                bookId = bookId,
                viewModel = faithViewModel,
                onChapterClick = { chapter -> navController.navigate(ChapterReaderDestination.createRoute(bookId, chapter)) },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(
            route = ChapterReaderDestination.route,
            arguments = listOf(
                navArgument("bookId") { type = NavType.LongType },
                navArgument("chapter") { type = NavType.IntType },
                navArgument("startVerse") { type = NavType.IntType; defaultValue = -1 },
                navArgument("endVerse") { type = NavType.IntType; defaultValue = -1 }
            )
        ) { backStackEntry ->
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val bookId = backStackEntry.arguments?.getLong("bookId") ?: 1L
            val chapter = backStackEntry.arguments?.getInt("chapter") ?: 1
            val startVerse = backStackEntry.arguments?.getInt("startVerse")?.takeIf { it > 0 }
            val endVerse = backStackEntry.arguments?.getInt("endVerse")?.takeIf { it > 0 }
            val readerViewModel: ChapterReaderViewModel = viewModel(
                factory = ChapterReaderViewModel.provideFactory(bookId, chapter, app.container.faithRepository)
            )
            ChapterReaderScreen(
                bookId = bookId,
                chapter = chapter,
                startVerse = startVerse,
                endVerse = endVerse,
                viewModel = readerViewModel,
                onNavigateChapter = { targetBookId, targetChapter ->
                    navController.navigate(ChapterReaderDestination.createRoute(targetBookId, targetChapter)) {
                        popUpTo(ChapterReaderDestination.route) { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(FitnessDestination.route) {
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val fitnessViewModel: FitnessViewModel = viewModel(
                factory = FitnessViewModel.provideFactory(
                    app.container.workoutRepository,
                    app.container.clockProvider
                )
            )
            FitnessScreen(
                viewModel = fitnessViewModel,
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(NutritionDestination.route) {
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val nutritionViewModel: NutritionViewModel = viewModel(
                factory = NutritionViewModel.provideFactory(
                    app.container.nutritionRepository,
                    app.container.settingsRepository,
                    app.container.clockProvider
                )
            )
            NutritionScreen(
                viewModel = nutritionViewModel,
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(JournalDestination.route) {
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val viewModel: JournalListViewModel = viewModel(
                factory = JournalListViewModel.provideFactory(app.container.journalRepository)
            )
            JournalScreen(
                viewModel = viewModel,
                onWriteClick = { navController.navigate(JournalEditDestination.createRoute()) },
                onEntryClick = { id -> navController.navigate(JournalEditDestination.createRoute(id)) },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(
            route = "journal/edit?entryId={entryId}",
            arguments = listOf(navArgument("entryId") { type = NavType.LongType; defaultValue = -1L })
        ) { backStackEntry ->
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val entryIdArg = backStackEntry.arguments?.getLong("entryId") ?: -1L
            val entryId = if (entryIdArg > 0L) entryIdArg else null
            val viewModel: JournalEditorViewModel = viewModel(
                factory = JournalEditorViewModel.provideFactory(entryId, app.container.journalRepository, app.container.clockProvider, app.container.appScope)
            )
            JournalEditorScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(AcademicsDestination.route) {
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val academicsViewModel: AcademicsViewModel = viewModel(
                factory = AcademicsViewModel.provideFactory(
                    app.container.academicRepository,
                    app.container.clockProvider
                )
            )
            AcademicsScreen(
                viewModel = academicsViewModel,
                modifier = Modifier.fillMaxSize(),
                onUnitsClick = { navController.navigate(AcademicUnitsDestination.route) },
                onLabsClick = { navController.navigate(AcademicLabsDestination.route) },
                onOpenItemsClick = { navController.navigate(AcademicOpenItemsDestination.route) }
            )
        }
        composable(AcademicUnitsDestination.route) {
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val planViewModel: AcademicPlanViewModel = viewModel(
                factory = AcademicPlanViewModel.provideFactory(app.container.academicRepository)
            )
            AcademicUnitsScreen(
                viewModel = planViewModel,
                onUnitClick = { unitKey ->
                    navController.navigate(AcademicUnitDestination.createRoute(unitKey))
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(
            route = AcademicUnitDestination.route,
            arguments = listOf(navArgument("unitKey") { type = NavType.StringType })
        ) { backStackEntry ->
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val unitKey = backStackEntry.arguments?.getString("unitKey").orEmpty()
            val planViewModel: AcademicPlanViewModel = viewModel(
                factory = AcademicPlanViewModel.provideFactory(app.container.academicRepository)
            )
            AcademicUnitScreen(
                unitKey = unitKey,
                viewModel = planViewModel,
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(AcademicLabsDestination.route) {
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val planViewModel: AcademicPlanViewModel = viewModel(
                factory = AcademicPlanViewModel.provideFactory(app.container.academicRepository)
            )
            AcademicLabsScreen(
                viewModel = planViewModel,
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(AcademicOpenItemsDestination.route) {
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val planViewModel: AcademicPlanViewModel = viewModel(
                factory = AcademicPlanViewModel.provideFactory(app.container.academicRepository)
            )
            AcademicOpenItemsScreen(
                viewModel = planViewModel,
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(SettingsDestination.route) {
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.provideFactory(app.container.settingsRepository)
            )
            SettingsScreen(
                modifier = Modifier.fillMaxSize(),
                onRemindersClick = { navController.navigate(RemindersDestination.route) },
                onAppearanceClick = { navController.navigate(AppearanceDestination.route) },
                onNutritionGoalsClick = { navController.navigate(NutritionGoalsDestination.route) },
                onPrivacyClick = { navController.navigate(PrivacyDestination.route) }
            )
        }
        composable(RemindersDestination.route) {
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val remindersViewModel: RemindersViewModel = viewModel(
                factory = RemindersViewModel.provideFactory(
                    app.container.settingsRepository,
                    app.container.academicRepository,
                    app.container.reminderScheduler
                )
            )
            RemindersScreen(
                viewModel = remindersViewModel,
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(AppearanceDestination.route) {
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.provideFactory(app.container.settingsRepository)
            )
            AppearanceScreen(
                viewModel = settingsViewModel,
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(PrivacyDestination.route) {
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.provideFactory(app.container.settingsRepository)
            )
            val activity = context as? MainActivity
            PrivacyScreen(
                viewModel = settingsViewModel,
                onAuthenticateAndToggleAppLock = { checked ->
                    if (checked) {
                        activity?.promptBiometricForEnabling(
                            onSuccess = {
                                settingsViewModel.setAppLockEnabled(true)
                            },
                            onError = {
                                // auth failed or cancelled, keep app lock disabled
                            }
                        )
                    } else {
                        settingsViewModel.setAppLockEnabled(false)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(NutritionGoalsDestination.route) {
            val context = LocalContext.current
            val app = context.applicationContext as RootedApplication
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.provideFactory(app.container.settingsRepository)
            )
            NutritionGoalsScreen(
                viewModel = settingsViewModel,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RootedNavHostPreview() {
    RootedTheme {
        RootedNavHost()
    }
}
