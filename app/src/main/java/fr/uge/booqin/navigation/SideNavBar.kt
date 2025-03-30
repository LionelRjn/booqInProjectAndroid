package fr.uge.booqin.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.DrawerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import fr.uge.booqin.R
import fr.uge.booqin.api.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun SideNavigationBar(navController: NavHostController, drawerState: DrawerState) {
    val scope = rememberCoroutineScope()
    var isBookSettingsExpanded by remember { mutableStateOf(false) }
    var isAccountSettingsExpanded by remember { mutableStateOf(false) }

    // remember the current path so as not to reactivate the camera (otherwise it freezes)
    val currentRoute = currentRoute(navController)

    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.app_name),
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.titleLarge
        )
        HorizontalDivider(modifier = Modifier.padding(bottom = 8.dp))

        listOf(Screen.Home, Screen.Search).forEach { screen ->
            DrawerItem(
                screen = screen,
                navController = navController,
                drawerState = drawerState,
                scope = scope,
                currentRoute
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        if (RetrofitClient.isAuthenticated()) {
            ExpandableDrawerItem(
                title = stringResource(R.string.side_bar_account),
                navController = navController,
                drawerState = drawerState,
                scope = scope,
                subItems = listOf(
                    Screen.Subscriptions,
                    Screen.Logout,
                ),
                isExpanded = isAccountSettingsExpanded,
                currentRoute,
                onToggleExpand = { isAccountSettingsExpanded = !isAccountSettingsExpanded }
            )
        } else {
            ExpandableDrawerItem(
                title = stringResource(R.string.side_bar_account),
                navController = navController,
                drawerState = drawerState,
                scope = scope,
                subItems = listOf(
                    Screen.Register,
                    Screen.ValidationCode,
                    Screen.Login,
                ),
                isExpanded = isAccountSettingsExpanded,
                currentRoute,
                onToggleExpand = { isAccountSettingsExpanded = !isAccountSettingsExpanded }
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        ExpandableDrawerItem(
            title = stringResource(R.string.side_bar_add_book),
            navController = navController,
            drawerState = drawerState,
            scope = scope,
            subItems = listOf(Screen.BookRegisterForm, Screen.Scanner, Screen.ServiceSettings),
            isExpanded = isBookSettingsExpanded,
            currentRoute,
            onToggleExpand = { isBookSettingsExpanded = !isBookSettingsExpanded }
        )

        Spacer(Modifier.height(12.dp))

        DrawerItem(
            screen = Screen.HiddenGames,
            navController = navController,
            drawerState = drawerState,
            scope = scope,
            currentRoute
        )

        DrawerItem(
            screen = Screen.SmartCollectionForm,
            navController = navController,
            drawerState = drawerState,
            scope = scope,
            currentRoute
        )

        DrawerItem(
            screen = Screen.MyCollections,
            navController = navController,
            drawerState = drawerState,
            scope = scope,
            currentRoute
        )

        listOf(Screen.ToLend, Screen.Borrowed).forEach { screen ->
            DrawerItem(
                screen = screen,
                navController = navController,
                drawerState = drawerState,
                scope = scope,
                currentRoute
            )
        }
    }

}

@Composable
fun DrawerItem(
    screen: Screen,
    navController: NavHostController,
    drawerState: DrawerState,
    scope: CoroutineScope,
    currentRoute: String?
) {
    NavigationDrawerItem(
        label = { Text(stringResource(screen.labelResId)) },
        selected = currentRoute == screen.route,
        icon = screen.icon,
        onClick = {
            scope.launch { drawerState.close() }
            if (currentRoute != screen.route) {
                navController.navigate(screen.route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        },
        shape = RectangleShape
    )
}

@Composable
fun ExpandableDrawerItem(
    title: String,
    navController: NavHostController,
    drawerState: DrawerState,
    scope: CoroutineScope,
    subItems: List<Screen>,
    isExpanded: Boolean,
    currentRoute: String?,
    onToggleExpand: () -> Unit
) {
    NavigationDrawerItem(
        label = { Text(title) },
        selected = false,
        icon = {
            Icon(
                imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = if (isExpanded) stringResource(R.string.sub_menu_reduce) else stringResource(
                    R.string.sub_menu_develop
                )
            )
        },
        onClick = onToggleExpand,
        shape = RectangleShape
    )

    // sub-menu
    if (isExpanded) {
        Column(modifier = Modifier.padding(start = 32.dp)) {
            subItems.forEach { screen ->
                DrawerItem(
                    screen = screen,
                    navController = navController,
                    drawerState = drawerState,
                    scope = scope,
                    currentRoute
                )
            }
        }
    }
}
