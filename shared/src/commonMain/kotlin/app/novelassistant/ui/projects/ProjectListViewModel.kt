package app.novelassistant.ui.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.novelassistant.domain.model.ProjectSummary
import app.novelassistant.domain.repository.ProjectRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProjectListState(
    val loading: Boolean = true,
    val projects: List<ProjectSummary> = emptyList(),
)

class ProjectListViewModel(private val projects: ProjectRepository) : ViewModel() {

    val state: StateFlow<ProjectListState> = projects.observeProjects()
        .map { ProjectListState(loading = false, projects = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProjectListState())

    fun createProject(title: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch { projects.createProject(clean) }
    }

    fun deleteProject(id: String) {
        viewModelScope.launch { projects.deleteProject(id) }
    }
}
