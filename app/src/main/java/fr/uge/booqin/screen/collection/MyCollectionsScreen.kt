package fr.uge.booqin.screen.collection

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import fr.uge.booqin.utils.api.ApiResponseHandler
import fr.uge.booqin.viewmodel.collection.MyCollectionsViewModel

@Composable
fun MyCollectionsScreen(navController: NavController) {
    val viewModel: MyCollectionsViewModel = viewModel()
    val context = LocalContext.current
    val collectionsState by viewModel.collectionsState.collectAsState()
    val createCollectionState by viewModel.createCollectionState.collectAsState()
    val deleteCollectionState by viewModel.deleteCollectionState.collectAsState()
    val updateCollectionState by viewModel.updateCollectionState.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var currentCollectionToEdit by remember { mutableStateOf<CollectionDetailsInMyCollectionsDTO?>(null) }
    var activeTab by remember { mutableStateOf("all") }

    var newCollectionTitle by remember { mutableStateOf("") }
    var newCollectionDescription by remember { mutableStateOf("") }
    var newCollectionVisibility by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        viewModel.fetchCollections(context)
    }

    LaunchedEffect(createCollectionState) {
        if (createCollectionState is ApiResponse.Success) {
            showCreateDialog = false
            newCollectionTitle = ""
            newCollectionDescription = ""
            viewModel.resetCreateCollectionState()
        }
    }

    LaunchedEffect(updateCollectionState) {
        if (updateCollectionState is ApiResponse.Success) {
            showEditDialog = false
            currentCollectionToEdit = null
            viewModel.resetUpdateCollectionState()
        }
    }

    LaunchedEffect(deleteCollectionState) {
        if (deleteCollectionState is ApiResponse.Success) {
            viewModel.resetDeleteCollectionState()
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add collection")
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
                    text = { Text("Toutes") }
                )
                Tab(
                    selected = activeTab == "public",
                    onClick = { activeTab = "public" },
                    text = { Text("Publiques") }
                )
                Tab(
                    selected = activeTab == "private",
                    onClick = { activeTab = "private" },
                    text = { Text("Privées") }
                )
            }

            ApiResponseHandler(
                response = collectionsState,
                onSuccess = { collectionsResponse ->
                    val collectionsToShow = when (activeTab) {
                        "all" -> collectionsResponse.collections
                        "public" -> collectionsResponse.collections.filter { it.visible }
                        else -> collectionsResponse.collections.filter { !it.visible }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        items(collectionsToShow) { collection ->
                            CollectionItem(
                                collection = collection,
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
                                        navController.navigate("collection_detail/$id")
                                    }
                                }
                            )
                        }
                    }
                }
            )
        }
    }

    if (showCreateDialog) {
        CollectionFormDialog(
            title = "Créer une collection",
            initialTitle = "",
            initialDescription = "",
            initialVisibility = true,
            onDismiss = { showCreateDialog = false },
            onSubmit = { title, description, visible ->
                viewModel.createCollection(context, title, description, visible)
            }
        )
    }

    currentCollectionToEdit?.let { collection ->
        if (showEditDialog) {

            if (collection.id == null) {
                showEditDialog = false
                return@let
            }

            CollectionFormDialog(
                title = "Modifier la collection",
                initialTitle = collection.title,
                initialDescription = collection.description?: "",
                initialVisibility = collection.visible,
                onDismiss = { showEditDialog = false },
                onSubmit = { title, description, visible ->
                    viewModel.updateCollection(
                        context,
                        collection.id!!,
                        title,
                        description,
                        visible
                    )
                }
            )
        }
    }
}

@Composable
fun CollectionItem(
    collection: CollectionDetailsInMyCollectionsDTO,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = collection.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Row {
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete")
                    }
                }
            }
            Text(
                text = collection.description ?: "",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = if (collection.visible) "Publique" else "Privée",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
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
                label = { Text("Titre") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            TextField(
                value = descriptionState,
                onValueChange = { descriptionState = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Visibilité:")
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { visibilityState = true },
                    enabled = !visibilityState
                ) {
                    Text("Publique")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { visibilityState = false },
                    enabled = visibilityState
                ) {
                    Text("Privée")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    onSubmit(titleState, descriptionState, visibilityState)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Valider")
            }
        }
    }
}