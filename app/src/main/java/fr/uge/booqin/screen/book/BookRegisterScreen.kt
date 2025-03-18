package fr.uge.booqin.screen.book

import android.Manifest
import android.Manifest.permission.READ_MEDIA_IMAGES
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil3.compose.rememberAsyncImagePainter
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.book.BookPageID
import fr.uge.booqin.navigation.Screen
import fr.uge.booqin.viewmodel.book.BookRegisterFormViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalPermissionsApi::class)
@Composable
fun BookRegisterScreen(navController: NavHostController, viewModel: BookRegisterFormViewModel = viewModel()) {
    val context = LocalContext.current
    val title by viewModel.bookTitle.collectAsState()
    val author by viewModel.author.collectAsState()
    val publisher by viewModel.publisher.collectAsState()
    val publishedYear by viewModel.publishedYear.collectAsState()
    val pagesCount by viewModel.pagesCount.collectAsState()
    val isbn10 by viewModel.isbn10.collectAsState()
    val isbn13 by viewModel.isbn13.collectAsState()
    val description by viewModel.description.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val formResponse by viewModel.formResponse.collectAsState()
    val errors by viewModel.errors.collectAsState()
    val similarBook by viewModel.similarBook.collectAsState()

    var categoryInput by remember { mutableStateOf("") }

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val imagePermissionState = rememberPermissionState(
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            READ_MEDIA_IMAGES
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    )
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
        viewModel.updateCover(context, uri)
    }

    LaunchedEffect(formResponse) {
        if (formResponse is ApiResponse.Success) {
            val book = (formResponse as ApiResponse.Success<BookPageID>).data
            Log.i("success register", "Book ID: ${book.id}")
            navController.navigate("book_detail/${book.id}") {
                popUpTo(Screen.BookRegisterForm.route) { inclusive = true }
            }
            viewModel.resetFormResponse()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            OutlinedTextField(
                value = title,
                onValueChange = { viewModel.bookTitle.value = it },
                label = { Text(stringResource(R.string.book_detail_title)) },
                isError = errors.containsKey("title"),
                modifier = Modifier.fillMaxWidth()
            )
            if (errors.containsKey("title")) Text(errors["title"]!!.toString(), color = Color.Red)
        }

        item {
            OutlinedTextField(
                value = author,
                onValueChange = { viewModel.author.value = it },
                label = { Text(stringResource(R.string.book_detail_author)) },
                isError = errors.containsKey("author"),
                modifier = Modifier.fillMaxWidth()
            )
            if (errors.containsKey("author")) Text(errors["author"]!!.toString(), color = Color.Red)
        }

        item {
            OutlinedTextField(
                value = publisher,
                onValueChange = { viewModel.publisher.value = it },
                label = { Text(stringResource(R.string.book_detail_publisher)) },
                isError = errors.containsKey("publisher"),
                modifier = Modifier.fillMaxWidth()
            )
            if (errors.containsKey("publisher")) Text(errors["publisher"]!!.toString(), color = Color.Red)
        }

        item {
            OutlinedTextField(
                value = publishedYear,
                onValueChange = { viewModel.publishedYear.value = it },
                label = { Text(stringResource(R.string.book_detail_published_year)) },
                isError = errors.containsKey("publishedYear"),
                modifier = Modifier.fillMaxWidth()
            )
            if (errors.containsKey("publishedYear")) Text(
                errors["publishedYear"]!!.toString(),
                color = Color.Red
            )
        }

        item {
            OutlinedTextField(
                value = pagesCount,
                onValueChange = { viewModel.pagesCount.value = it },
                label = { Text(stringResource(R.string.book_detail_pages)) },
                isError = errors.containsKey("pagesCount"),
                modifier = Modifier.fillMaxWidth()
            )
            if (errors.containsKey("pagesCount")) Text(errors["pagesCount"]!!.toString(), color = Color.Red)
        }

        item {
            OutlinedTextField(
                value = isbn10,
                onValueChange = { viewModel.isbn10.value = it },
                label = { Text(stringResource(R.string.book_detail_isbn_10)) },
                isError = errors.containsKey("isbn10"),
                modifier = Modifier.fillMaxWidth()
            )
            if (errors.containsKey("isbn10")) Text(errors["isbn10"]!!.toString(), color = Color.Red)
        }

        item {
            OutlinedTextField(
                value = isbn13,
                onValueChange = { viewModel.isbn13.value = it },
                label = { Text(stringResource(R.string.book_detail_isbn_13)) },
                isError = errors.containsKey("isbn13"),
                modifier = Modifier.fillMaxWidth()
            )
            if (errors.containsKey("isbn13")) Text(errors["isbn13"]!!.toString(), color = Color.Red)
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = categoryInput,
                    onValueChange = { categoryInput = it },
                    label = { Text(stringResource(R.string.book_form_add_category)) },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        if (categoryInput.isNotBlank()) {
                            viewModel.addCategory(categoryInput)
                            categoryInput = ""
                        }
                    })
                )

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {
                        if (categoryInput.isNotBlank()) {
                            viewModel.addCategory(categoryInput)
                            categoryInput = ""
                        }
                    }
                ) {
                    Text(stringResource(R.string.book_form_add_category_button))
                }
            }
            if (errors.containsKey("categories")) Text(errors["categories"]!!.toString(), color = Color.Red)
        }

        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    CategoryChip(
                        category = category,
                        onRemove = { viewModel.removeCategory(category) }
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = description,
                onValueChange = { viewModel.description.value = it },
                label = { Text(stringResource(R.string.book_detail_description)) },
                isError = errors.containsKey("description"),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                maxLines = 10,
                minLines = 5
            )
            if (errors.containsKey("description")) Text(errors["description"]!!.toString(), color = Color.Red)
        }

        item {
            Button(
                onClick = {
                    if (imagePermissionState.status.isGranted) {
                        imagePickerLauncher.launch("image/*")
                    } else {
                        imagePermissionState.launchPermissionRequest()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.book_form_select_image_button))
            }
            Text(
                text = stringResource(R.string.book_form_resize_image),
                color = Color.Gray,
                fontSize = 12.sp
            )
        }

        if (selectedImageUri != null) {
            item {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = rememberAsyncImagePainter(selectedImageUri),
                        contentDescription = stringResource(R.string.book_form_cover_preview),
                        modifier = Modifier
                            .size(width = 190.dp, height = 310.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Color.Gray, RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )

                    Button(
                        onClick = {
                            selectedImageUri = null
                            viewModel.clearCover()
                        },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(stringResource(R.string.book_form_delete_image_button))
                    }

                    if (errors.containsKey("cover")) Text(errors["cover"]!!.toString(), color = Color.Red)
                }
            }
        }

        similarBook?.let {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp))
                        .clickable {
                            navController.navigate("book_detail/${it.id}") {
                                popUpTo(Screen.BookRegisterForm.route) { inclusive = true }
                            }
                        }
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.book_form_similar_book_exist),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${it.title} - ${it.author} - ${it.publisher}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.book_form_similar_book_see_details),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.submitForm(context) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.book_form_register_button))
            }
        }

        item {
            BookRegisterResponse(formResponse)
        }
    }
}

@Composable
fun CategoryChip(category: String, onRemove: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = category,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color.Red)
                    .clickable { onRemove() },
                contentAlignment = Alignment.Center
            ) {
                Text("X", color = Color.White, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun BookRegisterResponse(bookIdResponse: ApiResponse<BookPageID>?) {
    bookIdResponse?.let { response ->
        when (response) {
            is ApiResponse.Loading -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.book_form_registering), textAlign = TextAlign.Center)
                }
            }

            is ApiResponse.Success -> {
                Text(
                    stringResource(R.string.book_form_success),
                    color = Color.Green,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }

            is ApiResponse.Error<*> -> {
                Text(
                    response.message,
                    color = Color.Red,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
