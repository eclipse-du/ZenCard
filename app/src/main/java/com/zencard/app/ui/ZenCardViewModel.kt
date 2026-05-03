package com.zencard.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zencard.app.data.AppDatabase
import com.zencard.app.data.CardEntity
import com.zencard.app.data.CardRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DeckFlowState(
    val currentCard: CardEntity? = null,
    val isFlipped: Boolean = false,
    val selectedTag: String? = null,
    val allTags: List<String> = emptyList(),
    val isEmpty: Boolean = false,
    val isLoading: Boolean = true
)

class ZenCardViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CardRepository
    private val _state = MutableStateFlow(DeckFlowState())
    val state: StateFlow<DeckFlowState> = _state.asStateFlow()

    init {
        val dao = AppDatabase.getDatabase(application).cardDao()
        repository = CardRepository(dao)
        loadTags()
        loadNextCard()
    }

    fun loadNextCard() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, isFlipped = false) }
            val card = repository.getNextCard(_state.value.selectedTag)
            _state.update {
                it.copy(
                    currentCard = card,
                    isEmpty = card == null,
                    isLoading = false
                )
            }
        }
    }

    fun flipCard() {
        val card = _state.value.currentCard ?: return
        viewModelScope.launch {
            repository.flipCard(card.id)
            // Refresh the card data to get updated lastSeenAt
            val updated = repository.getCardById(card.id)
            _state.update { it.copy(isFlipped = true, currentCard = updated ?: card) }
        }
    }

    fun unflipCard() {
        _state.update { it.copy(isFlipped = false) }
    }

    fun againCard() {
        val card = _state.value.currentCard ?: return
        viewModelScope.launch {
            repository.againCard(card.id)
            loadNextCard()
        }
    }

    fun swipeLeft() {
        val card = _state.value.currentCard ?: return
        viewModelScope.launch {
            repository.swipeLeft(card.id)
            loadNextCard()
        }
    }

    fun swipeRight() {
        val card = _state.value.currentCard ?: return
        viewModelScope.launch {
            repository.swipeRight(card.id)
            loadNextCard()
        }
    }

    fun toggleFavorite() {
        val card = _state.value.currentCard ?: return
        viewModelScope.launch {
            repository.toggleFavorite(card.id)
            val updated = repository.getCardById(card.id)
            _state.update { it.copy(currentCard = updated ?: card) }
        }
    }

    fun setTagFilter(tag: String?) {
        _state.update { it.copy(selectedTag = tag) }
        loadNextCard()
    }

    fun loadTags() {
        viewModelScope.launch {
            repository.getAllTags().collect { tags ->
                _state.update { it.copy(allTags = tags) }
                // If we were empty but now tags (and presumably cards) exist, try loading a card
                if (_state.value.isEmpty && tags.isNotEmpty()) {
                    loadNextCard()
                }
            }
        }
    }

    fun getRepository(): CardRepository = repository
}
