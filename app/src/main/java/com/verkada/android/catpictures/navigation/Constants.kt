package com.verkada.android.catpictures.navigation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

object Constants {
    val BottomNavItems = listOf(
        // Home screen
        BottomNavItem(
            label = "Home",
            icon = Icons.Filled.Home,
            route = "home"
        ),
        // Search screen
        BottomNavItem(
            label = "Search",
            icon = Icons.Filled.Search,
            route = "search"
        )
    )
}