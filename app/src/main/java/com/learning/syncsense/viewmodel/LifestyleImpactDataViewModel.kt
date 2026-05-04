package com.learning.syncsense.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learning.syncsense.data.LifestyleImpact
import com.learning.syncsense.repo.FirestoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject


@HiltViewModel
class LifestyleImpactDataViewModel @Inject constructor(
    private val repository: FirestoreRepository
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(4)
    val selectedMonth: StateFlow<Int> = _selectedMonth
    val impacts: StateFlow<List<LifestyleImpact>> =
        _selectedMonth
            .flatMapLatest { month ->
                repository.getLifestyleImpactData(month)
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    fun updateMonth(month: Int) {
        _selectedMonth.value = month
    }
}