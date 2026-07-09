package com.cardcheck.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardcheck.app.data.ProductCard
import com.cardcheck.app.data.ProductCardRepository
import com.cardcheck.app.data.SearchMatch
import com.cardcheck.app.ocr.TextRecognizerHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val matches: List<SearchMatch> = emptyList(),
    val searched: Boolean = false
)

sealed interface AddCardState {
    data object Idle : AddCardState
    data object RecognizingText : AddCardState
    data object Saved : AddCardState
    data class Error(val message: String) : AddCardState
}

class CardCheckViewModel(
    private val repository: ProductCardRepository
) : ViewModel() {

    val cards: StateFlow<List<ProductCard>> = repository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val query = MutableStateFlow("")

    val searchState: StateFlow<SearchUiState> = combine(cards, query) { cards, query ->
        SearchUiState(
            query = query,
            matches = repository.search(cards, query),
            searched = query.isNotBlank()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SearchUiState())

    private val _addCardState = MutableStateFlow<AddCardState>(AddCardState.Idle)
    val addCardState: StateFlow<AddCardState> = _addCardState

    fun onQueryChanged(newQuery: String) {
        query.value = newQuery
    }

    fun addCard(companyName: String, distributorName: String, imagePath: String) {
        viewModelScope.launch {
            _addCardState.value = AddCardState.RecognizingText
            try {
                val text = TextRecognizerHelper.recognizeText(imagePath)
                repository.addCard(companyName, distributorName, imagePath, text)
                _addCardState.value = AddCardState.Saved
            } catch (e: Exception) {
                _addCardState.value = AddCardState.Error(e.message ?: "Could not read the card")
            }
        }
    }

    fun resetAddCardState() {
        _addCardState.value = AddCardState.Idle
    }

    fun deleteCard(card: ProductCard) {
        viewModelScope.launch { repository.delete(card) }
    }
}
