package fr.uge.booqin.screen.book

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.book.BookResponse
import fr.uge.booqin.model.book.CategoryDetails
import fr.uge.booqin.viewmodel.book.BookDetailViewModel
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

@Composable
fun BookDetailScreen(
    navController: NavHostController,
    bookId: Long,
    viewModel: BookDetailViewModel = viewModel()
) {
    val context = LocalContext.current
    val bookResponse by viewModel.bookResponse.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchBookById(context, bookId)
    }

    when (bookResponse) {
        is ApiResponse.Loading -> {
            CircularProgressIndicator(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.Center)
            )
        }

        is ApiResponse.Success -> {
            val book = (bookResponse as ApiResponse.Success<BookResponse>).data
            BookDetailContent(book)
        }

        is ApiResponse.Error<*> -> {
            Text("${stringResource(R.string.error)} : ${(bookResponse as ApiResponse.Error<*>).message}")
        }
    }
}

@Composable
fun BookDetailContent(bookResponse: BookResponse) {
    val book = bookResponse.book
    LazyColumn( // Permet le défilement vertical
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            val bitmap = remember(book.cover) { book.cover?.let { decodeBase64Image(it) } }
            bitmap?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = stringResource(R.string.book_detail_cover),
                    modifier = Modifier
                        .size(200.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            } ?: run {
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        stringResource(R.string.book_detail_cover_no_image),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Text(
                text = "${stringResource(R.string.book_detail_author)} : ${book.author.name}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "${stringResource(R.string.book_detail_publisher)} :  ${book.publisher}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "${stringResource(R.string.book_detail_published_year)} : ${book.publishedYear}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "${stringResource(R.string.book_detail_pages)} : ${book.pagesCount}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "${stringResource(R.string.book_detail_isbn_10)} : ${book.isbn10 ?: "N/A"}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "${stringResource(R.string.book_detail_isbn_13)} : ${book.isbn13 ?: "N/A"}",
                style = MaterialTheme.typography.bodySmall
            )
        }

        item {
            Text(
                text = "${stringResource(R.string.book_detail_description)} :\n${book.description ?: ""}",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        item {
            CategoryChips(categories = book.categories)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryChips(categories: Set<CategoryDetails>) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { category ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

const val JPEG_BASE64_HEADER = "data:image/jpeg;base64,"

@OptIn(ExperimentalEncodingApi::class)
fun decodeBase64Image(base64String: String): Bitmap? {
    return try {
        val decodedBytes = Base64.Default.decode(base64String.replaceFirst(JPEG_BASE64_HEADER, ""))
        BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
    } catch (e: IllegalArgumentException) {
        null
    }
}
