package com.cardcheck.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.cardcheck.app.ui.CardCheckViewModel
import com.cardcheck.app.ui.ViewModelFactory
import com.cardcheck.app.ui.screens.AddCardScreen
import com.cardcheck.app.ui.screens.CardDetailScreen
import com.cardcheck.app.ui.screens.CardListScreen
import com.cardcheck.app.ui.screens.SearchScreen
import com.cardcheck.app.ui.theme.CardCheckTheme

private const val ROUTE_SEARCH = "search"
private const val ROUTE_CARDS = "cards"
private const val ROUTE_ADD = "add"
private const val ROUTE_DETAIL = "card/{cardId}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as CardCheckApp).repository

        setContent {
            CardCheckTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val viewModel: CardCheckViewModel = viewModel(factory = ViewModelFactory(repository))
                    CardCheckNavHost(viewModel)
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun CardCheckNavHost(viewModel: CardCheckViewModel) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination

            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute?.hierarchy?.any { it.route == ROUTE_SEARCH } == true,
                    onClick = {
                        navController.navigate(ROUTE_SEARCH) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                    label = { Text("Search") }
                )
                NavigationBarItem(
                    selected = currentRoute?.hierarchy?.any { it.route == ROUTE_CARDS } == true,
                    onClick = {
                        navController.navigate(ROUTE_CARDS) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Filled.Wallet, contentDescription = "Cards") },
                    label = { Text("Cards") }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = ROUTE_SEARCH,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(ROUTE_SEARCH) {
                SearchScreen(viewModel, modifier = Modifier.padding(padding))
            }
            composable(ROUTE_CARDS) {
                CardListScreen(
                    viewModel = viewModel,
                    onAddCard = { navController.navigate(ROUTE_ADD) },
                    onOpenCard = { id -> navController.navigate("card/$id") },
                    modifier = Modifier.padding(padding)
                )
            }
            composable(ROUTE_ADD) {
                AddCardScreen(
                    viewModel = viewModel,
                    onSaved = { navController.popBackStack() },
                    modifier = Modifier.padding(padding)
                )
            }
            composable(
                ROUTE_DETAIL,
                arguments = listOf(navArgument("cardId") { type = NavType.LongType })
            ) { backStackEntry ->
                val cardId = backStackEntry.arguments?.getLong("cardId") ?: return@composable
                CardDetailScreen(
                    viewModel = viewModel,
                    cardId = cardId,
                    onDeleted = { navController.popBackStack() },
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}
