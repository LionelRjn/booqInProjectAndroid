package fr.uge.booqin.navigation

import SimonScreen
import SubscribeRepository
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import fr.uge.booqin.R
import fr.uge.booqin.api.GlobalAuthState
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.bookapi.googlebooks.deactivateService
import fr.uge.booqin.screen.book.BookDetailScreen
import fr.uge.booqin.screen.book.BookRegisterScreen
import fr.uge.booqin.screen.book.ISBNScannerScreen
import fr.uge.booqin.screen.book.LoanableBookScreen
import fr.uge.booqin.screen.cart.CartScreen
import fr.uge.booqin.screen.cart.PaymentFormScreen
import fr.uge.booqin.screen.collection.CollectionDetailScreen
import fr.uge.booqin.screen.collection.MyCollectionsScreen
import fr.uge.booqin.screen.collection.SmartCollectionScreen
import fr.uge.booqin.screen.follow.SubscriptionsScreen
import fr.uge.booqin.screen.games.CodeEntryScreen
import fr.uge.booqin.screen.games.DodgeGame
import fr.uge.booqin.screen.games.SudokuScreen
import fr.uge.booqin.screen.games.TicTacToeScreen
import fr.uge.booqin.screen.loan.BorrowingDetailScreen
import fr.uge.booqin.screen.loan.ShippingLabelScreen
import fr.uge.booqin.screen.notification.NotificationScreen
import fr.uge.booqin.screen.search.SearchScreen
import fr.uge.booqin.screen.service.ServiceSettingsScreen
import fr.uge.booqin.screen.user.LoginScreen
import fr.uge.booqin.screen.user.RegisterScreen
import fr.uge.booqin.screen.user.UserDetailsScreen
import fr.uge.booqin.screen.user.UserProfileScreen
import fr.uge.booqin.screen.user.ValidationCodeScreen
import kotlinx.coroutines.launch

// add icons : https://developer.android.com/studio/write/vector-asset-studio?hl=fr#running

// routes
sealed class Screen(val route: String, @StringRes val labelResId: Int, val icon: @Composable () -> Unit) {
    // top bar
    data object ShoppingCart : Screen("shopping_cart", R.string.top_bar_shopping_cart, { Icon(Icons.Outlined.ShoppingCart, contentDescription = stringResource(R.string.top_bar_shopping_cart)) })

    // bottom bar
    data object Home : Screen("home", R.string.bottom_bar_home, { Icon(Icons.Outlined.Home, contentDescription = stringResource(R.string.bottom_bar_home), modifier = Modifier.size(20.dp)) })
    data object Search : Screen("search", R.string.bottom_bar_search, { Icon(Icons.Outlined.Search, contentDescription = stringResource(R.string.bottom_bar_search), modifier = Modifier.size(20.dp)) })
    data object Notifications : Screen("notifications", R.string.bottom_bar_notifications, { Icon(Icons.Outlined.Notifications, contentDescription = stringResource(R.string.bottom_bar_notifications), modifier = Modifier.size(20.dp)) })
    data object Profile : Screen("profile", R.string.bottom_bar_profile, { Icon(Icons.Outlined.AccountCircle, contentDescription = stringResource(R.string.bottom_bar_profile), modifier = Modifier.size(20.dp)) })

