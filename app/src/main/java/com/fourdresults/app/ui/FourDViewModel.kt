package com.fourdresults.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fourdresults.app.data.FourDRepository
import com.fourdresults.app.data.HybridFourDRepository
import com.fourdresults.app.data.SavedNumbersStore
import com.fourdresults.app.model.DrawDateGroup
import com.fourdresults.app.model.FourDDrawResult
import com.fourdresults.app.model.FourDOperator
import com.fourdresults.app.model.PrizeMatch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FourDUiState(
    val isLoading: Boolean = true,
    val isSampleData: Boolean = false,
    val dateGroups: List<DrawDateGroup> = emptyList(),
    val selectedDateIndex: Int = 0,
    val selectedOperator: FourDOperator? = null,
    val searchQuery: String = "",
    val savedNumbers: List<String> = emptyList(),
    val errorMessage: String? = null
) {
    val activeDateGroup: DrawDateGroup?
        get() = dateGroups.getOrNull(selectedDateIndex)

    val currentDraws: List<FourDDrawResult>
        get() = activeDateGroup?.draws ?: emptyList()

    fun findMatches(targets: List<String>): List<PrizeMatch> {
        val validTargets = targets.filter { it.length == 4 }
        if (validTargets.isEmpty()) return emptyList()
        val matches = mutableListOf<PrizeMatch>()
        for (draw in currentDraws) {
            for (num in validTargets) {
                when {
                    draw.firstPrize == num -> matches.add(PrizeMatch(draw.operator, num, "1st Prize"))
                    draw.secondPrize == num -> matches.add(PrizeMatch(draw.operator, num, "2nd Prize"))
                    draw.thirdPrize == num -> matches.add(PrizeMatch(draw.operator, num, "3rd Prize"))
                    draw.specialPrizes.contains(num) -> matches.add(PrizeMatch(draw.operator, num, "Special"))
                    draw.consolationPrizes.contains(num) -> matches.add(PrizeMatch(draw.operator, num, "Consolation"))
                }
            }
        }
        return matches
    }
}

class FourDViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FourDRepository = HybridFourDRepository()
    private val savedStore = SavedNumbersStore(application)

    private val _uiState = MutableStateFlow(
        FourDUiState(savedNumbers = savedStore.getSavedNumbers())
    )
    val uiState: StateFlow<FourDUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { repository.fetchResults() }
                .onSuccess { fetchResult ->
                    _uiState.update { state ->
                        val firstOp = fetchResult.dateGroups.firstOrNull()?.draws?.firstOrNull()?.operator
                        state.copy(
                            isLoading = false,
                            isSampleData = fetchResult.isSampleData,
                            dateGroups = fetchResult.dateGroups,
                            selectedDateIndex = 0,
                            selectedOperator = state.selectedOperator ?: firstOp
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

    fun previousDate() {
        _uiState.update { state ->
            val nextIndex = (state.selectedDateIndex + 1).coerceAtMost((state.dateGroups.size - 1).coerceAtLeast(0))
            state.copy(selectedDateIndex = nextIndex)
        }
    }

    fun nextDate() {
        _uiState.update { state ->
            val prevIndex = (state.selectedDateIndex - 1).coerceAtLeast(0)
            state.copy(selectedDateIndex = prevIndex)
        }
    }

    fun updateSearchQuery(query: String) {
        val digitsOnly = query.filter { it.isDigit() }.take(4)
        _uiState.update { it.copy(searchQuery = digitsOnly) }
    }

    fun saveCurrentSearchNumber() {
        val query = _uiState.value.searchQuery
        if (query.length == 4) {
            val updated = savedStore.addNumber(query)
            _uiState.update { it.copy(savedNumbers = updated) }
        }
    }

    fun removeSavedNumber(number: String) {
        val updated = savedStore.removeNumber(number)
        _uiState.update { it.copy(savedNumbers = updated) }
    }
}
