package com.faiz.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faiz.ternakku.data.model.Hewan
import com.faiz.ternakku.data.model.HewanRequest
import com.faiz.ternakku.data.repository.HewanRepository
import com.faiz.ternakku.data.repository.Result
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanUiState(
    val hewanList: List<Hewan> = emptyList(),
    val searchQuery: String = "",
    val filteredHewan: List<Hewan> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val sessionExpired: Boolean = false
)

sealed interface HewanEvent {
    data class Success(val message: String, val hewan: Hewan? = null) : HewanEvent
    data class Error(val message: String) : HewanEvent
    data class NotFound(val message: String = "Hewan tidak ditemukan") : HewanEvent
}

class HewanViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    private val _events = Channel<HewanEvent>(Channel.BUFFERED)
    val events: Flow<HewanEvent> = _events.receiveAsFlow()

    fun loadHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = hewanRepository.getHewan()) {
                is Result.Success -> {
                    _uiState.update { state ->
                        state.withHewan(result.data).copy(isLoading = false)
                    }
                }
                is Result.Error -> showError(result.message)
                Result.Unauthorized -> markSessionExpired()
                Result.Loading -> _uiState.update { it.copy(isLoading = true) }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            val filtered = filterHewan(state.hewanList, query)
            state.copy(searchQuery = query, filteredHewan = filtered)
        }
    }

    fun clearSessionExpired() {
        _uiState.update { it.copy(sessionExpired = false) }
    }

    fun getById(id: Int) {
        runAction(
            call = { hewanRepository.getHewanById(id) },
            successMessage = { "Data hewan berhasil dimuat" },
            hewan = { it },
            mapNotFound = true
        )
    }

    fun createHewan(request: HewanRequest) {
        runAction(
            call = { hewanRepository.createHewan(request) },
            successMessage = { "Hewan berhasil ditambahkan" },
            hewan = { it }
        )
    }

    fun updateHewan(id: Int, request: HewanRequest) {
        runAction(
            call = { hewanRepository.updateHewan(id, request) },
            successMessage = { "Hewan berhasil diperbarui" },
            hewan = { it }
        )
    }

    fun deleteHewan(id: Int) {
        runAction(
            call = { hewanRepository.deleteHewan(id) },
            successMessage = { it.ifBlank { "Hewan berhasil dihapus" } },
            hewan = { null },
            mapNotFound = true
        )
    }

    private fun <T> runAction(
        call: suspend () -> Result<T>,
        successMessage: (T) -> String,
        hewan: (T) -> Hewan?,
        mapNotFound: Boolean = false
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = call()) {
                is Result.Success -> {
                    _events.send(HewanEvent.Success(successMessage(result.data), hewan(result.data)))
                    reloadHewanAfterAction()
                    _uiState.update { it.copy(isLoading = false) }
                }
                is Result.Error -> {
                    if (mapNotFound && (result.code == 400 || result.code == 404)) {
                        showNotFound()
                    } else {
                        showError(result.message)
                    }
                }
                Result.Unauthorized -> markSessionExpired()
                Result.Loading -> _uiState.update { it.copy(isLoading = true) }
            }
        }
    }

    private suspend fun reloadHewanAfterAction() {
        when (val result = hewanRepository.getHewan()) {
            is Result.Success -> _uiState.update { state -> state.withHewan(result.data) }
            is Result.Error -> showError(result.message)
            Result.Unauthorized -> markSessionExpired()
            Result.Loading -> Unit
        }
    }

    private suspend fun showError(message: String) {
        _uiState.update { it.copy(isLoading = false, errorMessage = message) }
        _events.send(HewanEvent.Error(message))
    }

    private suspend fun showNotFound() {
        val message = "Hewan tidak ditemukan"
        _uiState.update { it.copy(isLoading = false, errorMessage = null) }
        _events.send(HewanEvent.NotFound(message))
    }

    private suspend fun markSessionExpired() {
        val message = "Sesi telah berakhir. Silakan login kembali."
        _uiState.update {
            it.copy(isLoading = false, errorMessage = message, sessionExpired = true)
        }
        _events.send(HewanEvent.Error(message))
    }

    private fun HewanUiState.withHewan(hewan: List<Hewan>): HewanUiState {
        return copy(
            hewanList = hewan,
            filteredHewan = filterHewan(hewan, searchQuery),
            errorMessage = null,
            sessionExpired = false
        )
    }

    private fun filterHewan(hewan: List<Hewan>, query: String): List<Hewan> {
        if (query.isBlank()) return hewan
        return hewan.filter { item ->
            item.nama.contains(query, ignoreCase = true) ||
                item.jenis.contains(query, ignoreCase = true)
        }
    }
}
