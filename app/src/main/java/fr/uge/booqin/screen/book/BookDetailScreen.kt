package fr.uge.booqin.screen.book

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import fr.uge.booqin.R
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.book.BookResponse
import fr.uge.booqin.model.book.CategoryDetails
import fr.uge.booqin.utils.action.ActionButton
import fr.uge.booqin.utils.api.ApiResponseHandler
import fr.uge.booqin.utils.book.BookImageComponent
import fr.uge.booqin.viewmodel.book.BookDetailViewModel

@Composable
fun BookDetailScreen(
    navController: NavHostController,
    bookId: Long,
    viewModel: BookDetailViewModel = viewModel()
) {
    val context = LocalContext.current
    val bookResponse by viewModel.bookResponse.collectAsState()
    val loanResponse by viewModel.loanResponse.collectAsState()
    val queueResponse by viewModel.queueResponse.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchBookById(context, bookId)
    }

    ApiResponseHandler(
        response = bookResponse,
        onSuccess = { book ->
            BookDetailContent(
                bookResponse = book,
                onAddToCart = {
                    viewModel.addToCart(context, bookId)
                    Toast.makeText(context, "Added to Cart !", Toast.LENGTH_SHORT).show()
                },
                onLendBook = {
                    viewModel.lendBook(context, bookId, it)
                },
                onRegisterQueue = {
                    viewModel.registerInQueue(context, bookId)
                },
                onFollowClick = { viewModel.toggleFollow(context, bookId) }
            )
        }
    )

    ApiResponseHandler(
        response = loanResponse,
        onSuccess = {
            viewModel.resetLendResponse()
            navController.navigate(Screen.ToLend.route) {
                popUpTo(Screen.BookDetail.createRoute(bookId)) {
                    inclusive = false
                }
            }
        }
    )

    ApiResponseHandler(
        response = queueResponse,
        onSuccess = {
            viewModel.resetQueueResponse()
        }
    )
}

@Composable
fun BookDetailContent(
    bookResponse: BookResponse,
    onAddToCart: (Long) -> Unit,
    onLendBook: (Int) -> Unit,
    onFollowClick: () -> Unit = {},
    onRegisterQueue: (Long) -> Unit = {},
) {
    val book = bookResponse.book
    LazyColumn( // Allows vertical scrolling, but cover image continues to be decoded instead of being cached (see log)
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BookImageComponent(book.cover, 200)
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

        item {
            if (bookResponse.followText != "No Button") {
                Column {
                    Spacer(Modifier.height(16.dp))
                    FollowButton(
                        isFollowing = bookResponse.isFollowing,
                        onClick = onFollowClick
                    )
                }
            }
        }

        if (RetrofitClient.isAuthenticated()) {
            item {
                if (bookResponse.book.availableCopies > 0) {
                        ActionButton(
                            onClick = { onAddToCart(book.id) },
                            icon = Icons.Default.ShoppingCart,
                            text = stringResource(R.string.book_detail_add_to_cart),
                            contentDescription = stringResource(R.string.book_detail_add_to_cart),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        )
                } else {
                    val (text, icon) =
                        if (book.registeredInQueue)
                            stringResource(R.string.book_detail_unnotify) to Icons.Default.NotificationsOff
                        else
                            stringResource(R.string.book_detail_notify) to Icons.Default.Notifications
                    ActionButton(
                        onClick = { onRegisterQueue(book.id) },
                        icon = icon,
                        text = text,
                        contentDescription = text,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    )
                }
            }

            item {
                LoanQuantitySelector(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    onQuantitySelected = {
                        onLendBook(it)
                    }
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

@Composable
fun LoanQuantitySelector(
    modifier: Modifier = Modifier,
    onQuantitySelected: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedQuantity by remember { mutableStateOf<Int?>(null) }

    Box(modifier = modifier) {
        Button(
            onClick = { expanded = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 4.dp,
                pressedElevation = 8.dp
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.MenuBook,
                    contentDescription = stringResource(R.string.book_detail_lend_button_initial),
                )

                val buttonText = selectedQuantity?.let { quantity ->
                    pluralStringResource(
                        R.plurals.book_detail_lend_button_selected_quantity,
                        quantity,
                        quantity
                    )
                } ?: stringResource(R.string.book_detail_lend_button_initial)
                Text(
                    text = buttonText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 400.dp)
        ) {
            Column(
                modifier = Modifier
                    .heightIn(max = 300.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                (1..100).forEach { quantity ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                "$quantity ${pluralStringResource(R.plurals.quantity, quantity, quantity)}"
                            )
                        },
                        onClick = {
                            selectedQuantity = quantity
                        }
                    )
                }
            }

            if (selectedQuantity != null) {
                HorizontalDivider()
                Button(
                    onClick = {
                        selectedQuantity?.let { onQuantitySelected(it) }
                        expanded = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 2.dp,
                        pressedElevation = 6.dp
                    )
                ) {
                    Text(
                        text = stringResource(R.string.book_detail_lend_confirm),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}




