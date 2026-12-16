package com.fourdresults.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fourdresults.app.data.FourDRepository
import com.fourdresults.app.data.HybridFourDRepository
import com.fourdresults.app.model.FourDDrawResult
import com.fourdresults.app.model.FourDOperator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FourDUiState(
    val isLoading: Boolean = true,
    val isSampleData: Boolean = false,
    val results: List<FourDDrawResult> = emptyList(),
    val selectedOperator: FourDOperator? = null,
    val searchQuery: String = "",
    val errorMessage: String? = null
)

class FourDViewModel(
    private val repository: FourDRepository = HybridFourDRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FourDUiState())
    val uiState: StateFlow<FourDUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { repository.fetchLatestResults() }
                .onSuccess { fetchResult ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSampleData = fetchResult.isSampleData,
                            results = fetchResult.draws,
                            selectedOperator = it.selectedOperator ?: fetchResult.draws.firstOrNull()?.operator
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Failed to load results"
                        )
                    }
                }
        }
    }

    fun selectOperator(operator: FourDOperator) {
        _uiState.update { it.copy(selectedOperator = operator) }
    }

    fun updateSearchQuery(query: String) {
        val digitsOnly = query.filter { it.isDigit() }.take(4)
        _uiState.update { it.copy(searchQuery = digitsOnly) }
    }
}
