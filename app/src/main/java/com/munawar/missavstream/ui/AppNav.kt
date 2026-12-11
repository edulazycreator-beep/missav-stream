package com.munawar.missavstream.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val TABS = listOf(
    Tab("home", "Beranda", Icons.Filled.Home),
    Tab("search", "Cari", Icons.Filled.Search),
    Tab("genres", "Kategori", Icons.Filled.Category),
    Tab("favorites", "Favorit", Icons.Filled.Favorite)
)

@Composable
fun AppNav() {
    val nav = rememberNavController()
    val vm: MainViewModel = viewModel(factory = MainViewModel.Factory)
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val showBar = TABS.any { it.route == route }

    Scaffold(
        bottomBar = {
            if (showBar) {
                NavigationBar {
                    TABS.forEach { t ->
                        NavigationBarItem(
                            selected = route == t.route,
                            onClick = {
                                nav.navigate(t.route) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(t.icon, contentDescription = t.label) },
                            label = { Text(t.label) }
                        )
                    }
                }
            }
        }
    ) { pad ->
        NavHost(
            navController = nav,
            startDestination = "home",
            modifier = Modifier.padding(pad)
        ) {
            composable("home") {
                HomeScreen(vm) { id -> nav.navigate("detail/$id") }
            }
            composable("search") {
                SearchScreen(vm) { id -> nav.navigate("detail/$id") }
            }
            composable("genres") {
                GenreScreen(vm) { slug -> nav.navigate("genre/$slug") }
            }
            composable("favorites") {
                FavoritesScreen(vm) { id -> nav.navigate("detail/$id") }
            }
            composable(
                "genre/{slug}",
                arguments = listOf(navArgument("slug") { type = NavType.StringType })
            ) { e ->
                val slug = e.arguments?.getString("slug").orEmpty()
                GenreListScreen(
                    vm = vm,
                    slug = slug,
                    title = slug.replace('-', ' '),
                    onBack = { nav.popBackStack() },
                    onOpen = { id -> nav.navigate("detail/$id") }
                )
            }
            composable(
                "detail/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { e ->
                val id = e.arguments?.getString("id").orEmpty()
                DetailScreen(
                    vm = vm,
                    id = id,
                    onBack = { nav.popBackStack() },
                    onPlay = { nav.navigate("player/$it") },
                    onGenre = { slug, name -> nav.navigate("genre/$slug") }
                )
            }
            composable(
                "player/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { e ->
                val id = e.arguments?.getString("id").orEmpty()
                PlayerScreen(vm = vm, id = id, onBack = { nav.popBackStack() })
            }
        }
    }
}
