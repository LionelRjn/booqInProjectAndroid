package fr.uge.booqin.screen.follow

import SubscribeRepository
import SubscriptionsViewModel
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import fr.uge.booqin.model.collection.CollectionDTO
import fr.uge.booqin.model.follow.BookDetailsDTO
import fr.uge.booqin.model.follow.FollowUserDetailsDTO

import fr.uge.booqin.utils.book.BookImageComponent

import fr.uge.booqin.viewmodel.follow.SubscriptionsViewModelFactory


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubscriptionsScreen(
    avController: NavController,
    subscribeRepository: SubscribeRepository
) {
    val viewModel: SubscriptionsViewModel = viewModel(factory = SubscriptionsViewModelFactory(subscribeRepository))
    val subscriptions by viewModel.subscriptions.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Mes Abonnements", style = MaterialTheme.typography.headlineMedium)

        // Indicateur de chargement
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.fillMaxWidth().wrapContentWidth())
        }

        // Message d'erreur
        errorMessage?.let { message ->
            Text(text = message, color = MaterialTheme.colorScheme.error)
        }

        // Affichage des abonnements uniquement si les données sont disponibles
        subscriptions?.let { data ->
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
                "users" -> UserList(data.followedUsers, avController)
                "books" -> BookList(data.followedBooks, avController)
                "collections" -> CollectionList(data.followedCollections, avController)
            }
        }
    }
}



@Composable
fun UserList(users: List<FollowUserDetailsDTO>, avController: NavController) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(users) { user ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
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
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(books) { book ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = book.title, style = MaterialTheme.typography.titleMedium)
                    Text(text = book.author?.name ?: "Auteur inconnu", style = MaterialTheme.typography.bodyMedium)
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
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = collection.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (collection.visible) "Publique" else "Privée",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
