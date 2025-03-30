package fr.uge.booqin.viewmodel.collection

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.collection.CollectionDetailsResponseDTO
import fr.uge.booqin.model.collection.VoteType
import fr.uge.booqin.model.comment.AddCommentRequest
import fr.uge.booqin.model.comment.CommentDTO
import fr.uge.booqin.model.comment.CommentRepliesDTO
import fr.uge.booqin.model.vote.VoteRequest
import fr.uge.booqin.model.vote.VoteResponseDTO
import fr.uge.booqin.repository.collection.CollectionRepository
import fr.uge.booqin.repository.comment.BookCollectionCommentRepository
import fr.uge.booqin.repository.vote.BookCollectionCommentVoteRepository
import fr.uge.booqin.repository.vote.BookCollectionVoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CollectionDetailViewModel(
    private val collectionRepository: CollectionRepository = CollectionRepository(),
    private val commentRepository: BookCollectionCommentRepository = BookCollectionCommentRepository(),
    private val collectionVoteRepository: BookCollectionVoteRepository = BookCollectionVoteRepository(),
    private val commentVoteRepository: BookCollectionCommentVoteRepository = BookCollectionCommentVoteRepository()
) : ViewModel() {

    private val _collectionDetails = MutableStateFlow<ApiResponse<CollectionDetailsResponseDTO>?>(null)
    val collectionDetails: StateFlow<ApiResponse<CollectionDetailsResponseDTO>?> = _collectionDetails

    private val _commentReplies = MutableStateFlow<Map<Long, ApiResponse<CommentRepliesDTO>>>(emptyMap())
    val commentReplies: StateFlow<Map<Long, ApiResponse<CommentRepliesDTO>>> = _commentReplies

    private val _voteResult = MutableStateFlow<ApiResponse<VoteResponseDTO>?>(null)
    val voteResult: StateFlow<ApiResponse<VoteResponseDTO>?> = _voteResult

    private val _commentVoteResult = MutableStateFlow<ApiResponse<VoteResponseDTO>?>(null)
    val commentVoteResult: StateFlow<ApiResponse<VoteResponseDTO>?> = _commentVoteResult

    private val _deleteResult = MutableStateFlow<ApiResponse<Map<String, String>>?>(null)
    val deleteResult: StateFlow<ApiResponse<Map<String, String>>?> = _deleteResult

    private val _removeBookResult = MutableStateFlow<ApiResponse<Unit>?>(null)
    val removeBookResult: StateFlow<ApiResponse<Unit>?> = _removeBookResult

    private val _addCommentResult = MutableStateFlow<ApiResponse<CommentDTO>?>(null)
    val addCommentResult: StateFlow<ApiResponse<CommentDTO>?> = _addCommentResult

    private val _removeCommentResult = MutableStateFlow<ApiResponse<Unit>?>(null)
    val removeCommentResult: StateFlow<ApiResponse<Unit>?> = _removeCommentResult

    fun fetchCollectionDetails(context: Context, collectionId: Long, isFollowed: Boolean = false) {
        viewModelScope.launch {
            _collectionDetails.value = ApiResponse.Loading
            _collectionDetails.value = if (isFollowed) {
                collectionRepository.getFollowedCollection(context, collectionId)
            } else {
                collectionRepository.getCollection(context, collectionId)
            }
            _commentReplies.value = emptyMap()
        }
    }

    fun voteForCollection(context: Context, collectionId: Long, voteType: VoteType) {
        viewModelScope.launch {
            _voteResult.value = ApiResponse.Loading
            _voteResult.value = collectionVoteRepository.voteCollection(
                context,
                collectionId,
                VoteRequest(voteType)
            )

            (_collectionDetails.value as? ApiResponse.Success)?.data?.let { current ->
                val currentUserVote = current.userVote
                val newUpVotes = when {
                    // clique sur le même vote qu'il avait déjà
                    currentUserVote == voteType -> current.upVotes - if (voteType == VoteType.UPVOTE) 1 else 0
                    //  change de vote
                    currentUserVote == VoteType.DOWNVOTE && voteType == VoteType.UPVOTE -> current.upVotes + 1
                    // déjà voté UP et change pour DOWN
                    currentUserVote == VoteType.UPVOTE && voteType == VoteType.DOWNVOTE -> current.upVotes - 1
                    // nouveau vote UP
                    voteType == VoteType.UPVOTE -> current.upVotes + 1
                    else -> current.upVotes
                }

                val newDownVotes = when {
                    currentUserVote == voteType -> current.downVotes - if (voteType == VoteType.DOWNVOTE) 1 else 0
                    currentUserVote == VoteType.UPVOTE && voteType == VoteType.DOWNVOTE -> current.downVotes + 1
                    currentUserVote == VoteType.DOWNVOTE && voteType == VoteType.UPVOTE -> current.downVotes - 1
                    voteType == VoteType.DOWNVOTE -> current.downVotes + 1
                    else -> current.downVotes
                }

                val newUserVote = if (currentUserVote == voteType) null else voteType

                val updated = current.copy(
                    upVotes = newUpVotes,
                    downVotes = newDownVotes,
                    userVote = newUserVote
                )
                _collectionDetails.value = ApiResponse.Success(updated)
            }
        }
    }

    fun voteForComment(context: Context, commentId: Long, voteType: VoteType) {
        viewModelScope.launch {
            _commentVoteResult.value = ApiResponse.Loading
            _commentVoteResult.value = commentVoteRepository.vote(
                context,
                commentId,
                VoteRequest(voteType)
            )

            (_collectionDetails.value as? ApiResponse.Success)?.data?.let { current ->
                val updatedComments = current.comments.map { comment ->
                    if (comment.id == commentId) {
                        val currentUserVote = comment.userVote
                        val newUpVotes = when {
                            currentUserVote == voteType -> comment.upVotes - if (voteType == VoteType.UPVOTE) 1 else 0
                            currentUserVote == VoteType.DOWNVOTE && voteType == VoteType.UPVOTE -> comment.upVotes + 1
                            currentUserVote == VoteType.UPVOTE && voteType == VoteType.DOWNVOTE -> comment.upVotes - 1
                            voteType == VoteType.UPVOTE -> comment.upVotes + 1
                            else -> comment.upVotes
                        }

                        val newDownVotes = when {
                            currentUserVote == voteType -> comment.downVotes - if (voteType == VoteType.DOWNVOTE) 1 else 0
                            currentUserVote == VoteType.UPVOTE && voteType == VoteType.DOWNVOTE -> comment.downVotes + 1
                            currentUserVote == VoteType.DOWNVOTE && voteType == VoteType.UPVOTE -> comment.downVotes - 1
                            voteType == VoteType.DOWNVOTE -> comment.downVotes + 1
                            else -> comment.downVotes
                        }

                        val newUserVote = if (currentUserVote == voteType) null else voteType

                        comment.copy(
                            upVotes = newUpVotes,
                            downVotes = newDownVotes,
                            userVote = newUserVote
                        )
                    } else {
                        comment
                    }
                }
                _collectionDetails.value = ApiResponse.Success(current.copy(comments = updatedComments))
            }

            refreshCommentReplies(context, commentId)
        }
    }

    fun deleteCollection(context: Context, collectionId: Long) {
        viewModelScope.launch {
            _deleteResult.value = ApiResponse.Loading
            _deleteResult.value = collectionRepository.deleteCollection(context, collectionId)
        }
    }

    fun removeBookFromCollection(context: Context, collectionId: Long, bookId: Long) {
        viewModelScope.launch {
            _removeBookResult.value = ApiResponse.Loading
            _removeBookResult.value = collectionRepository.deleteBookFromCollection(context, collectionId, bookId)
            fetchCollectionDetails(context, collectionId)
        }
    }

    fun addComment(context: Context, collectionId: Long, content: String, parentCommentId: Long? = null) {
        viewModelScope.launch {
            _addCommentResult.value = ApiResponse.Loading
            _addCommentResult.value = commentRepository.addComment(
                context,
                collectionId,
                AddCommentRequest(content, parentCommentId)
            )
            fetchCollectionDetails(context, collectionId)
            parentCommentId?.let { refreshCommentReplies(context, it) }
        }
    }

    fun getCommentReplies(context: Context, commentId: Long) {
        viewModelScope.launch {
            val currentReplies = _commentReplies.value.toMutableMap()
            currentReplies[commentId] = ApiResponse.Loading
            _commentReplies.value = currentReplies

            val response = commentRepository.getReplies(context, commentId)
            currentReplies[commentId] = response
            _commentReplies.value = currentReplies
        }
    }

    fun removeComment(context: Context, collectionId: Long, commentId: Long) {
        viewModelScope.launch {
            _removeCommentResult.value = ApiResponse.Loading
            _removeCommentResult.value = commentRepository.removeComment(context, collectionId, commentId)
            fetchCollectionDetails(context, collectionId)
        }
    }

    private suspend fun refreshCommentReplies(context: Context, commentId: Long) {
        if (_commentReplies.value.containsKey(commentId)) {
            val response = commentRepository.getReplies(context, commentId)
            val currentReplies = _commentReplies.value.toMutableMap()
            currentReplies[commentId] = response
            _commentReplies.value = currentReplies
        }
    }

    fun toggleFollow(context: Context, collectionId: Long) {
        viewModelScope.launch {
            val response = collectionRepository.toggleFollow(context, collectionId)
            if (response is ApiResponse.Success) {
                // Update the bookResponse to reflect new following status instead of fetching the book details
                (_collectionDetails.value as? ApiResponse.Success)?.data?.let { currentCollection ->
                    val updatedBook = currentCollection.copy(
                        isFollowing = !currentCollection.isFollowing,
                    )
                    _collectionDetails.value = ApiResponse.Success(updatedBook)
                }
            }
        }
    }

    fun resetVoteResult() {
        _voteResult.value = null
    }

    fun resetCommentVoteResult() {
        _commentVoteResult.value = null
    }

    fun resetAddCommentResult() {
        _addCommentResult.value = null
    }

    fun resetRemoveCommentResult() {
        _removeCommentResult.value = null
    }

    fun resetRemoveBookResult() {
        _removeBookResult.value = null
    }
}