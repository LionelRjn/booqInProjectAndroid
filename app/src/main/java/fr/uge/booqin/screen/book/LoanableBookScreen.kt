package fr.uge.booqin.screen.book

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.Page
import fr.uge.booqin.model.book.LoanableBook
import fr.uge.booqin.model.book.LoanableBookStatus
import fr.uge.booqin.navigation.Screen
import fr.uge.booqin.utils.api.ApiResponseHandler
import fr.uge.booqin.utils.book.BookImageComponent
import fr.uge.booqin.utils.dialog.ConfirmDialog
import fr.uge.booqin.viewmodel.book.LoanableBookViewModel

// TODO: LazyPagingItems

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanableBookScreen(
    navController: NavHostController,
    isOwner: Boolean,
    viewModel: LoanableBookViewModel = viewModel(key = if (isOwner) Screen.ToLend.route else Screen.Borrowed.route)
) {
    val context = LocalContext.current
    val pageResponse by viewModel.pageResponse.collectAsState()
    val collectionModification by viewModel.modification.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    var currentPage by rememberSaveable { mutableIntStateOf(0) }
    var currentItemsInPage by rememberSaveable { mutableIntStateOf(0) }
    val state = rememberPullToRefreshState()

    LaunchedEffect(Unit) {
        viewModel.loadPage(context, isOwner, currentPage)
    }

    ApiResponseHandler(
        pageResponse,
        onSuccess = { page ->
            currentItemsInPage = page.content.size
            // https://developer.android.com/develop/ui/compose/components/pull-to-refresh?hl=fr
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                state = state,
                onRefresh = { viewModel.refresh(context, isOwner, currentPage) }
            ) {
                CollectionGrid(
                    isOwner = isOwner,
                    page = page,
                    navController = navController,
                    onStatusChange = {
                        Log.i("onStatusChange", "status change")
                        viewModel.updateStatus(context, it.id)
                    },
                    onDelete = {
                        Log.i("onDelete", "delete")
                        viewModel.deleteBook(context, it.id)
                    },
                    onPrevious = { currentPage--; viewModel.loadPage(context, isOwner, currentPage) },
                    onNext = { currentPage++; viewModel.loadPage(context, isOwner, currentPage) }
                )
            }
        }
    )

    ApiResponseHandler(
        collectionModification,
        onSuccess = {
            viewModel.refreshModificationState()
            // when deleting the only item in the page
            // go back to the previous page
            if (currentItemsInPage == 1 && currentPage > 0) {
                currentPage--
            } else {
                viewModel.loadPage(context, isOwner, currentPage)
            }
        }
    )
}

data class ModalData(
    val title: String,
    val message: String,
    val onConfirm: () -> Unit
)

@Composable
fun CollectionGrid(
    isOwner: Boolean,
    page: Page<LoanableBook>,
    navController: NavHostController,
    onStatusChange: (LoanableBook) -> Unit,
    onDelete: (LoanableBook) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    var modalData by remember { mutableStateOf<ModalData?>(null) }
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text =
            if (isOwner)
                stringResource(R.string.to_lend)
            else
                stringResource(R.string.borrowed),
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            page.content.forEach { book ->
                item {
                    LoanableBookCard(
                        book = book,
                        isOwner = isOwner,
                        onClick = {
                            book.currentLoan?.let {
                                if (isOwner) {
                                    navController.navigate(Screen.ShippingLabelDetail.createRoute(book.currentLoan.id)) {
                                        popUpTo(Screen.ShippingLabelDetail.route) { inclusive = false }
                                    }
                                } else {
                                    navController.navigate(Screen.BorrowingDetail.createRoute(book.currentLoan.id)) {
                                        popUpTo(Screen.BorrowingDetail.route) { inclusive = false }
                                    }
                                }
                            } ?: run {
                                navController.navigate(Screen.BookDetail.createRoute(book.book.id)) {
                                    popUpTo(Screen.BookDetail.route) { inclusive = false }
                                }
                            }
                        },
                        onStatusChange = {
                            modalData = ModalData(
                                title = context.getString(R.string.loanable_book_status_modal_title),
                                message = context.getString(
                                    R.string.loanable_book_status_modal_message,
                                    book.nextStatus.getTranslatedStatus(context)
                                ),
                                onConfirm = { onStatusChange(it) }
                            )
                        },
                        onDelete = {
                            modalData = ModalData(
                                title = context.getString(R.string.loanable_book_delete_modal_title),
                                message = context.getString(R.string.loanable_book_delete_modal_message),
                                onConfirm = { onDelete(it) }
                            )
                        },
                    )
                }
            }
        }

        PaginationControls(
            page = page.page,
            hasNext = page.page + 1 < page.totalPages,
            totalItems = page.totalElements,
            pageSize = page.size,
            onPrevious = { onPrevious() },
            onNext = { onNext() }
        )
    }

    modalData?.let {
        ConfirmDialog(
            title = it.title,
            message = it.message,
            onConfirm = {
                it.onConfirm()
                modalData = null },
            onCancel = { modalData = null }
        )
    }
}

@Composable
fun LoanableBookCard(
    book: LoanableBook,
    isOwner: Boolean,
    onClick: (LoanableBook) -> Unit,
    onStatusChange: (LoanableBook) -> Unit,
    onDelete: (LoanableBook) -> Unit
) {
    val context = LocalContext.current
    Box(
        modifier = Modifier.fillMaxWidth()
            .clickable { onClick(book) }
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BookImageComponent(cover = book.book.cover, size = 100)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = book.book.title,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = book.status.getTranslatedStatus(context),
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    fontStyle = FontStyle.Italic
                )
                book.currentLoan?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isOwner)
                            stringResource(id = R.string.borrowed_by, it.borrower.username)
                        else
                            stringResource(id = R.string.lend_by, book.owner.username),
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                if (book.status.canChangeStatus(isOwner)) {
                    Button(onClick = { onStatusChange(book) }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.change_status))
                    }
                }
            }
        }

        if (isOwner && book.status == LoanableBookStatus.LOANABLE) {
            DeleteIcon(
                modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
            ) {
                onDelete(book)
            }
        }
    }
}

@Composable
fun DeleteIcon(
    modifier: Modifier = Modifier,
    onDelete: () -> Unit
) {
    IconButton(
        onClick = onDelete,
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = stringResource(R.string.delete),
            tint = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
fun PaginationControls(
    page: Int,
    hasNext: Boolean,
    totalItems: Int,
    pageSize: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(page) {
        listState.scrollToItem(0)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.pagination_total_items, totalItems),
            style = MaterialTheme.typography.bodySmall
        )

        if (totalItems > pageSize) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Button(
                    onClick = onPrevious,
                    enabled = page > 0,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.previous_page)
                    )
                }

                Text(
                    text = (page + 1).toString(),
                    style = MaterialTheme.typography.bodyMedium
                )

                Button(
                    onClick = onNext,
                    enabled = hasNext,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.next_page)
                    )
                }
            }
        }
    }
}