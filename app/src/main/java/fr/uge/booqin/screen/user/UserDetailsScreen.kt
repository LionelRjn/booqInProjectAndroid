package fr.uge.booqin.screen.user

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.model.collection.CollectionDTO
import fr.uge.booqin.model.user.UserDetailsDTO
import fr.uge.booqin.model.user.UserProfileUiState
import fr.uge.booqin.viewmodel.user.CenterLoading
import fr.uge.booqin.viewmodel.user.UserDetailsViewModel
import fr.uge.booqin.viewmodel.user.UserDetailsViewModelFactory

@Composable
fun UserDetailsScreen(
    userId: Long,
    navController: NavController
) {
    val viewModel: UserDetailsViewModel = viewModel(
        factory = UserDetailsViewModelFactory()
    )
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(userId) {
        viewModel.loadUserProfile(userId)
    }

    when (val state = uiState) {
        is UserProfileUiState.Loading -> CenterLoading()
        is UserProfileUiState.Success -> UserProfileContent(
            user = state.user,
            onFollowClick = { viewModel.toggleFollow(userId) },
            navController = navController
        )
        is UserProfileUiState.Error -> ApiResponseGenericError(state.message)
    }
}

@Composable
private fun UserProfileContent(
    user: UserDetailsDTO,
    onFollowClick: () -> Unit,
    navController: NavController
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                ProfileHeader(user, onFollowClick)
                Spacer(Modifier.height(24.dp))
                PublicCollectionsSection(user, navController)
            }
        }
    }
}
@Composable
private fun ProfileHeader(user: UserDetailsDTO, onFollowClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = null,
                modifier = Modifier.size(96.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = user.username,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (user.showFollowButton != "No Button") {
                Spacer(Modifier.height(16.dp))
                FollowButton(
                    isFollowing = user.isFollowing,
                    onClick = onFollowClick
                )
            }
        }
    }
}

@Composable
private fun FollowButton(isFollowing: Boolean, onClick: () -> Unit) {
    val buttonText = if (isFollowing) "Se désabonner" else "S'abonner"

    FilledTonalButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(0.6f),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = if (isFollowing) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Text(buttonText, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun PublicCollectionsSection(user: UserDetailsDTO, navController: NavController) {
    val publicCollections = user.collections.filter { it.visible }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Nombre de collections publiques: ${publicCollections.size}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.heightIn(max = 400.dp)
        ) {
            items(publicCollections) { collection ->
                CollectionCardItem(collection, navController)
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun CollectionCardItem(collection: CollectionDTO, navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = { navController.navigate("collection/${collection.id}") },
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Text(
            text = collection.title,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}