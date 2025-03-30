package fr.uge.booqin.screen.collection

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.collection.*
import fr.uge.booqin.model.comment.CommentDTO
import fr.uge.booqin.model.comment.CommentRepliesDTO
import fr.uge.booqin.model.vote.VoteResponseDTO
import fr.uge.booqin.utils.action.ActionButton
import fr.uge.booqin.utils.api.ApiResponseHandler
import fr.uge.booqin.utils.book.BookImageComponent
import fr.uge.booqin.utils.comment.TimeUtils
import fr.uge.booqin.viewmodel.collection.CollectionDetailViewModel

@Composable
fun CollectionDetailScreen(
    navController: NavController,
    collectionId: Long,
    isFollowed: Boolean,
    viewModel: CollectionDetailViewModel = viewModel()
) {
    val context = LocalContext.current
    val collectionDetails by viewModel.collectionDetails.collectAsState()
    val voteResult by viewModel.voteResult.collectAsState()
    val commentVoteResult by viewModel.commentVoteResult.collectAsState()
    val deleteResult by viewModel.deleteResult.collectAsState()
    val removeBookResult by viewModel.removeBookResult.collectAsState()
    val addCommentResult by viewModel.addCommentResult.collectAsState()
    val removeCommentResult by viewModel.removeCommentResult.collectAsState()
    val commentReplies by viewModel.commentReplies.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchCollectionDetails(context, collectionId, isFollowed)
    }

    LaunchedEffect(deleteResult) {
        deleteResult?.let { response ->
            when (response) {
                is ApiResponse.Success -> {
                    val redirectUrl = response.data["redirectUrl"] ?: "my_collections"
                    navController.navigate(redirectUrl) {
                        popUpTo("collection_detail/$collectionId") { inclusive = true }
                    }
                }
                is ApiResponse.Error<*> -> {
                    Toast.makeText(context, response.message, Toast.LENGTH_SHORT).show()
                }

                ApiResponse.Loading -> {
                }
            }
        }
    }

    LaunchedEffect(removeBookResult) {
        removeBookResult?.let { response ->
            if (response is ApiResponse.Error<*>) {
                Toast.makeText(context, response.message, Toast.LENGTH_SHORT).show()
            }
            viewModel.resetRemoveBookResult()
        }
    }

    LaunchedEffect(addCommentResult) {
        addCommentResult?.let { response ->
            if (response is ApiResponse.Error<*>) {
                Toast.makeText(context, response.message, Toast.LENGTH_SHORT).show()
            }
            viewModel.resetAddCommentResult()
        }
    }

    LaunchedEffect(removeCommentResult) {
        removeCommentResult?.let { response ->
            if (response is ApiResponse.Error<*>) {
                Toast.makeText(context, response.message, Toast.LENGTH_SHORT).show()
            }
            viewModel.resetRemoveCommentResult()
        }
    }

    LaunchedEffect(voteResult) {
        voteResult?.let { response ->
            if (response is ApiResponse.Error<*>) {
                Toast.makeText(context, response.message, Toast.LENGTH_SHORT).show()
                viewModel.resetVoteResult()
            }
        }
    }

    LaunchedEffect(commentVoteResult) {
        commentVoteResult?.let { response ->
            if (response is ApiResponse.Error<*>) {
                Toast.makeText(context, response.message, Toast.LENGTH_SHORT).show()
                viewModel.resetCommentVoteResult()
            }
        }
    }

    ApiResponseHandler(
        response = collectionDetails,
        onSuccess = { collection ->
            CollectionDetailContent(
                collection = collection,
                commentReplies = commentReplies,
                onDeleteCollection = {
                    if (collection.isCollectionDeletable) {
                        viewModel.deleteCollection(context, collectionId)
                    }
                },
                onVoteCollection = { voteType ->
                    viewModel.voteForCollection(context, collectionId, voteType)
                },
                onBookClick = { bookId ->
                    navController.navigate("book_detail/$bookId")
                },
                onRemoveBook = { bookId ->
                    viewModel.removeBookFromCollection(context, collectionId, bookId)
                },
                onUserClick = { userId ->
                    navController.navigate("user_detail/$userId")
                },
                onAddComment = { content, parentCommentId ->
                    viewModel.addComment(context, collectionId, content, parentCommentId)
                },
                onGetReplies = { commentId ->
                    viewModel.getCommentReplies(context, commentId)
                },
                onVoteComment = { commentId, voteType ->
                    viewModel.voteForComment(context, commentId, voteType)
                },
                onRemoveComment = { commentId ->
                    viewModel.removeComment(context, collectionId, commentId)
                },
                onFollowClick = { viewModel.toggleFollow(context, collectionId) },
                voteResult = voteResult,
                commentVoteResult = commentVoteResult,
                navController = navController
            )
        }
    )
}

