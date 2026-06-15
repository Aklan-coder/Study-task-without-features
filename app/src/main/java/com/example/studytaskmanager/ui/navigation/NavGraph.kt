package com.example.studytaskmanager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studytaskmanager.ui.TaskViewModel
import com.example.studytaskmanager.ui.screens.AddEditTaskScreen
import com.example.studytaskmanager.ui.screens.HomeScreen
import com.example.studytaskmanager.ui.screens.SettingsScreen

/** Navigation graph: home -> add/edit task (taskId = -1 means "new"), settings. */
@Composable
fun AppNavGraph(viewModel: TaskViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {

        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onAddTask = { navController.navigate("task/-1") },
                onEditTask = { task -> navController.navigate("task/${task.id}") },
                onOpenSettings = { navController.navigate("settings") }
            )
        }

        composable(
            route = "task/{taskId}",
            arguments = listOf(navArgument("taskId") { type = NavType.IntType })
        ) { backStackEntry ->
            AddEditTaskScreen(
                viewModel = viewModel,
                taskId = backStackEntry.arguments?.getInt("taskId") ?: -1,
                onBack = { navController.popBackStack() }
            )
        }

        composable("settings") {
            SettingsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
