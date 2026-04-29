package com.example.compose.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.compose.ui.screen.DetailScreen
import com.example.compose.ui.screen.SearchScreen
import com.example.compose.ui.viewmodel.SearchViewModel

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val viewModel: SearchViewModel = viewModel(factory = SearchViewModel.Factory)
    val searchResults by viewModel.searchResults.collectAsState()

    NavHost(navController = navController, startDestination = "search") {
        composable("search") {
            SearchScreen(
                viewModel = viewModel,
                onItemClick = { index -> navController.navigate("detail/$index") }
            )
        }
        composable(
            route = "detail/{index}",
            arguments = listOf(navArgument("index") { type = NavType.IntType })
        ) { backStackEntry ->
            val index = backStackEntry.arguments?.getInt("index") ?: 0
            DetailScreen(
                item = searchResults.getOrNull(index),
                onBack = { navController.popBackStack() }
            )
        }
    }
}
