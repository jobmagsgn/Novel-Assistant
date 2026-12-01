package app.novelassistant.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.novelassistant.data.db.toDomain
import app.novelassistant.db.NovelDatabase
import app.novelassistant.domain.model.Chapter
import app.novelassistant.domain.model.Part
import app.novelassistant.domain.model.Scene
import app.novelassistant.domain.model.WritingStatus
import app.novelassistant.domain.repository.ManuscriptRepository
import app.novelassistant.util.AppClock
import app.novelassistant.util.IdGenerator
import app.novelassistant.util.WordCounter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlManuscriptRepository(
    private val db: NovelDatabase,
    private val io: CoroutineDispatcher,
    private val clock: AppClock,
    private val ids: IdGenerator,
) : ManuscriptRepository {
    private val q get() = db.manuscriptQueries

    /** Any change inside a project bumps its updated_at so the project list sorts by recent activity. */
    private fun touchProject(projectId: String, now: Long) = db.projectQueries.touch(now, projectId)

    private fun touchProjectOfChapter(chapterId: String, now: Long) {
        q.projectIdForChapter(chapterId).executeAsOneOrNull()?.let { touchProject(it, now) }
    }

    // Parts -----------------------------------------------------------------

    override fun observeParts(projectId: String): Flow<List<Part>> =
        q.selectPartsByProject(projectId).asFlow().mapToList(io).map { rows -> rows.map { it.toDomain() } }

    override suspend fun createPart(projectId: String, title: String): Part = withContext(io) {
        db.transactionWithResult {
            val index = q.nextPartIndex(projectId).executeAsOne()
            val part = Part(ids.newId(), projectId, title.trim(), "", index.toInt())
            q.insertPart(part.id, projectId, part.title, part.synopsis, index)
            touchProject(projectId, clock.nowMillis())
            part
        }
    }

    override suspend fun updatePart(part: Part) = io.exec {
        q.updatePart(part.title, part.synopsis, part.id)
    }

    override suspend fun deletePart(id: String) = io.exec { q.deletePart(id) }

    // Chapters --------------------------------------------------------------

    override fun observeChapters(projectId: String): Flow<List<Chapter>> =
        q.selectChaptersByProject(projectId).asFlow().mapToList(io).map { rows -> rows.map { it.toDomain() } }

    override suspend fun getChapter(id: String): Chapter? = withContext(io) {
        q.selectChapterById(id).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun createChapter(projectId: String, title: String, partId: String?): Chapter =
        withContext(io) {
            db.transactionWithResult {
                val now = clock.nowMillis()
                val index = q.nextChapterIndex(projectId).executeAsOne()
                val chapter = Chapter(
                    id = ids.newId(), projectId = projectId, partId = partId, title = title.trim(),
                    orderIndex = index.toInt(), createdAt = now, updatedAt = now,
                )
                q.insertChapter(
                    chapter.id, projectId, partId, chapter.title, "", null,
                    WritingStatus.IDEA.name, "", index, now, now,
                )
                touchProject(projectId, now)
                chapter
            }
        }

    override suspend fun updateChapter(chapter: Chapter) = io.exec {
        db.transaction {
            val now = clock.nowMillis()
            q.updateChapter(
                chapter.partId, chapter.title, chapter.synopsis, chapter.povCharacterId,
                chapter.status.name, chapter.notes, now, chapter.id,
            )
            touchProject(chapter.projectId, now)
        }
    }

    override suspend fun deleteChapter(id: String) = io.exec { q.deleteChapter(id) }

    override suspend fun reorderChapters(orderedIds: List<String>) = io.exec {
        db.transaction {
            orderedIds.forEachIndexed { index, id -> q.setChapterOrder(index.toLong(), id) }
        }
    }

    // Scenes ----------------------------------------------------------------

    override fun observeScenes(chapterId: String): Flow<List<Scene>> =
        q.selectScenesByChapter(chapterId).asFlow().mapToList(io).map { rows -> rows.map { it.toDomain() } }

    override suspend fun getScene(id: String): Scene? = withContext(io) {
        q.selectSceneById(id).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun createScene(chapterId: String, title: String): Scene = withContext(io) {
        db.transactionWithResult {
            val now = clock.nowMillis()
            val index = q.nextSceneIndex(chapterId).executeAsOne()
            val scene = Scene(
                id = ids.newId(), chapterId = chapterId, title = title.trim(),
                orderIndex = index.toInt(), createdAt = now, updatedAt = now,
            )
            q.insertScene(
                scene.id, chapterId, scene.title, "", null, WritingStatus.IDEA.name, "",
                index, "", 0, now, now,
            )
            touchProjectOfChapter(chapterId, now)
            scene
        }
    }

    override suspend fun updateScene(scene: Scene) = io.exec {
        db.transaction {
            val now = clock.nowMillis()
            q.updateSceneMeta(
                scene.title, scene.synopsis, scene.povCharacterId, scene.status.name, scene.notes, now, scene.id,
            )
            touchProjectOfChapter(scene.chapterId, now)
        }
    }

    override suspend fun updateSceneContent(sceneId: String, markdown: String) = io.exec {
        db.transaction {
            val now = clock.nowMillis()
            q.updateSceneContent(markdown, WordCounter.count(markdown).toLong(), now, sceneId)
            q.selectSceneById(sceneId).executeAsOneOrNull()?.let { touchProjectOfChapter(it.chapter_id, now) }
        }
    }

    override suspend fun deleteScene(id: String) = io.exec { q.deleteScene(id) }

    override suspend fun reorderScenes(chapterId: String, orderedIds: List<String>) = io.exec {
        db.transaction {
            orderedIds.forEachIndexed { index, id -> q.moveScene(chapterId, index.toLong(), id) }
        }
    }
}
