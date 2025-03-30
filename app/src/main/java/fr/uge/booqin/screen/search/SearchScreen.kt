package fr.uge.booqin.screen.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.search.BookCollectionSearchResult
import fr.uge.booqin.model.search.BookSearchResult
import fr.uge.booqin.model.search.SearchCriteria
import fr.uge.booqin.model.search.SearchResult
import fr.uge.booqin.model.search.UserSearchResult
import fr.uge.booqin.utils.book.BookImageComponent
import fr.uge.booqin.viewmodel.search.SearchViewModel

@Composable
fun SearchScreen(navController: NavController, viewModel: SearchViewModel = viewModel()) {
    val context = LocalContext.current
    val searchResult by viewModel.searchResult.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        SearchBar {criteria, query -> viewModel.search(context, criteria, query)}

        Spacer(modifier = Modifier.height(16.dp))

        when(searchResult) {
            is ApiResponse.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier
                        .fillMaxSize()
                        .wrapContentSize(Alignment.Center)
                )
            }
            is ApiResponse.Error<*> -> {
                Text("${stringResource(R.string.error)} : ${(searchResult as ApiResponse.Error<*>).message}")
            }
            is ApiResponse.Success -> {
                SearchResults((searchResult as ApiResponse.Success<SearchResult>).data,
                    {navController.navigate("book_detail/${it}")},
                    {navController.navigate("collection_detail/${it}")},
                    {navController.navigate("user_detail/${it}")})
            }
        }

    }
}

@Composable
fun SearchBar(onSearch: (SearchCriteria, String) -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    var criteria by remember { mutableStateOf(SearchCriteria.ALL) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CriteriaChooserComponent(criteria) {criteria = it}

        Spacer(modifier = Modifier.width(8.dp))

        TextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.weight(1f),
            placeholder = { Text(stringResource(R.string.searchbar_placeholder)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Rechercher"
                )
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    if (searchQuery.isNotBlank()) {
                        onSearch(criteria, searchQuery)
                    }
                }
            )
        )
    }
}

@Composable
fun CriteriaChooserComponent(criteria: SearchCriteria, onCriteriaSelection: (SearchCriteria) -> Unit) {
    var isDropdownExpanded by remember { mutableStateOf(false) }
    Box {
        Button(
            onClick = { isDropdownExpanded = true },
            modifier = Modifier.width(100.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = criteria.name,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Ouvrir le menu déroulant"
                )
            }
        }
        DropdownMenu(
            expanded = isDropdownExpanded,
            onDismissRequest = { isDropdownExpanded = false }
        ) {
            SearchCriteria.entries.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category.name) },
                    onClick = {
                        onCriteriaSelection(category)
                        isDropdownExpanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun SearchResults(searchResult: SearchResult, onBookClick: (Long) -> Unit, onCollectionClick: (Long) -> Unit, onUserClick: (Long) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        if (searchResult.books.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.search_books),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            items(searchResult.books) { book ->
                BookResultItem(book, onBookClick)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        if (searchResult.collections.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.search_collections),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
            }
            items(searchResult.collections) { collection ->
                CollectionResultItem(collection, onCollectionClick)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        if (searchResult.users.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.search_users),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
            }
            items(searchResult.users) { user ->
                UserResultItem(user, onUserClick)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun BookResultItem(book: BookSearchResult, onBookClick: (Long) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clickable { onBookClick(book.id) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        BookImageComponent(book.cover, 64)

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = book.title,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
fun CollectionResultItem(collection: BookCollectionSearchResult, onCollectionClick: (Long) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onCollectionClick(collection.id) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Collections,
            contentDescription = null,
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = collection.title,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
fun UserResultItem(user: UserSearchResult, onUserClick: (Long) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onUserClick(user.id) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = null,
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = user.username,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}