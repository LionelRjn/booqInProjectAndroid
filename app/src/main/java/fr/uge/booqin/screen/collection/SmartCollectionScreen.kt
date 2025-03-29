package fr.uge.booqin.screen.collection

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.collection.SmartCollectionCriteria
import fr.uge.booqin.model.collection.SmartCollectionResult
import fr.uge.booqin.viewmodel.collection.SmartCollectionViewModel


@Composable
fun SmartCollectionScreen(navController: NavController, viewModel: SmartCollectionViewModel = viewModel()) {
    val context = LocalContext.current
    val creationResult by viewModel.creationResult.collectAsState()

    when(creationResult) {
        is ApiResponse.Loading -> {} // Do nothing since its base case
        is ApiResponse.Error<*> -> {
            Text("${stringResource(R.string.error)} : ${(creationResult as ApiResponse.Error<*>).message}")
        }
        is ApiResponse.Success -> {
            val success = (creationResult as ApiResponse.Success<SmartCollectionResult>).data.success
            if (success) {
                Toast.makeText(context, stringResource(R.string.smartcollection_creation_success), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, stringResource(R.string.smartcollection_creation_failure), Toast.LENGTH_SHORT).show()
            }
        }
    }

    SmartCollectionForm {viewModel.createSmartCollection(context, it)}

}

@Preview
@Composable
fun SmartCollectionFormPreview() {
    SmartCollectionForm {  }
}

@Composable
fun SmartCollectionForm(onSubmit: (SmartCollectionCriteria) -> Unit) {

    var collectionName by remember { mutableStateOf<String>("") }
    var title by remember { mutableStateOf<String?>(null) }
    var authorName by remember { mutableStateOf<String?>(null) }
    var publishedBefore by remember { mutableStateOf<Int?>(null) }
    var publishedAfter by remember { mutableStateOf<Int?>(null) }
    var publisher by remember { mutableStateOf<String?>(null) }
    var category by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
    ) {
        if (collectionName.isBlank()) {
            item {
                Text(text = stringResource(R.string.smartcollection_name_required), color = Color.Red)
            }
        }

        item {
            FormValidationText(title, authorName, publisher, category, publishedAfter, publishedBefore)
        }
        item {
            OutlinedTextField(
                value = collectionName,
                onValueChange = { collectionName = it },
                label = { Text(stringResource(R.string.smartcollection_name)) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
        item {
            OutlinedTextField(
                value = title?: "",
                onValueChange = { title = it },
                label = { Text(stringResource( R.string.smartcollection_title)) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
        item {
            OutlinedTextField(
                value = authorName ?: "",
                onValueChange = { authorName = it },
                label = { Text(stringResource(R.string.smartcollection_author_name)) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
        item {
            OutlinedTextField(
                value = publishedBefore?.toString() ?: "",
                onValueChange = { publishedBefore = it.toIntOrNull() },
                label = { Text(stringResource(R.string.smartcollection_published_before)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
        item {
            OutlinedTextField(
                value = publishedAfter?.toString() ?: "",
                onValueChange = { publishedAfter = it.toIntOrNull() },
                label = { Text(stringResource(R.string.smartcollection_published_after)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
        item {
            OutlinedTextField(
                value = publisher ?: "",
                onValueChange = { publisher = it },
                label = { Text(stringResource(R.string.smartcollection_publisher)) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
        item {
            OutlinedTextField(
                value = category ?: "",
                onValueChange = { category = it },
                label = { Text(stringResource(R.string.smartcollection_category)) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
        item {
            Button(
                enabled = isFormValid(title, authorName, publisher, category, publishedBefore, publishedAfter),
                onClick = {
                    val criteria = SmartCollectionCriteria(
                        collectionName = collectionName,
                        title = title,
                        authorName = authorName,
                        publishedBefore = publishedBefore,
                        publishedAfter = publishedAfter,
                        publisher = publisher,
                        category = category
                    )
                    onSubmit(criteria)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.smartcollection_submit))
            }
        }
    }
}

@Composable
fun FormValidationText(title: String?, authorName: String?, publisher: String? ,category: String?, publishedAfter: Int?, publishedBefore: Int?) {
    val atLeastOne = isAtLeastOneCriterionValid(title, authorName, publisher, category)
    if (!atLeastOne && publishedAfter == null && publishedBefore == null) {
        Text(stringResource(R.string.smartcollection_errors_atLeastOneCriterion), color = Color.Red)
    }
    else if (!atLeastOne && !datesAreValid(publishedBefore, publishedAfter)) {
        Text(stringResource(R.string.smartcollection_errors_datesInvalid), color = Color.Red)
    }
}

private fun isFormValid(title: String?, authorName: String?, publisher: String? ,category: String?, publishedBefore: Int?, publishedAfter: Int?): Boolean {
    val atLeastOne = isAtLeastOneCriterionValid(title, authorName, publisher, category)
    if (!atLeastOne && publishedAfter == null && publishedBefore == null) {
        return false
    }
    else if (!atLeastOne && !datesAreValid(publishedBefore, publishedAfter)) {
        return false
    }
    return true;
}

private fun isTitleCriterionValid(title: String?): Boolean {
    return !title.isNullOrBlank()
}

private fun isAuthorNameCriterionValid(authorName: String?): Boolean {
    return !authorName.isNullOrBlank()
}

private fun isPublisherCriterionValid(publisher: String?): Boolean {
    return !publisher.isNullOrBlank()
}

private fun isCategoriesNameCriterionValid(category: String?): Boolean {
    return !category.isNullOrBlank()
}

private fun isAtLeastOneCriterionValid(title: String?, authorName: String?, publisher: String? ,category: String?): Boolean {
    return isTitleCriterionValid(title) || isAuthorNameCriterionValid(authorName) ||
            isPublisherCriterionValid(publisher) || isCategoriesNameCriterionValid(category)
}

private fun datesAreValid(publishedBefore: Int?, publishedAfter: Int?): Boolean {
    if (publishedBefore != null) {
        return if (publishedAfter != null) {
            publishedBefore > publishedAfter
        } else {
            publishedBefore > 0
        }
    }
    if (publishedAfter != null) {
        return publishedAfter > 0
    }
    return false
}