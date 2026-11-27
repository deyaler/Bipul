package com.example.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.DeyalerRepository
import com.example.util.FamilyGraphEngine
import com.example.util.FamilyTreeViewData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TreeSearchCandidate(
    val id: String,
    val name: String
)

data class FamilyTreeUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val searchQuery: String = "",
    val showDropdown: Boolean = false,
    val searchMatches: List<TreeSearchCandidate> = emptyList(),
    val treeData: FamilyTreeViewData? = null,
    val historyCount: Int = 0
)

class FamilyTreeViewModel(
    private val repository: DeyalerRepository = DeyalerRepository()
) : ViewModel() {

    private var engine: FamilyGraphEngine? = null
    private val historyStack = ArrayDeque<String>()
    private var currentMainId: String? = null

    private val _uiState = MutableStateFlow(FamilyTreeUiState())
    val uiState: StateFlow<FamilyTreeUiState> = _uiState.asStateFlow()

    init {
        loadTree(initialId = null)
    }

    fun loadTree(initialId: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.fetchFamilyTree(initialId)
                .onSuccess { res ->
                    val built = FamilyGraphEngine(res.people, res.relationships)
                    engine = built
                    val resolvedRoot = when {
                        !res.rootId.isNullOrBlank() && built.people.containsKey(res.rootId) -> res.rootId
                        built.people.isNotEmpty() -> built.people.keys.first()
                        else -> null
                    }
                    historyStack.clear()
                    currentMainId = resolvedRoot
                    val view = resolvedRoot?.let { built.buildViewFor(it) }
                    val mainName = view?.mainPerson?.name.orEmpty()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = null,
                            searchQuery = mainName,
                            showDropdown = false,
                            treeData = view,
                            historyCount = 0
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = err.localizedMessage ?: "Family Tree লোড করা যায়নি।"
                        )
                    }
                }
        }
    }

    fun onSearchInput(text: String) {
        val currentEngine = engine
        val trimmed = text.trim().lowercase()
        val matches = if (currentEngine == null || trimmed.isEmpty()) {
            emptyList()
        } else {
            currentEngine.people.entries
                .filter { (_, person) -> person.name.lowercase().contains(trimmed) }
                .take(30)
                .map { (id, person) -> TreeSearchCandidate(id, person.name) }
        }
        _uiState.update {
            it.copy(
                searchQuery = text,
                showDropdown = trimmed.isNotEmpty(),
                searchMatches = matches
            )
        }
    }

    fun dismissDropdown() {
        _uiState.update { it.copy(showDropdown = false) }
    }

    fun selectMainPerson(id: String) {
        val currentEngine = engine ?: return
        if (!currentEngine.people.containsKey(id)) return

        val prev = currentMainId
        if (prev != null && prev != id) {
            historyStack.addLast(prev)
        }
        currentMainId = id
        val view = currentEngine.buildViewFor(id)
        _uiState.update {
            it.copy(
                searchQuery = view?.mainPerson?.name.orEmpty(),
                showDropdown = false,
                searchMatches = emptyList(),
                treeData = view,
                historyCount = historyStack.size
            )
        }
    }

    fun navigateBackInTree(): Boolean {
        val prev = if (historyStack.isNotEmpty()) historyStack.removeLast() else null
        if (prev == null) return false
        val currentEngine = engine ?: return false
        currentMainId = prev
        val view = currentEngine.buildViewFor(prev)
        _uiState.update {
            it.copy(
                searchQuery = view?.mainPerson?.name.orEmpty(),
                showDropdown = false,
                treeData = view,
                historyCount = historyStack.size
            )
        }
        return true
    }
}
