package fr.uge.booqin.screen.notification

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.notification.NotificationDTO
import fr.uge.booqin.viewmodel.notification.NotificationViewModel
import fr.uge.booqin.viewmodel.user.CenterLoading
import fr.uge.booqin.viewmodel.user.ErrorMessage

@Composable
fun NotificationScreen(viewModel: NotificationViewModel = viewModel()) {
    val notificationState by viewModel.notifications.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Notifications",
                style = MaterialTheme.typography.headlineSmall
            )

            Button(
                onClick = { viewModel.deleteAllNotifications() },
                enabled = notificationState is ApiResponse.Success &&
                        (notificationState as ApiResponse.Success).data.isNotEmpty()
            ) {
                Text("Clear All")
            }
        }

        when (notificationState) {
            is ApiResponse.Loading -> CenterLoading()
            is ApiResponse.Success -> NotificationList(
                notifications = (notificationState as ApiResponse.Success).data,
                onDelete = { viewModel.deleteNotification(it) }
            )
            is ApiResponse.Error<*> -> ErrorMessage((notificationState as ApiResponse.Error<*>).message)
            else -> {}
        }
    }
}

@Composable
private fun NotificationList(
    notifications: List<NotificationDTO>,
    onDelete: (Long) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(notifications) { notification ->
            NotificationItem(
                notification = notification,
                onDelete = { onDelete(notification.id) }
            )
            Divider()
        }
    }
}

@Composable
private fun NotificationItem(
    notification: NotificationDTO,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = notification.content,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = notification.createdAt.toString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete"
            )
        }
    }
}