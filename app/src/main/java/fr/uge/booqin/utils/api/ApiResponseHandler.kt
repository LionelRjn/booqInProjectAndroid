package fr.uge.booqin.utils.api

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse

@Composable
fun <T> ApiResponseHandler(
    response: ApiResponse<T>?,
    onSuccess: @Composable (T) -> Unit,
    onError: @Composable (String) -> Unit = { message ->
        Text("${stringResource(R.string.error)} : $message")
    },
    onLoading: @Composable () -> Unit = {
        CircularProgressIndicator(
            modifier = Modifier
                .fillMaxSize()
                .wrapContentSize(Alignment.Center)
        )
    }
) {
    when (response) {
        is ApiResponse.Loading -> onLoading()
        is ApiResponse.Success -> onSuccess(response.data)
        is ApiResponse.Error<*> -> onError(response.message)
        null -> {}
    }
}

/*
Style for the error message ?
Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${stringResource(R.string.error)} : $message",
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyLarge
        )
    }
 */