    // side bar
    data object BookRegisterForm : Screen("book_form", R.string.side_bar_book_register_form, { Icon(Icons.Outlined.Create, contentDescription = stringResource(R.string.side_bar_book_register_form)) })
    data object Login : Screen("login", R.string.side_bar_login, { Icon(Icons.AutoMirrored.Outlined.Login, contentDescription = stringResource(R.string.side_bar_login)) })
    data object Logout : Screen("logout", R.string.side_bar_logout, { Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = stringResource(R.string.side_bar_logout)) })
    data object Register : Screen("register", R.string.side_bar_register, { Icon(Icons.Outlined.AccountCircle, contentDescription = stringResource(R.string.side_bar_register)) })
    data object ValidationCode : Screen("validation", R.string.side_bar_validation, { Icon(Icons.Outlined.CheckCircle, contentDescription = stringResource(R.string.side_bar_validation)) })
    data object Scanner : Screen("scanner", R.string.side_bar_book_register_scanner, { Icon(Icons.Outlined.PhotoCamera, contentDescription = stringResource(R.string.side_bar_book_register_scanner)) })
    data object Subscriptions : Screen("subscriptions", R.string.side_bar_subscriptions, { Icon(Icons.Outlined.Favorite, contentDescription = stringResource(R.string.side_bar_subscriptions)) })
    data object ServiceSettings : Screen("service_settings", R.string.side_bar_service_settings, { Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = stringResource(R.string.side_bar_service_settings)) })
    data object HiddenGames : Screen("games", R.string.hidden_games, {Icon(Icons.Filled.Lock, contentDescription = stringResource(R.string.hidden_games))})
    data object ToLend : Screen("to_lend", R.string.to_lend, {})
    data object Borrowed : Screen("borrowed", R.string.borrowed, {})
    data object MyCollections : Screen("my_collections", R.string.my_collections, { Icon(Icons.Outlined.Collections, contentDescription = stringResource(R.string.my_collections)) })

    // other screen
    data object BookDetail : Screen("book_detail/{id}", 0, {}) {
        fun createRoute(id: Long) = "book_detail/$id"
    }
    data object Payment: Screen("payment", 0, {})
    data object SmartCollectionForm: Screen("smart_collection", R.string.smartcollection, {})
    data object ShippingLabelDetail : Screen("shipping_label/{id}", 0, {}) {
        fun createRoute(id: Long) = "shipping_label/$id"
    }
    data object BorrowingDetail : Screen("borrowings/{id}", 0, {}) {
        fun createRoute(id: Long) = "borrowings/$id"
    }
    data object TicTacToe : Screen("tic_tac_toe", R.string.tic_tac_toe, {})
    data object Sudoku : Screen("sudoku", R.string.sudoku, {})
    data object Simon : Screen("simon", R.string.simon, {})
    data object DodgeGame : Screen("dodge", R.string.simon, {})

    data object CollectionDetail : Screen("collection_detail/{id}?isFollowed={isFollowed}", 0, {}) {
        fun createRoute(id: Long, isFollowed: Boolean = false) =
            "collection_detail/$id?isFollowed=$isFollowed"
    }

    companion object {
        val allScreens: List<Screen> by lazy {
            Screen::class.sealedSubclasses.map { it.objectInstance!! }
        }
    }
}

// https://developer.android.com/develop/ui/compose/components/drawer?hl=fr#create-groups

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val currentRoute by navController.currentBackStackEntryAsState()
    val isCameraScreen = currentRoute?.destination?.route == Screen.Scanner.route
    val unauthorized by GlobalAuthState.unauthorizedEvent.collectAsState()

    LaunchedEffect(unauthorized) {
        if (unauthorized && currentRoute?.destination?.route != Screen.Login.route) {
            GlobalAuthState.reset()
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Home.route) { inclusive = false }
            }
        }
    }

    ModalNavigationDrawer(
        drawerContent = {
            ModalDrawerSheet {
                SideNavigationBar(navController, drawerState)
            }
        },
        drawerState = drawerState
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { },
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch {
                                if (drawerState.isClosed) drawerState.open() else drawerState.close()
                            }
                        }) {
                            Icon(Icons.Outlined.Menu, contentDescription = "Menu")
                        }

//                        IconButton(onClick = { navController.popBackStack() }) {
//                            Icon(
//                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
//                                contentDescription = "Localized description"
//                            )
//                        }

                    },
                    actions = {
                        TopBarActions(navController)
                    }
                )
            },
            bottomBar = {
                if (!isCameraScreen) {
                    BottomNavigationBar(navController)
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                NavigationHost(navController)
            }
        }
    }
}

