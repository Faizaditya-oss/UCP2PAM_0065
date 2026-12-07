package com.faiz.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.faiz.ternakku.data.repository.HewanRepository

class HewanViewModelFactory(
    private val hewanRepository: HewanRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HewanViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HewanViewModel(hewanRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
