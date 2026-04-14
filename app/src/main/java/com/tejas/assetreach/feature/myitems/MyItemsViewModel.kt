package com.tejas.assetreach.feature.myitems

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.tejas.assetreach.data.model.Item
import com.tejas.assetreach.data.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MyItemsUiState(
    val isLoading: Boolean = true,
    val items: List<Item> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class MyItemsViewModel @Inject constructor(
    private val itemRepository: ItemRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyItemsUiState())
    val uiState: StateFlow<MyItemsUiState> = _uiState.asStateFlow()

    init {
        loadMyItems()
    }

    private fun loadMyItems() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            itemRepository.getItemsByUser(uid)
                .catch { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
                .collect { items ->
                    _uiState.update { it.copy(isLoading = false, items = items) }
                }
        }
    }
}
