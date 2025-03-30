package fr.uge.booqin.screen.collection

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.collection.CollectionDetailsInMyCollectionsDTO
import fr.uge.booqin.navigation.Screen
import fr.uge.booqin.utils.api.ApiResponseHandler
import fr.uge.booqin.viewmodel.collection.MyCollectionsViewModel

@Composable
fun MyCollectionsScreen(navController: NavController) {
    val viewModel: MyCollectionsViewModel = viewModel()
    val context = LocalContext.current
    val collectionsState by viewModel.collectionsState.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var currentCollectionToEdit by remember { mutableStateOf<CollectionDetailsInMyCollectionsDTO?>(null) }
    var activeTab by remember { mutableStateOf("all") }

    LaunchedEffect(Unit) {
        viewModel.fetchCollections(context)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_collection))
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            Text(
                text = stringResource(R.string.my_collections),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(16.dp)
            )

            TabRow(selectedTabIndex = when (activeTab) {
                "all" -> 0
                "public" -> 1
                else -> 2
            }) {
                Tab(
                    selected = activeTab == "all",
                    onClick = { activeTab = "all" },
                    text = { Text(stringResource(R.string.all_tab)) }
                )
                Tab(
                    selected = activeTab == "public",
                    onClick = { activeTab = "public" },
                    text = { Text(stringResource(R.string.public_tab)) }
                )
                Tab(
                    selected = activeTab == "private",
                    onClick = { activeTab = "private" },
                    text = { Text(stringResource(R.string.private_tab)) }
                )
            }

            ApiResponseHandler(
                response = collectionsState,
                onSuccess = { collectionsResponse ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        // Mes collections
                        if (collectionsResponse.collections.any {
                                activeTab == "all" ||
                                        (activeTab == "public" && it.visible) ||
                                        (activeTab == "private" && !it.visible)
                            }) {
                            item {
                                Text(
                                    text = stringResource(R.string.my_collections_section),
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                            items(collectionsResponse.collections.filter {
                                when (activeTab) {
                                    "all" -> true
                                    "public" -> it.visible
                                    else -> !it.visible
                                }
                            }) { collection ->
                                CollectionItem(
                                    collection = collection,
                                    type = CollectionType.OWNED,
                                    onEditClick = {
                                        currentCollectionToEdit = collection
                                        showEditDialog = true
                                    },
                                    onDeleteClick = {
                                        collection.id?.let { id ->
                                            viewModel.deleteCollection(context, id)
                                        }
                                    },
                                    onClick = {
                                        collection.id?.let { id ->
                                            //navController.navigate("collection_detail/$id?isFollowed=false")
                                            navController.navigate(Screen.CollectionDetail.createRoute(id))
                                        }
                                    }
                                )
                            }
                        }

                        // Collections suivies
                        if (collectionsResponse.userFollowedCollections.any {
                                activeTab == "all" ||
                                        (activeTab == "public" && it.visible) ||
                                        (activeTab == "private" && !it.visible)
                            }) {
                            item {
                                Text(
                                    text = stringResource(R.string.followed_collections_section),
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                            items(collectionsResponse.userFollowedCollections.filter {
                                when (activeTab) {
                                    "all" -> true
                                    "public" -> it.visible
                                    else -> !it.visible
                                }
                            }) { collection ->
                                CollectionItem(
                                    collection = collection,
                                    type = CollectionType.FOLLOWED,
                                    onEditClick = null,
                                    onDeleteClick = null,
                                    onClick = {
                                        collection.id?.let { id ->
                                            //navController.navigate("collection_detail/$id?isFollowed=true")
                                            navController.navigate(Screen.CollectionDetail.createRoute(id, isFollowed = true))
                                        }
                                    }
                                )
                            }
                        }

                        // Collection Liked
                        collectionsResponse.likedCollection?.let { likedCollection ->
                            if (activeTab == "all" ||
                                (activeTab == "public" && likedCollection.visible) ||
                                (activeTab == "private" && !likedCollection.visible)) {
                                item {
                                    Text(
                                        text = stringResource(R.string.liked_collection_section),
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                                item {
                                    CollectionItem(
                                        collection = likedCollection,
                                        type = CollectionType.LIKED,
                                        onEditClick = null,
                                        onDeleteClick = null,
                                        onClick = {
                                            likedCollection.id?.let { id ->
                                                //navController.navigate("collection_detail/$id?isFollowed=false")
                                                navController.navigate(Screen.CollectionDetail.createRoute(id))
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            )
        }
    }

    if (showCreateDialog) {
        CollectionFormDialog(
            title = stringResource(R.string.create_collection_title),
            initialTitle = "",
            initialDescription = "",
            initialVisibility = true,
            onDismiss = { showCreateDialog = false },
            onSubmit = { title, description, visible ->
                viewModel.createCollection(context, title, description, visible)
                showCreateDialog = false
            }
        )
    }

    currentCollectionToEdit?.let { collection ->
        if (showEditDialog && collection.id != null) {
            CollectionFormDialog(
                title = stringResource(R.string.edit_collection_title),
                initialTitle = collection.title,
                initialDescription = collection.description ?: "",
                initialVisibility = collection.visible,
                onDismiss = { showEditDialog = false },
                onSubmit = { title, description, visible ->
                    viewModel.updateCollection(
                        context,
                        collection.id,
                        title,
                        description,
                        visible
                    )
                    showEditDialog = false
                }
            )
        }
    }
}

enum class CollectionType { OWNED, FOLLOWED, LIKED }

@Composable
fun CollectionItem(
    collection: CollectionDetailsInMyCollectionsDTO,
    type: CollectionType,
    onEditClick: (() -> Unit)?,
    onDeleteClick: (() -> Unit)?,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = collection.title,
                    style = MaterialTheme.typography.titleMedium
                )

                when (type) {
                    CollectionType.FOLLOWED -> Badge(text = stringResource(R.string.followed_badge))
                    CollectionType.LIKED -> Badge(text = stringResource(R.string.liked_badge))
                    else -> {}
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = collection.description ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Text(
                        text = if (collection.visible) stringResource(R.string.public_collection)
                        else stringResource(R.string.private_collection),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (type == CollectionType.OWNED) {
                    Row {
                        IconButton(onClick = { onEditClick?.invoke() }) {
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = stringResource(R.string.edit_collection)
                            )
                        }
                        IconButton(onClick = { onDeleteClick?.invoke() }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.delete_collection)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Badge(text: String) {
    Box(
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.small
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionFormDialog(
    title: String,
    initialTitle: String,
    initialDescription: String,
    initialVisibility: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, Boolean) -> Unit
) {
    var titleState by remember { mutableStateOf(initialTitle) }
    var descriptionState by remember { mutableStateOf(initialDescription) }
    var visibilityState by remember { mutableStateOf(initialVisibility) }
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            TextField(
                value = titleState,
                onValueChange = { titleState = it },
                label = { Text(stringResource(R.string.title)) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            TextField(
                value = descriptionState,
                onValueChange = { descriptionState = it },
                label = { Text(stringResource(R.string.description)) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.visibility))
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { visibilityState = true },
                    enabled = !visibilityState
                ) {
                    Text(stringResource(R.string.visibility_public))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { visibilityState = false },
                    enabled = visibilityState
                ) {
                    Text(stringResource(R.string.visibility_private))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    onSubmit(titleState, descriptionState, visibilityState)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.validate))
            }
        }
    }
}