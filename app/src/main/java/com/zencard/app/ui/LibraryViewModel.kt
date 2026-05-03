package com.zencard.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zencard.app.data.AppDatabase
import com.zencard.app.data.CardEntity
import com.zencard.app.data.CardRepository
import com.zencard.app.data.CsvParseResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class LibraryState(
    val allCards: List<CardEntity> = emptyList(),
    val favoriteCards: List<CardEntity> = emptyList(),
    val deletedCards: List<CardEntity> = emptyList(),
    val totalCount: Int = 0,
    val favoriteCount: Int = 0,
    val deletedCount: Int = 0,
    val allTags: List<String> = emptyList(),
    val selectedTag: String? = null,
    val searchQuery: String = "",
    val csvResult: CsvParseResult? = null,
    val isImporting: Boolean = false
)

class LibraryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CardRepository
    private val _state = MutableStateFlow(LibraryState())
    val state: StateFlow<LibraryState> = _state.asStateFlow()

    init {
        val dao = AppDatabase.getDatabase(application).cardDao()
        repository = CardRepository(dao)
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            repository.getTotalCardCount().collect { count ->
                _state.update { it.copy(totalCount = count) }
            }
        }
        viewModelScope.launch {
            repository.getFavoriteCardCount().collect { count ->
                _state.update { it.copy(favoriteCount = count) }
            }
        }
        viewModelScope.launch {
            repository.getDeletedCardCount().collect { count ->
                _state.update { it.copy(deletedCount = count) }
            }
        }
        // Load tags
        viewModelScope.launch {
            repository.getAllTags().collect { tags ->
                _state.update { it.copy(allTags = tags) }
            }
        }
    }

    fun loadAllCards(tagFilter: String? = null) {
        viewModelScope.launch {
            repository.getAllCards(tagFilter).collect { cards ->
                _state.update { it.copy(allCards = cards, selectedTag = tagFilter) }
            }
        }
    }

    fun loadFavoriteCards(tagFilter: String? = null) {
        viewModelScope.launch {
            repository.getFavoriteCards(tagFilter).collect { cards ->
                _state.update { it.copy(favoriteCards = cards, selectedTag = tagFilter) }
            }
        }
    }

    fun loadDeletedCards() {
        viewModelScope.launch {
            repository.getDeletedCards().collect { cards ->
                _state.update { it.copy(deletedCards = cards) }
            }
        }
    }

    fun searchCards(query: String) {
        _state.update { it.copy(searchQuery = query) }
        viewModelScope.launch {
            if (query.isBlank()) {
                repository.getAllCards().collect { cards ->
                    _state.update { it.copy(allCards = cards) }
                }
            } else {
                repository.searchCards(query).collect { cards ->
                    _state.update { it.copy(allCards = cards) }
                }
            }
        }
    }

    fun saveCard(front: String, back: String, tags: String, existingId: Long? = null) {
        viewModelScope.launch {
            if (existingId != null) {
                val card = repository.getCardById(existingId)
                if (card != null) {
                    repository.updateCard(card.copy(front = front, back = back, tags = tags))
                }
            } else {
                repository.insertCard(CardEntity(front = front, back = back, tags = tags))
            }
        }
    }

    fun deleteCard(cardId: Long) {
        viewModelScope.launch {
            repository.permanentlyDeleteCard(cardId)
        }
    }

    fun restoreCard(cardId: Long) {
        viewModelScope.launch {
            repository.restoreCard(cardId)
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            repository.emptyTrash()
        }
    }

    fun importCsv(content: String) {
        viewModelScope.launch {
            _state.update { it.copy(isImporting = true) }
            val result = repository.importCsv(content)
            _state.update { it.copy(csvResult = result, isImporting = false) }
        }
    }

    fun clearCsvResult() {
        _state.update { it.copy(csvResult = null) }
    }

    fun getRepository(): CardRepository = repository
}
