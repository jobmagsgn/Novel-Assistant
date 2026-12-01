package app.novelassistant.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.novelassistant.data.db.toDomain
import app.novelassistant.db.NovelDatabase
import app.novelassistant.domain.model.Project
import app.novelassistant.domain.model.ProjectSummary
import app.novelassistant.domain.repository.ProjectRepository
import app.novelassistant.util.AppClock
import app.novelassistant.util.IdGenerator
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlProjectRepository(
    private val db: NovelDatabase,
    private val io: CoroutineDispatcher,
    private val clock: AppClock,
    private val ids: IdGenerator,
) : ProjectRepository {
    private val q get() = db.projectQueries

    override fun observeProjects(): Flow<List<ProjectSummary>> =
        q.selectAllWithWordCount().asFlow().mapToList(io).map { rows -> rows.map { it.toDomain() } }

    override suspend fun getProject(id: String): Project? = withContext(io) {
        q.selectById(id).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun createProject(
        title: String,
        genre: String?,
        premise: String?,
        targetWordCount: Int?,
    ): Project = withContext(io) {
        val now = clock.nowMillis()
        val project = Project(ids.newId(), title.trim(), genre, premise, targetWordCount, now, now)
        q.insert(project.id, project.title, genre, premise, targetWordCount?.toLong(), now, now)
        project
    }

    override suspend fun updateProject(project: Project) = io.exec {
        q.update(
            project.title, project.genre, project.premise, project.targetWordCount?.toLong(),
            clock.nowMillis(), project.id,
        )
    }

    override suspend fun deleteProject(id: String) = io.exec { q.delete(id) }
}
