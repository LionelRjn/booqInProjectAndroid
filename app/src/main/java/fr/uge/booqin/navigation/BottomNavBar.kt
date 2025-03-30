package fr.uge.booqin.navigation

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import fr.uge.booqin.screen.book.Screen
import fr.uge.booqin.screen.book.currentRoute

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val screens = listOf(Screen.Home, Screen.Search, Screen.Notifications, Screen.Profile)
    val currentRoute = currentRoute(navController)

    NavigationBar(modifier = Modifier.height(IntrinsicSize.Min)) {
        screens.forEach { screen ->
            NavigationBarItem(
                icon = screen.icon,
                label = { Text(stringResource(screen.labelResId)) },
                selected = currentRoute == screen.route,
                onClick = {
                    if (currentRoute != screen.route) {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}