@Composable
fun CollectionDetailContent(
    collection: CollectionDetailsResponseDTO,
    commentReplies: Map<Long, ApiResponse<CommentRepliesDTO>>,
    onDeleteCollection: () -> Unit,
    onVoteCollection: (VoteType) -> Unit,
    onBookClick: (Long) -> Unit,
    onRemoveBook: (Long) -> Unit,
    onUserClick: (Long) -> Unit,
    onAddComment: (String, Long?) -> Unit,
    onGetReplies: (Long) -> Unit,
    onVoteComment: (Long, VoteType) -> Unit,
    onRemoveComment: (Long) -> Unit,
    onFollowClick: () -> Unit,
    voteResult: ApiResponse<VoteResponseDTO>?,
    commentVoteResult: ApiResponse<VoteResponseDTO>?,
    navController: NavController
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            CollectionHeader(
                collection = collection,
                onDeleteCollection = onDeleteCollection,
                onVoteCollection = onVoteCollection,
                onUserClick = onUserClick,
                voteResult = voteResult
            )
        }

        if (RetrofitClient.isAuthenticated()) {
            item {
                val (text, icon) =
                    if (collection.isFollowing)
                        stringResource(R.string.unsubscribe) to Icons.Default.PersonRemove
                    else
                        stringResource(R.string.subscribe) to Icons.Default.PersonAdd
                ActionButton(
                    onClick = { onFollowClick() },
                    icon = icon,
                    text = text,
                    contentDescription = text,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        if (collection.books.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.collection_books),
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(collection.books.chunked(2)) { rowBooks ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowBooks.forEach { book ->
                        BookInCollectionItem(
                            book = book,
                            editable = collection.editable,
                            onBookClick = { onBookClick(book.id) },
                            onRemoveBook = { onRemoveBook(book.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        item {
            CommentSection(
                comments = collection.comments,
                commentReplies = commentReplies,
                onAddComment = { content -> onAddComment(content, null) },
                onGetReplies = onGetReplies,
                onVoteComment = onVoteComment,
                onRemoveComment = onRemoveComment,
                onReplyComment = { commentId, content ->
                    onAddComment(content, commentId)
                },
                commentVoteResult = commentVoteResult
            )
        }
    }
}

@Composable
fun CollectionHeader(
    collection: CollectionDetailsResponseDTO,
    onDeleteCollection: () -> Unit,
    onVoteCollection: (VoteType) -> Unit,
    onUserClick: (Long) -> Unit,
    voteResult: ApiResponse<VoteResponseDTO>?
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = collection.title,
                style = MaterialTheme.typography.headlineMedium
            )

            if (collection.isCollectionDeletable) {
                IconButton(onClick = onDeleteCollection) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.delete_collection)
                    )
                }
            }
        }

        collection.user?.let { user ->
            Text(
                text = "Créé par ${user.username}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .clickable { onUserClick(user.id) }
                    .padding(vertical = 4.dp)
            )
        }

        Text(
            text = if (collection.visible) "Publique" else "Privée",
            style = MaterialTheme.typography.bodySmall,
            color = if (collection.visible) Color.Green else Color.Red
        )

        collection.description?.let { description ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        VoteSection(
            upVotes = collection.upVotes,
            downVotes = collection.downVotes,
            userVote = collection.userVote,
            onVote = onVoteCollection,
            voteResult = voteResult
        )
    }
}

@Composable
fun VoteSection(
    upVotes: Int,
    downVotes: Int,
    userVote: VoteType?,
    onVote: (VoteType) -> Unit,
    voteResult: ApiResponse<VoteResponseDTO>?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        VoteButton(
            count = upVotes,
            icon = Icons.Default.ThumbUp,
            isSelected = userVote == VoteType.UPVOTE,
            onClick = { onVote(VoteType.UPVOTE) }
        )

        VoteButton(
            count = downVotes,
            icon = Icons.Default.ThumbDown,
            isSelected = userVote == VoteType.DOWNVOTE,
            onClick = { onVote(VoteType.DOWNVOTE) }
        )

        voteResult?.let { response ->
            if (response is ApiResponse.Error<*>) {
                Text(
                    text = response.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun VoteButton(
    count: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val buttonColor = if (isSelected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = buttonColor
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = count.toString(),
            color = buttonColor
        )
    }
}

@Composable
fun BookInCollectionItem(
    book: BookInCollectionDTO,
    editable: Boolean,
    onBookClick: () -> Unit,
    onRemoveBook: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.clickable(onClick = onBookClick)) {
        Column {
            BookImageComponent(
                cover = book.coverImage,
                size = 150,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Text(
                text = book.title,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(8.dp)
            )

            if (editable) {
                IconButton(
                    onClick = onRemoveBook,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.remove_book)
                    )
                }
            }
        }
    }
}

@Composable
fun CommentSection(
    comments: List<CommentDTO>,
    commentReplies: Map<Long, ApiResponse<CommentRepliesDTO>>,
    onAddComment: (String) -> Unit,
    onGetReplies: (Long) -> Unit,
    onVoteComment: (Long, VoteType) -> Unit,
    onRemoveComment: (Long) -> Unit,
    onReplyComment: (Long, String) -> Unit,
    commentVoteResult: ApiResponse<VoteResponseDTO>?
) {
    var newComment by remember { mutableStateOf("") }

    Column {
        Text(
            text = stringResource(R.string.comments),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        TextField(
            value = newComment,
            onValueChange = { newComment = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.add_comment_placeholder)) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(
                onSend = {
                    if (newComment.isNotBlank()) {
                        onAddComment(newComment)
                        newComment = ""
                    }
                }
            ),
            trailingIcon = {
                if (newComment.isNotBlank()) {
                    IconButton(
                        onClick = {
                            onAddComment(newComment)
                            newComment = ""
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = stringResource(R.string.send_comment)
                        )
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        comments.forEach { comment ->
            CommentItem(
                comment = comment,
                onVote = { voteType -> onVoteComment(comment.id, voteType) },
                onRemove = { onRemoveComment(comment.id) },
                onReply = { content -> onReplyComment(comment.id, content) },
                commentVoteResult = commentVoteResult
            )

            // afficher les réponses
            commentReplies[comment.id]?.let { repliesResponse ->
                when (repliesResponse) {
                    is ApiResponse.Success -> {
                        repliesResponse.data.replies.forEach { reply ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(modifier = Modifier.padding(start = 32.dp)) {
                                CommentItem(
                                    comment = reply,
                                    onVote = { voteType -> onVoteComment(reply.id, voteType) },
                                    onRemove = { onRemoveComment(reply.id) },
                                    onReply = { content -> onReplyComment(reply.id, content) },
                                    commentVoteResult = commentVoteResult
                                )
                            }
                        }
                    }
                    is ApiResponse.Error<*> -> {
                        Text(
                            text = repliesResponse.message,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    is ApiResponse.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    }
                }
            }

            // bouton "N réponses" si non chargées
            if (comment.repliesCount > 0 && !commentReplies.containsKey(comment.id)) {
                TextButton(
                    onClick = { onGetReplies(comment.id) },
                    modifier = Modifier.padding(start = 16.dp)
                ) {
                    Text("${comment.repliesCount} replies")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun CommentItem(
    comment: CommentDTO,
    onVote: (VoteType) -> Unit,
    onRemove: () -> Unit,
    onReply: (String) -> Unit,
    commentVoteResult: ApiResponse<VoteResponseDTO>?
) {
    var showReplyField by remember { mutableStateOf(false) }
    var replyText by remember { mutableStateOf("") }

    val context = LocalContext.current
    val timeAgo = remember(comment.createdAt) {
        TimeUtils.formatTimeAgo(comment.createdAt, context)
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = comment.username,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                if (comment.isDeletable) {
                    IconButton(onClick = onRemove) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.delete_comment)
                        )
                    }
                }
            }

            Text(
                text = comment.content,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Text(
                text = timeAgo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            VoteSection(
                upVotes = comment.upVotes,
                downVotes = comment.downVotes,
                userVote = comment.userVote,
                onVote = onVote,
                voteResult = commentVoteResult
            )

            TextButton(
                onClick = { showReplyField = !showReplyField },
                modifier = Modifier.align(Alignment.Start)
            ) {
                Text(stringResource(R.string.reply))
            }

            if (showReplyField) {
                TextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.write_reply)) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (replyText.isNotBlank()) {
                                onReply(replyText)
                                replyText = ""
                                showReplyField = false
                            }
                        }
                    ),
                    trailingIcon = {
                        if (replyText.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    onReply(replyText)
                                    replyText = ""
                                    showReplyField = false
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = stringResource(R.string.send_reply)
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}