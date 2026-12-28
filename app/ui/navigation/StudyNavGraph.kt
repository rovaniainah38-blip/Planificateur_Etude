package com.example.planificateur.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.planificateur.ui.screens.DashboardScreen
import com.example.planificateur.ui.screens.DeadlinesScreen
import com.example.planificateur.ui.screens.ScheduleScreen
import com.example.planificateur.ui.screens.SubjectsScreen
import com.example.planificateur.ui.screens.TasksScreen
import com.example.planificateur.ui.viewmodel.StudyViewModel

enum class Screen(val route: String, val label: String) {
    Dashboard("dashboard", "Accueil"),
    Subjects("subjects", "Matières"),
    Tasks("tasks", "Tâches"),
    Schedule("schedule", "Planning"),
    Deadlines("deadlines", "Échéances")
}

@Composable
fun StudyNavGraph() {
    val navController = rememberNavController()
    val viewModel: StudyViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                Screen.entries.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Text(screen.label.take(1)) },
                        label = { Text(screen.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) { DashboardScreen(uiState, viewModel) }
            composable(Screen.Subjects.route) { SubjectsScreen(uiState, viewModel) }
            composable(Screen.Tasks.route) { TasksScreen(uiState, viewModel) }
            composable(Screen.Schedule.route) { ScheduleScreen(uiState, viewModel) }
            composable(Screen.Deadlines.route) { DeadlinesScreen(uiState, viewModel) }
        }
    }
}