@Composable
fun TopBarActions(navController: NavHostController) {
    val screens = listOf(Screen.ShoppingCart)
    val currentRoute = currentRoute(navController)

    screens.forEach { screen ->
        IconButton(onClick = {
            if (currentRoute != screen.route) {
                navController.navigate(screen.route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }) {
            screen.icon()
        }
    }
}

@Composable
fun NavigationHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Home.route) {
        /*Screen.allScreens.forEach { screen ->
            composable(screen.route) { ScreenContent(stringResource(screen.labelResId)) }
        }*/
        composable(Screen.Profile.route) { UserProfileScreen() }
        composable(Screen.Login.route) { LoginScreen(
            onNavigateToRegister = {
                navController.navigate("register")
            },
            onLoginSuccess = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            }
        ) }

        composable(
            route = "user_detail/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.LongType })
        ) {
            UserDetailsScreen(
                userId = it.arguments?.getLong("userId") ?: 0L,
                navController = navController
            )
        }

        composable(
            route = "collection/{collectionId}",
            arguments = listOf(navArgument("collectionId") { type = NavType.LongType })
        ) { backStackEntry ->
            val collectionId = backStackEntry.arguments?.getLong("collectionId") ?: 0L
            //CollectionDetailScreen(navController, collectionId)
        }

        composable(Screen.Logout.route) {
            RetrofitClient.clearCookies()
            LocalContext.current.deactivateService()
            LaunchedEffect(Unit) {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Logout.route) { inclusive = true }
                }
            }
        }

        composable(Screen.Register.route) { RegisterScreen(
            onNavigateToLogin = {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Register.route) { inclusive = true }
                }
            },
            onRegistrationSuccess = {
                navController.navigate(Screen.ValidationCode.route) {
                    popUpTo(Screen.Register.route) { inclusive = true }
                }
            }
        ) }

        composable(Screen.ValidationCode.route) { ValidationCodeScreen(
            onValidationSuccess = {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.ValidationCode.route) { inclusive = true }
                }
            }
        ) }

        composable(Screen.ShoppingCart.route) { CartScreen(navController,{
            navController.navigate("payment")
        })}
        composable(Screen.Payment.route) { PaymentFormScreen(navController, {
            navController.navigate("home") {
                popUpTo("payment") { inclusive = true }
            }
        })}
        composable(Screen.Home.route) { ScreenContent("Accueil") }

        composable(Screen.Search.route) { SearchScreen(navController) }
        composable(Screen.Notifications.route) { NotificationScreen() /*SimonScreen()*/ }
        composable(Screen.Profile.route) { UserProfileScreen() }
        composable(Screen.BookRegisterForm.route) { BookRegisterScreen(navController) }
        composable(Screen.Scanner.route) { ISBNScannerScreen(navController) }
        composable(Screen.ServiceSettings.route) { ServiceSettingsScreen() }

        composable(
            Screen.BookDetail.route,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id")
            id?.let {
                BookDetailScreen(navController, id)
            }
        }
        composable(Screen.HiddenGames.route) { CodeEntryScreen(navController) }

        composable(Screen.SmartCollectionForm.route) { SmartCollectionScreen(navController) }
        composable(Screen.Subscriptions.route) { val repository = SubscribeRepository()
            SubscriptionsScreen(navController, repository) }

        composable(
            Screen.ShippingLabelDetail.route,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id")
            id?.let {
                ShippingLabelScreen(navController, id)
            }
        }

        composable(
            Screen.BorrowingDetail.route,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id")
            id?.let {
                BorrowingDetailScreen(navController, id)
            }
        }

        composable(Screen.ToLend.route) { LoanableBookScreen(navController, true) }
        composable(Screen.Borrowed.route) { LoanableBookScreen(navController, false) }

        composable(Screen.TicTacToe.route) { TicTacToeScreen(navController) }
        composable(Screen.Sudoku.route) { SudokuScreen(navController) }
        composable(Screen.Simon.route) { SimonScreen() }
        composable(Screen.DodgeGame.route) { DodgeGame() }

        composable(Screen.MyCollections.route) { MyCollectionsScreen(navController) }
        composable(
            Screen.CollectionDetail.route,
            arguments = listOf(
                navArgument("id") {
                    type = NavType.LongType
                },
                navArgument("isFollowed") {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: 0L
            val isFollowed = backStackEntry.arguments?.getBoolean("isFollowed") ?: false
            CollectionDetailScreen(navController, id, isFollowed)
        }
    }
}

@Composable
fun ScreenContent(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun currentRoute(navController: NavHostController): String? {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    return navBackStackEntry?.destination?.route
}

