package app.novelassistant.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.novelassistant.data.db.toDomain
import app.novelassistant.db.NovelDatabase
import app.novelassistant.domain.model.TimelineEvent
import app.novelassistant.domain.repository.TimelineRepository
import app.novelassistant.util.AppClock
import app.novelassistant.util.IdGenerator
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlTimelineRepository(
    private val db: NovelDatabase,
    private val io: CoroutineDispatcher,
    private val clock: AppClock,
    private val ids: IdGenerator,
) : TimelineRepository {
    private val q get() = db.timelineQueries

    override fun observeEvents(projectId: String): Flow<List<TimelineEvent>> =
        q.selectByProject(projectId).asFlow().mapToList(io).map { rows -> rows.map { it.toDomain() } }

    override suspend fun getEvent(id: String): TimelineEvent? = withContext(io) {
        q.selectById(id).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun createEvent(projectId: String, title: String, sortKey: Long, storyTimeLabel: String): TimelineEvent =
        withContext(io) {
            val now = clock.nowMillis()
            val event = TimelineEvent(
                id = ids.newId(), projectId = projectId, title = title.trim(), storyTimeLabel = storyTimeLabel,
                sortKey = sortKey, createdAt = now, updatedAt = now,
            )
            q.insert(event.id, projectId, event.title, "", storyTimeLabel, sortKey, null, null, now, now)
            event
        }

    override suspend fun updateEvent(event: TimelineEvent) = io.exec {
        q.update(
            event.title, event.description, event.storyTimeLabel, event.sortKey,
            event.chapterId, event.sceneId, clock.nowMillis(), event.id,
        )
    }

    override suspend fun deleteEvent(id: String) = io.exec { q.delete(id) }

    override suspend fun getEventEntityIds(eventId: String): List<String> = withContext(io) {
        q.selectEntityIds(eventId).executeAsList()
    }

    override suspend fun linkEntity(eventId: String, entityId: String) = io.exec { q.linkEntity(eventId, entityId) }
    override suspend fun unlinkEntity(eventId: String, entityId: String) = io.exec { q.unlinkEntity(eventId, entityId) }
}
