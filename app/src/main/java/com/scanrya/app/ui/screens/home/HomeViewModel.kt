package com.scannya.app.ui.screens.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.scannya.app.data.model.Document
import com.scannya.app.data.model.SortOrder
import com.scannya.app.domain.usecase.DeleteDocumentUseCase
import com.scannya.app.domain.usecase.GetAllDocumentsUseCase
import com.scannya.app.domain.usecase.GetFavoriteDocumentsUseCase
import com.scannya.app.domain.usecase.SearchDocumentsUseCase
import com.scannya.app.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val documents: List<Document> = emptyList(),
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val showFavoritesOnly: Boolean = false,
    val sortOrder: SortOrder = SortOrder.DATE_DESC,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    application: Application,
    private val getAllDocuments: GetAllDocumentsUseCase,
    private val getFavoriteDocuments: GetFavoriteDocumentsUseCase,
    private val searchDocuments: SearchDocumentsUseCase,
    private val deleteDocument: DeleteDocumentUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    private val _showFavoritesOnly = MutableStateFlow(false)
    private val _sortOrder = MutableStateFlow(SortOrder.DATE_DESC)

    val documents: StateFlow<List<Document>> = combine(
        getAllDocuments(),
        _searchQuery,
        _showFavoritesOnly
    ) { docs, query, favoritesOnly ->
        var filtered = docs

        if (query.isNotBlank()) {
            filtered = filtered.filter {
                it.title.contains(query, ignoreCase = true)
            }
        }

        if (favoritesOnly) {
            filtered = filtered.filter { it.isFavorite }
        }

        filtered
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            documents.collect { docs ->
                _uiState.value = _uiState.value.copy(
                    documents = docs,
                    isLoading = false
                )
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun onToggleFavorites() {
        val newValue = !_showFavoritesOnly.value
        _showFavoritesOnly.value = newValue
        _uiState.value = _uiState.value.copy(showFavoritesOnly = newValue)
    }

    fun onSortOrderChanged(sortOrder: SortOrder) {
        _sortOrder.value = sortOrder
        _uiState.value = _uiState.value.copy(sortOrder = sortOrder)
    }

    fun onDeleteDocument(documentId: Long) {
        viewModelScope.launch {
            try {
                deleteDocument(documentId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Error al eliminar documento"
                )
            }
        }
    }

    fun onToggleFavorite(documentId: Long, isFavorite: Boolean) {
        viewModelScope.launch {
            try {
                toggleFavorite(documentId, !isFavorite)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Error al actualizar favorito"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
