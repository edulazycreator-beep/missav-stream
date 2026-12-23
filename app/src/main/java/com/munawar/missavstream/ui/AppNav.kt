package com.munawar.missavstream.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

private data class Tab(val route: String, val label: String, val icon: ImageVector)

/** 4 tab di bar bawah; rute lain tetap ada di NavHost. */
private val TABS = listOf(
    Tab("home", "Beranda", Icons.Filled.Home),
    Tab("search", "Cari", Icons.Filled.Search),
    Tab("favorites", "Simpan", Icons.Filled.Bookmark),
    Tab("settings", "Atur", Icons.Filled.Tune)
)

@Composable
fun AppNav() {
    val nav = rememberNavController()
    val vm: MainViewModel = viewModel(factory = MainViewModel.Factory)
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    // Pemutar selalu layar penuh: tanpa bar bawah dan tanpa padding scaffold.
    val isPlayer = route?.startsWith("player") == true
    val showBar = TABS.any { it.route == route }

    Scaffold(
        bottomBar = {
            if (showBar) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                ) {
                    GlassBar(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TABS.forEach { t ->
                                val active = route == t.route
                                Column(
                                    Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (active) Palette.Accent.copy(alpha = 0.16f)
                                            else Color.Transparent
                                        )
                                        .clickable(role = Role.Tab) {
                                            nav.navigate(t.route) {
                                                popUpTo("home") { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                        .semantics { this.selected = active }
                                        .padding(vertical = 7.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = t.icon,
                                        contentDescription = t.label,
                                        tint = if (active) Palette.Accent else Palette.TextMuted,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = t.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) Palette.TextPrimary else Palette.TextMuted,
                                        modifier = Modifier.padding(top = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { pad ->
        NavHost(
            navController = nav,
            startDestination = "home",
            modifier = if (isPlayer) Modifier else Modifier.padding(pad)
        ) {
            composable("home") {
                HomeScreen(
                    vm = vm,
                    onSearch = { nav.navigate("search") },
                    onGenres = { nav.navigate("genres") },
                    onOpen = { id -> nav.navigate("detail/$id") }
                )
            }
            composable("search") {
                SearchScreen(vm) { id -> nav.navigate("detail/$id") }
            }
            composable("genres") {
                GenreScreen(vm) { slug -> nav.navigate("genre/$slug") }
            }
            composable("favorites") {
                FavoritesScreen(
                    vm = vm,
                    onOpen = { id -> nav.navigate("detail/$id") },
                    onExplore = { nav.navigate("home") }
                )
            }
            composable("settings") {
                SettingsScreen(onBack = { nav.popBackStack() })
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
