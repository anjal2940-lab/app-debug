package com.tapas.redminote12.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tapas.redminote12.model.Post
import com.tapas.redminote12.network.TelegramRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface FeedUiState {
    data object Loading : FeedUiState
    data class Loaded(val posts: List<Post>) : FeedUiState
    data class Error(val message: String) : FeedUiState
}

class FeedViewModel(
    private val repository: TelegramRepository = TelegramRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<FeedUiState>(FeedUiState.Loading)
    val uiState: StateFlow<FeedUiState> = _uiState

    private val knownPosts = mutableListOf<Post>()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update {
                if (knownPosts.isEmpty()) FeedUiState.Loading else it
            }
            runCatching { repository.fetchLatestPosts() }
                .onSuccess { newPosts ->
                    knownPosts.addAll(0, newPosts)
                    _uiState.value = FeedUiState.Loaded(knownPosts.toList())
                }
                .onFailure { error ->
                    if (knownPosts.isEmpty()) {
                        _uiState.value = FeedUiState.Error(error.message ?: "Unknown error")
                    }
                    // If we already have posts, silently keep showing them
                    // rather than replacing the feed with an error.
                }
        }
    }
}
