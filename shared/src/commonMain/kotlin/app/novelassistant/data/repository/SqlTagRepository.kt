package app.novelassistant.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.novelassistant.data.db.toDomain
import app.novelassistant.db.NovelDatabase
import app.novelassistant.domain.model.Tag
import app.novelassistant.domain.repository.TagRepository
import app.novelassistant.util.IdGenerator
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlTagRepository(
    private val db: NovelDatabase,
    private val io: CoroutineDispatcher,
    private val ids: IdGenerator,
) : TagRepository {
    private val q get() = db.tagQueries

    override fun observeTags(projectId: String): Flow<List<Tag>> =
        q.selectByProject(projectId).asFlow().mapToList(io).map { rows -> rows.map { it.toDomain() } }

    override suspend fun getOrCreateTag(projectId: String, name: String): Tag = withContext(io) {
        val clean = name.trim()
        db.transactionWithResult {
            q.selectByName(projectId, clean).executeAsOneOrNull()?.toDomain()
                ?: Tag(ids.newId(), projectId, clean).also { q.insert(it.id, projectId, clean) }
        }
    }

    override suspend fun deleteTag(id: String) = io.exec { q.delete(id) }

    override fun observeChapterTags(chapterId: String): Flow<List<Tag>> =
        q.selectForChapter(chapterId).asFlow().mapToList(io).map { rows -> rows.map { it.toDomain() } }

    override fun observeSceneTags(sceneId: String): Flow<List<Tag>> =
        q.selectForScene(sceneId).asFlow().mapToList(io).map { rows -> rows.map { it.toDomain() } }

    override suspend fun tagChapter(chapterId: String, tagId: String) = io.exec { q.attachToChapter(chapterId, tagId) }
    override suspend fun untagChapter(chapterId: String, tagId: String) = io.exec { q.detachFromChapter(chapterId, tagId) }
    override suspend fun tagScene(sceneId: String, tagId: String) = io.exec { q.attachToScene(sceneId, tagId) }
    override suspend fun untagScene(sceneId: String, tagId: String) = io.exec { q.detachFromScene(sceneId, tagId) }
}
