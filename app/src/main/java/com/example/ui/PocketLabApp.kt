package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.core.localization.LocalAppLocale
import com.example.data.repository.FavoriteItemTypes
import com.example.navigation.PocketLabRoutes
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.history.HistoryScreen
import com.example.ui.library.ComponentDetailScreen
import com.example.ui.library.FormulaDetailScreen
import com.example.ui.library.LearnHubScreen
import com.example.ui.library.LearningDetailScreen
import com.example.ui.library.LearningModuleDetailScreen
import com.example.ui.library.LibraryScreen
import com.example.ui.measurement.MeasurementLogDetailScreen
import com.example.ui.measurement.MeasurementLogEditorScreen
import com.example.ui.measurement.MeasurementLogListScreen
import com.example.ui.search.FavoritesScreen
import com.example.ui.search.GlobalSearchScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.tools.ToolDetailScreen
import com.example.ui.tools.ToolsScreen

private data class BottomNavDest(
    val route: String,
    val labelResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topLevelDestinations = listOf(
    BottomNavDest(PocketLabRoutes.ROUTE_DASHBOARD, R.string.nav_dashboard, Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavDest(PocketLabRoutes.ROUTE_TOOLS, R.string.nav_tools, Icons.Filled.Build, Icons.Outlined.Build),
    BottomNavDest(PocketLabRoutes.ROUTE_LIBRARY, R.string.nav_library, Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    BottomNavDest(PocketLabRoutes.ROUTE_MEASUREMENT_LOGS, R.string.nav_measurements, Icons.Filled.Assignment, Icons.Outlined.Assignment),
    BottomNavDest(PocketLabRoutes.ROUTE_HISTORY, R.string.nav_history, Icons.Filled.History, Icons.Outlined.History)
)

@Composable
fun PocketLabApp(viewModel: PocketLabViewModel) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val locale = LocalAppLocale.current
    val snackbarHostState = remember { SnackbarHostState() }

    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val showFormulasExpanded by viewModel.showFormulasExpanded.collectAsStateWithLifecycle()
    val historyItems by viewModel.historyItems.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val measurementLogs by viewModel.measurementLogs.collectAsStateWithLifecycle()
    val referenceState by viewModel.referenceState.collectAsStateWithLifecycle()
    val backupState by viewModel.backupState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val referenceContent = (referenceState as? ReferenceUiState.Success)?.content
    val resolvedFavorites = remember(favorites, referenceContent, locale) {
        viewModel.resolveFavorites(favorites, referenceContent, locale)
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isTopLevelRoute = topLevelDestinations.any { dest ->
        currentDestination?.hierarchy?.any { it.route == dest.route } == true
    }

    val navigateTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openResolvedFavorite: (ResolvedFavorite) -> Unit = { fav ->
        when (fav.entity.itemType) {
            FavoriteItemTypes.TOOL -> navController.navigate(PocketLabRoutes.toolDetail(fav.entity.itemId))
            FavoriteItemTypes.FORMULA -> navController.navigate(PocketLabRoutes.formulaDetail(fav.entity.itemId))
            FavoriteItemTypes.COMPONENT -> navController.navigate(PocketLabRoutes.componentDetail(fav.entity.itemId))
            FavoriteItemTypes.MODULE -> navController.navigate(PocketLabRoutes.moduleDetail(fav.entity.itemId))
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (isTopLevelRoute && !useNavigationRail) {
                    NavigationBar {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            val label = stringResource(dest.labelResId)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevelRoute && useNavigationRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            val label = stringResource(dest.labelResId)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = PocketLabRoutes.ROUTE_DASHBOARD
                    ) {
                        composable(PocketLabRoutes.ROUTE_DASHBOARD) {
                            DashboardScreen(
                                favorites = resolvedFavorites,
                                historyCount = historyItems.size,
                                measurementLogsCount = measurementLogs.size,
                                onOpenSearch = { navController.navigate(PocketLabRoutes.ROUTE_SEARCH) },
                                onOpenSettings = { navController.navigate(PocketLabRoutes.ROUTE_SETTINGS) },
                                onOpenFavorites = { navController.navigate(PocketLabRoutes.ROUTE_FAVORITES) },
                                onOpenCategory = { cat ->
                                    navController.navigate(PocketLabRoutes.toolsByCategory(cat.id))
                                },
                                onOpenTool = { toolId ->
                                    navController.navigate(PocketLabRoutes.toolDetail(toolId))
                                },
                                onOpenFavoriteItem = openResolvedFavorite,
                                onOpenLibrary = { navigateTopLevel(PocketLabRoutes.ROUTE_LIBRARY) },
                                onOpenLearnHub = { navController.navigate(PocketLabRoutes.ROUTE_LEARN_HUB) },
                                onOpenMeasurementLogs = { navigateTopLevel(PocketLabRoutes.ROUTE_MEASUREMENT_LOGS) }
                            )
                        }

                        composable(PocketLabRoutes.ROUTE_TOOLS) {
                            ToolsScreen(
                                initialCategoryId = null,
                                favorites = favorites,
                                onToggleFavorite = { toolId ->
                                    viewModel.toggleFavorite(FavoriteItemTypes.TOOL, toolId)
                                },
                                onOpenTool = { toolId ->
                                    navController.navigate(PocketLabRoutes.toolDetail(toolId))
                                }
                            )
                        }

                        composable(
                            route = PocketLabRoutes.ROUTE_TOOLS_CATEGORY,
                            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
                        ) { entry ->
                            val categoryId = entry.arguments?.getString("categoryId")
                            ToolsScreen(
                                initialCategoryId = categoryId,
                                favorites = favorites,
                                onToggleFavorite = { toolId ->
                                    viewModel.toggleFavorite(FavoriteItemTypes.TOOL, toolId)
                                },
                                onOpenTool = { toolId ->
                                    navController.navigate(PocketLabRoutes.toolDetail(toolId))
                                },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = PocketLabRoutes.ROUTE_TOOL_DETAIL,
                            arguments = listOf(navArgument("toolId") { type = NavType.StringType })
                        ) { entry ->
                            val toolId = entry.arguments?.getString("toolId").orEmpty()
                            val isFav = favorites.any {
                                it.itemType == FavoriteItemTypes.TOOL && it.itemId == toolId
                            }
                            ToolDetailScreen(
                                toolId = toolId,
                                isFavorite = isFav,
                                showFormulasExpanded = showFormulasExpanded,
                                referenceContent = referenceContent,
                                onToggleFavorite = { viewModel.toggleFavorite(FavoriteItemTypes.TOOL, toolId) },
                                onSaveHistory = { id, name, inputs, results, notes ->
                                    viewModel.saveToHistory(id, name, inputs, results, notes)
                                },
                                onOpenTool = { targetToolId ->
                                    navController.navigate(PocketLabRoutes.toolDetail(targetToolId))
                                },
                                onOpenFormula = { formulaId ->
                                    navController.navigate(PocketLabRoutes.formulaDetail(formulaId))
                                },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(PocketLabRoutes.ROUTE_LIBRARY) {
                            LibraryScreen(
                                referenceState = referenceState,
                                favorites = favorites,
                                onRetryLoad = { viewModel.loadReferences() },
                                onToggleFavorite = { type, id -> viewModel.toggleFavorite(type, id) },
                                onOpenFormula = { id -> navController.navigate(PocketLabRoutes.formulaDetail(id)) },
                                onOpenComponent = { id -> navController.navigate(PocketLabRoutes.componentDetail(id)) },
                                onOpenModule = { id -> navController.navigate(PocketLabRoutes.moduleDetail(id)) },
                                onOpenLearning = { id -> navController.navigate(PocketLabRoutes.learningDetail(id)) }
                            )
                        }

                        composable(
                            route = PocketLabRoutes.ROUTE_FORMULA_DETAIL,
                            arguments = listOf(navArgument("formulaId") { type = NavType.StringType })
                        ) { entry ->
                            val id = entry.arguments?.getString("formulaId").orEmpty()
                            val formula = referenceContent?.formulas?.find { it.id == id }
                            val isFav = favorites.any { it.itemType == FavoriteItemTypes.FORMULA && it.itemId == id }
                            FormulaDetailScreen(
                                formula = formula,
                                allFormulas = referenceContent?.formulas.orEmpty(),
                                learningContents = referenceContent?.learningContents.orEmpty(),
                                isFavorite = isFav,
                                onToggleFavorite = { viewModel.toggleFavorite(FavoriteItemTypes.FORMULA, id) },
                                onOpenTool = { toolId -> navController.navigate(PocketLabRoutes.toolDetail(toolId)) },
                                onOpenLearning = { learningId -> navController.navigate(PocketLabRoutes.learningDetail(learningId)) },
                                onOpenFormula = { fId -> navController.navigate(PocketLabRoutes.formulaDetail(fId)) },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = PocketLabRoutes.ROUTE_COMPONENT_DETAIL,
                            arguments = listOf(navArgument("componentId") { type = NavType.StringType })
                        ) { entry ->
                            val id = entry.arguments?.getString("componentId").orEmpty()
                            val component = referenceContent?.components?.find { it.id == id }
                            val isFav = favorites.any { it.itemType == FavoriteItemTypes.COMPONENT && it.itemId == id }
                            ComponentDetailScreen(
                                component = component,
                                isFavorite = isFav,
                                onToggleFavorite = { viewModel.toggleFavorite(FavoriteItemTypes.COMPONENT, id) },
                                onOpenTool = { toolId -> navController.navigate(PocketLabRoutes.toolDetail(toolId)) },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = PocketLabRoutes.ROUTE_MODULE_DETAIL,
                            arguments = listOf(navArgument("moduleId") { type = NavType.StringType })
                        ) { entry ->
                            val id = entry.arguments?.getString("moduleId").orEmpty()
                            val module = referenceContent?.learningModules?.find { it.id == id }
                            val isFav = favorites.any { it.itemType == FavoriteItemTypes.MODULE && it.itemId == id }
                            LearningModuleDetailScreen(
                                module = module,
                                isFavorite = isFav,
                                onToggleFavorite = { viewModel.toggleFavorite(FavoriteItemTypes.MODULE, id) },
                                onOpenTool = { toolId -> navController.navigate(PocketLabRoutes.toolDetail(toolId)) },
                                onOpenFormula = { fId -> navController.navigate(PocketLabRoutes.formulaDetail(fId)) },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(PocketLabRoutes.ROUTE_LEARN_HUB) {
                            LearnHubScreen(
                                referenceState = referenceState,
                                onRetryLoad = { viewModel.loadReferences() },
                                onOpenLearning = { id -> navController.navigate(PocketLabRoutes.learningDetail(id)) },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = PocketLabRoutes.ROUTE_LEARNING_DETAIL,
                            arguments = listOf(navArgument("learningId") { type = NavType.StringType })
                        ) { entry ->
                            val id = entry.arguments?.getString("learningId").orEmpty()
                            val learningItem = referenceContent?.learningContents?.find { it.id == id }
                            LearningDetailScreen(
                                learningItem = learningItem,
                                allFormulas = referenceContent?.formulas.orEmpty(),
                                onOpenTool = { toolId -> navController.navigate(PocketLabRoutes.toolDetail(toolId)) },
                                onOpenFormula = { fId -> navController.navigate(PocketLabRoutes.formulaDetail(fId)) },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(PocketLabRoutes.ROUTE_MEASUREMENT_LOGS) {
                            MeasurementLogListScreen(
                                logs = measurementLogs,
                                onCreateLog = { navController.navigate(PocketLabRoutes.ROUTE_MEASUREMENT_LOG_CREATE) },
                                onOpenLog = { logId -> navController.navigate(PocketLabRoutes.measurementLogDetail(logId)) },
                                onDeleteLog = { logId -> viewModel.deleteMeasurementLog(logId) }
                            )
                        }

                        composable(
                            route = PocketLabRoutes.ROUTE_MEASUREMENT_LOG_DETAIL,
                            arguments = listOf(navArgument("logId") { type = NavType.StringType })
                        ) { entry ->
                            val logId = entry.arguments?.getString("logId").orEmpty()
                            val item = measurementLogs.find { it.log.id == logId }
                            MeasurementLogDetailScreen(
                                logWithEntries = item,
                                onEditLog = { id -> navController.navigate(PocketLabRoutes.measurementLogEdit(id)) },
                                onDeleteLog = { id ->
                                    viewModel.deleteMeasurementLog(id) {
                                        navController.popBackStack()
                                    }
                                },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(PocketLabRoutes.ROUTE_MEASUREMENT_LOG_CREATE) {
                            MeasurementLogEditorScreen(
                                existingLog = null,
                                onSave = { log, entries ->
                                    viewModel.saveMeasurementLog(log, entries) { savedId ->
                                        navController.navigate(PocketLabRoutes.measurementLogDetail(savedId)) {
                                            popUpTo(PocketLabRoutes.ROUTE_MEASUREMENT_LOG_CREATE) { inclusive = true }
                                        }
                                    }
                                },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = PocketLabRoutes.ROUTE_MEASUREMENT_LOG_EDIT,
                            arguments = listOf(navArgument("logId") { type = NavType.StringType })
                        ) { entry ->
                            val logId = entry.arguments?.getString("logId").orEmpty()
                            val item = measurementLogs.find { it.log.id == logId }
                            MeasurementLogEditorScreen(
                                existingLog = item,
                                onSave = { log, entries ->
                                    viewModel.saveMeasurementLog(log, entries) {
                                        navController.popBackStack()
                                    }
                                },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(PocketLabRoutes.ROUTE_HISTORY) {
                            HistoryScreen(
                                items = historyItems,
                                parseFields = { json -> viewModel.historyRepo.parseFields(json) },
                                onDeleteItem = { id -> viewModel.deleteHistoryItem(id) },
                                onClearAll = { viewModel.clearAllHistory() },
                                onOpenTool = { toolId -> navController.navigate(PocketLabRoutes.toolDetail(toolId)) },
                                onExploreTools = { navigateTopLevel(PocketLabRoutes.ROUTE_TOOLS) }
                            )
                        }

                        composable(PocketLabRoutes.ROUTE_SEARCH) {
                            GlobalSearchScreen(
                                referenceContent = referenceContent,
                                onOpenTool = { id -> navController.navigate(PocketLabRoutes.toolDetail(id)) },
                                onOpenFormula = { id -> navController.navigate(PocketLabRoutes.formulaDetail(id)) },
                                onOpenComponent = { id -> navController.navigate(PocketLabRoutes.componentDetail(id)) },
                                onOpenModule = { id -> navController.navigate(PocketLabRoutes.moduleDetail(id)) },
                                onOpenLearning = { id -> navController.navigate(PocketLabRoutes.learningDetail(id)) },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(PocketLabRoutes.ROUTE_FAVORITES) {
                            FavoritesScreen(
                                favorites = resolvedFavorites,
                                onOpenFavorite = openResolvedFavorite,
                                onRemoveFavorite = { type, id -> viewModel.toggleFavorite(type, id) },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(PocketLabRoutes.ROUTE_SETTINGS) {
                            SettingsScreen(
                                themeMode = themeMode,
                                appLanguage = appLanguage,
                                activeLocale = locale,
                                showFormulasExpanded = showFormulasExpanded,
                                historyCount = historyItems.size,
                                favoritesCount = favorites.size,
                                measurementLogsCount = measurementLogs.size,
                                backupState = backupState,
                                onSetThemeMode = { viewModel.setThemeMode(it) },
                                onSetAppLanguage = { viewModel.setAppLanguage(it) },
                                onSetShowFormulasExpanded = { viewModel.setShowFormulasExpanded(it) },
                                onClearAllHistory = { viewModel.clearAllHistory() },
                                onExportBackupUri = { uri -> viewModel.exportBackup(context.contentResolver, uri) },
                                onRestoreBackupUri = { uri -> viewModel.prepareRestore(context.contentResolver, uri) },
                                onConfirmRestore = { viewModel.confirmRestore() },
                                onDismissBackupState = { viewModel.dismissBackupState() },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
