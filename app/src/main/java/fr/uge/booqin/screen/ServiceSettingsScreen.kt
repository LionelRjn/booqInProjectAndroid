package fr.uge.booqin.screen

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.uge.booqin.R
import fr.uge.booqin.bookapi.googlebooks.getServicePrefs
import fr.uge.booqin.bookapi.googlebooks.isBookScanServiceActive
import fr.uge.booqin.bookapi.googlebooks.toggleBookScanService

@Composable
fun ServiceSettingsScreen(context: Context = LocalContext.current) {
    val (initialAuthorCount, initialIntervalMillis) = context.getServicePrefs()
    var authorCount by rememberSaveable { mutableFloatStateOf(initialAuthorCount.toFloat()) }
    var intervalHours by rememberSaveable { mutableFloatStateOf((initialIntervalMillis / 3600000f)) }
    var isServiceRunning by remember { mutableStateOf(context.isBookScanServiceActive()) }
    var hasChanged by remember { mutableStateOf(false) }

    LaunchedEffect(authorCount, intervalHours) {
        val currentAuthor = initialAuthorCount.toFloat()
        val currentInterval = (initialIntervalMillis / 3600000f)
        hasChanged = authorCount != currentAuthor || intervalHours != currentInterval
    }


    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.service_card_about),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.service_card_infos),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text("${stringResource(R.string.service_author_count_slider)} : ${authorCount.toInt()}")

        Slider(
            value = authorCount,
            onValueChange = { authorCount = it },
            valueRange = 1f..10f,
            steps = 8
        )

        Text("${stringResource(R.string.service_interval_slider)} : ${intervalHours.toInt()}h")

        Slider(
            value = intervalHours,
            onValueChange = { intervalHours = it },
            valueRange = 1f..24f,
            steps = 22
        )

        if (isServiceRunning && hasChanged) {
            Text(
                stringResource(R.string.service_parameters_change),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.service_google_books))
            Switch(
                checked = isServiceRunning,
                onCheckedChange = {
                    isServiceRunning = it
                    val intervalMillis = (intervalHours * 3600 * 1000).toLong()
                    context.toggleBookScanService(it, authorCount.toInt(), intervalMillis)
                    hasChanged = false
                }
            )
        }
    }
}
