package com.example.a2_vers.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.a2_vers.ui.screen.BirthdayEditScreen
import com.example.a2_vers.ui.screen.BirthdayListScreen
import com.example.a2_vers.ui.viewmodel.BirthdayEditViewModel
import com.example.a2_vers.ui.viewmodel.BirthdayListViewModel

/**
 * Граф навигации приложения
 */
sealed class Screen(val route: String) {
    object List : Screen("birthday_list")
    object Add : Screen("birthday_add")
    object Edit : Screen("birthday_edit/{id}") {
        fun createRoute(id: Long) = "birthday_edit/$id"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController,
    listViewModel: BirthdayListViewModel,
    editViewModel: BirthdayEditViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.List.route
    ) {
        composable(Screen.List.route) {
            BirthdayListScreen(
                viewModel = listViewModel,
                onAddClick = {
                    navController.navigate(Screen.Add.route)
                },
                onEditClick = { id ->
                    navController.navigate(Screen.Edit.createRoute(id))
                }
            )
        }
        
        composable(Screen.Add.route) {
            BirthdayEditScreen(
                viewModel = editViewModel,
                birthdayId = null,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.Edit.route,
            arguments = listOf(
                navArgument("id") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id")
            BirthdayEditScreen(
                viewModel = editViewModel,
                birthdayId = id,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

