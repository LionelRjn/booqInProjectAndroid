package fr.uge.booqin.screen.follow

import SubscribeRepository
import SubscriptionsViewModel
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import fr.uge.booqin.model.collection.CollectionDTO
import fr.uge.booqin.model.follow.BookDetailsDTO
import fr.uge.booqin.model.follow.FollowUserDetailsDTO
import fr.uge.booqin.utils.api.ApiResponseHandler
import fr.uge.booqin.utils.book.BookImageComponent
import fr.uge.booqin.viewmodel.follow.SubscriptionsViewModelFactory

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionsScreen(
    avController: NavController,
    subscribeRepository: SubscribeRepository
) {
    val viewModel: SubscriptionsViewModel = viewModel(factory = SubscriptionsViewModelFactory(subscribeRepository))
    val subscriptionsState by viewModel.subscriptions.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val pullToRefreshState = rememberPullToRefreshState()

    LaunchedEffect(Unit) {
        viewModel.loadSubscriptions()
    }

    ApiResponseHandler(
        response = subscriptionsState,
        onSuccess = { subscriptions ->

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                state = pullToRefreshState,
                onRefresh = { viewModel.refresh() }
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Text("Mes Abonnements", style = MaterialTheme.typography.headlineMedium)

                    var activeTab by remember { mutableStateOf("users") }

                    Spacer(modifier = Modifier.height(8.dp))

                    TabRow(selectedTabIndex = when (activeTab) {
                        "users" -> 0
                        "books" -> 1
                        else -> 2
                    }) {
                        Tab(selected = activeTab == "users", onClick = { activeTab = "users" }, text = { Text("Utilisateurs") })
                        Tab(selected = activeTab == "books", onClick = { activeTab = "books" }, text = { Text("Livres") })
                        Tab(selected = activeTab == "collections", onClick = { activeTab = "collections" }, text = { Text("Collections") })
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    when (activeTab) {
                        "users" -> subscriptions?.followedUsers?.let { UserList(it, avController) }
                        "books" -> subscriptions?.followedBooks?.let { BookList(it, avController) }
                        "collections" -> subscriptions?.followedCollections?.let { CollectionList(it, avController) }
                        else -> {}
                    } ?: run {
                        Text("No subscriptions available.")
                    }
                }
            }
        }
    )


    errorMessage?.let { message ->
        Text(text = "Error: $message", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(8.dp))
    }

    if (subscriptionsState == null && errorMessage == null) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
        }
    }
}


@Composable
fun UserList(users: List<FollowUserDetailsDTO>, avController: NavController) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(users) { user ->
            Card(
                modifier = Modifier.fillMaxWidth()
                    .padding(8.dp)
                    .clickable { avController.navigate("user_detail/${user.id}") },
                elevation = CardDefaults.cardElevation(4.dp)

            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = user.username, style = MaterialTheme.typography.titleMedium)
                    Text(text = "${user.firstname} ${user.lastname}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun BookList(books: List<BookDetailsDTO>, avController: NavController) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(8.dp) ,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(books.size) { index ->
            val book = books[index]
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(0.dp)
                    .clickable { avController.navigate("book_detail/${book.id}") },
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Text(
                        text = book.author.name,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    book.cover?.let {
                        BookImageComponent(book.cover, 100)
                    }
                }
            }
        }
    }
}

@Composable
fun CollectionList(collections: List<CollectionDTO>, avController: NavController) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(collections) { collection ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(8.dp)
                    .clickable { avController.navigate("collection_detail/${collection.id}") },
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = collection.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (collection.visible) "Publique" else "Privée",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Owner: ${collection.owner ?: "No Owner"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}