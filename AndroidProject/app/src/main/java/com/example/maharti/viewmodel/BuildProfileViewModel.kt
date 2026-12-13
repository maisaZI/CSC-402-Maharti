package com.example.maharti.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.maharti.R
import com.example.maharti.data.local.SkillType
import com.example.maharti.data.repository.CategoryOption
import com.example.maharti.data.repository.MahartiRepository
import com.example.maharti.data.repository.ProfileSkillSelection
import com.example.maharti.data.repository.SkillOption
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class BuildProfileUiState(
    val categories: List<CategoryOption> = emptyList(),
    val skills: List<SkillOption> = emptyList(),
    val pendingSkills: List<SkillOption> = emptyList(),
    val selectedTeachSkillIds: Set<Long> = emptySet(),
    val selectedLearnSkillIds: Set<Long> = emptySet(),
    val selectedCategoryId: Long? = null,
    val addSkillText: String = "",
    val addSkillType: SkillType = SkillType.TEACH,
    @param:StringRes val addSkillErrorRes: Int? = null,
    @param:StringRes val saveErrorRes: Int? = null,
    @param:StringRes val loadErrorRes: Int? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
) {
    val allSkills: List<SkillOption>
        get() = skills + pendingSkills
}

class BuildProfileViewModel(
    private val repository: MahartiRepository,
    private val userId: Long
) : ViewModel() {
    private val _uiState = MutableStateFlow(BuildProfileUiState())
    val uiState: StateFlow<BuildProfileUiState> = _uiState.asStateFlow()

    private var observationJob: Job? = null
    private var hasLoadedExistingSelection = false
    private var nextPendingSkillId = -1L

    init {
        observeProfile()
    }

    fun retry() {
        observeProfile()
    }

    fun onCategorySelected(categoryId: Long) {
        _uiState.value = _uiState.value.copy(
            selectedCategoryId = categoryId,
            addSkillErrorRes = null
        )
    }

    fun onAddSkillTextChanged(value: String) {
        _uiState.value = _uiState.value.copy(
            addSkillText = value,
            addSkillErrorRes = null
        )
    }

    fun onAddSkillTypeSelected(type: SkillType) {
        _uiState.value = _uiState.value.copy(
            addSkillType = type,
            addSkillErrorRes = null
        )
    }

    fun onSkillToggled(skillId: Long, type: SkillType) {
        val state = _uiState.value
        val selected = if (type == SkillType.TEACH) {
            state.selectedTeachSkillIds
        } else {
            state.selectedLearnSkillIds
        }
        val updated = if (skillId in selected) selected - skillId else selected + skillId

        _uiState.value = if (type == SkillType.TEACH) {
            state.copy(selectedTeachSkillIds = updated, saveErrorRes = null)
        } else {
            state.copy(selectedLearnSkillIds = updated, saveErrorRes = null)
        }
    }

    fun addSkill() {
        val state = _uiState.value
        val name = state.addSkillText.trim()
        if (name.isBlank()) {
            _uiState.value = state.copy(addSkillErrorRes = R.string.build_error_skill_required)
            return
        }
        if (name.length > MAX_SKILL_NAME_LENGTH) {
            _uiState.value = state.copy(addSkillErrorRes = R.string.build_error_skill_too_long)
            return
        }

        val category = state.categories.firstOrNull { it.id == state.selectedCategoryId }
        if (category == null) {
            _uiState.value = state.copy(addSkillErrorRes = R.string.build_error_choose_category)
            return
        }

        val existing = state.allSkills.firstOrNull { it.name.equals(name, ignoreCase = true) }
        if (existing != null) {
            if (existing.categoryId != category.id) {
                _uiState.value = state.copy(addSkillErrorRes = R.string.build_error_skill_category_exists)
                return
            }
            val selectedIds = if (state.addSkillType == SkillType.TEACH) {
                state.selectedTeachSkillIds
            } else {
                state.selectedLearnSkillIds
            }
            if (existing.id in selectedIds) {
                _uiState.value = state.copy(addSkillErrorRes = R.string.build_error_skill_already_selected)
                return
            }
            onSkillToggled(existing.id, state.addSkillType)
            _uiState.value = _uiState.value.copy(addSkillText = "", addSkillErrorRes = null)
            return
        }

        val pendingSkill = SkillOption(
            id = nextPendingSkillId--,
            name = name,
            categoryId = category.id,
            categoryName = category.name
        )
        val updated = state.copy(
            pendingSkills = state.pendingSkills + pendingSkill,
            addSkillText = "",
            addSkillErrorRes = null
        )
        val selectedIds = if (state.addSkillType == SkillType.TEACH) {
            updated.selectedTeachSkillIds + pendingSkill.id
        } else {
            updated.selectedLearnSkillIds + pendingSkill.id
        }
        _uiState.value = if (state.addSkillType == SkillType.TEACH) {
            updated.copy(selectedTeachSkillIds = selectedIds)
        } else {
            updated.copy(selectedLearnSkillIds = selectedIds)
        }
    }

    fun saveProfile() {
        val state = _uiState.value
        if (state.selectedTeachSkillIds.isEmpty() || state.selectedLearnSkillIds.isEmpty()) {
            _uiState.value = state.copy(saveErrorRes = R.string.build_error_select_both)
            return
        }

        val skillsById = state.allSkills.associateBy { it.id }
        val selections = buildList {
            state.selectedTeachSkillIds.forEach { id ->
                skillsById[id]?.let { add(it.toSelection(SkillType.TEACH)) }
            }
            state.selectedLearnSkillIds.forEach { id ->
                skillsById[id]?.let { add(it.toSelection(SkillType.LEARN)) }
            }
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isSaving = true, saveErrorRes = null, isSaved = false)
            try {
                repository.saveProfile(userId, selections)
                _uiState.value = _uiState.value.copy(isSaving = false, isSaved = true)
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    saveErrorRes = R.string.build_error_save
                )
            }
        }
    }

    private fun observeProfile() {
        observationJob?.cancel()
        observationJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, loadErrorRes = null)
            repository.observeBuildProfile(userId)
                .catch {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        loadErrorRes = R.string.build_error_load
                    )
                }
                .collect { snapshot ->
                    val shouldLoadSavedSelection = !hasLoadedExistingSelection
                    hasLoadedExistingSelection = true
                    val current = _uiState.value
                    _uiState.value = current.copy(
                        categories = snapshot.categories,
                        skills = snapshot.skills,
                        selectedTeachSkillIds = if (shouldLoadSavedSelection) {
                            snapshot.selectedSkills.filter { it.type == SkillType.TEACH }.map { it.skillId }.toSet()
                        } else current.selectedTeachSkillIds,
                        selectedLearnSkillIds = if (shouldLoadSavedSelection) {
                            snapshot.selectedSkills.filter { it.type == SkillType.LEARN }.map { it.skillId }.toSet()
                        } else current.selectedLearnSkillIds,
                        selectedCategoryId = current.selectedCategoryId
                            ?: snapshot.categories.firstOrNull()?.id,
                        isLoading = false,
                        loadErrorRes = null
                    )
                }
        }
    }

    private fun SkillOption.toSelection(type: SkillType) = ProfileSkillSelection(
        skillId = id,
        name = name,
        categoryId = categoryId,
        type = type
    )

    class Factory(
        private val repository: MahartiRepository,
        private val userId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(BuildProfileViewModel::class.java)) {
                return BuildProfileViewModel(repository, userId) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    private companion object {
        const val MAX_SKILL_NAME_LENGTH = 40
    }
}
