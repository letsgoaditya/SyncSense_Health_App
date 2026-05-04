package com.learning.syncsense.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learning.syncsense.data.BodyWeightTrend
import com.learning.syncsense.repo.FirestoreRepository
import com.learning.syncsense.screens.insightscreen.WeightRange
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject


@HiltViewModel
class BodyMetabolicWeightDataViewModel @Inject constructor(
    private val repository: FirestoreRepository
) : ViewModel() {

    private val _selectedRange = MutableStateFlow(WeightRange.Monthly)
    val selectedRange: StateFlow<WeightRange> = _selectedRange

    val data: StateFlow<List<BodyWeightTrend>> =
        _selectedRange.flatMapLatest { range ->
            val key = if (range == WeightRange.Monthly) "monthly" else "weekly"
            repository.getBodyMetabolicWeightData(key)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    fun updateRange(range: WeightRange) {
        if (_selectedRange.value != range) {
            _selectedRange.value = range
        }
    }
}

