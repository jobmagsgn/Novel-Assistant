package app.novelassistant.domain.repository

import app.novelassistant.domain.model.AppearanceSource
import app.novelassistant.domain.model.AttributeValueType
import app.novelassistant.domain.model.BibleEntity
import app.novelassistant.domain.model.Chapter
import app.novelassistant.domain.model.EntityAppearance
import app.novelassistant.domain.model.EntityAttribute
import app.novelassistant.domain.model.EntityRelationship
import app.novelassistant.domain.model.EntityType
import app.novelassistant.domain.model.Part
import app.novelassistant.domain.model.Project
import app.novelassistant.domain.model.ProjectSummary
import app.novelassistant.domain.model.Scene
import app.novelassistant.domain.model.Tag
import app.novelassistant.domain.model.TimelineEvent
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    fun observeProjects(): Flow<List<ProjectSummary>>
    suspend fun getProject(id: String): Project?
    suspend fun createProject(
        title: String,
        genre: String? = null,
        premise: String? = null,
        targetWordCount: Int? = null,
    ): Project
    suspend fun updateProject(project: Project)
    suspend fun deleteProject(id: String)
}

interface ManuscriptRepository {
    fun observeParts(projectId: String): Flow<List<Part>>
    suspend fun createPart(projectId: String, title: String): Part
    suspend fun updatePart(part: Part)
    suspend fun deletePart(id: String)

    fun observeChapters(projectId: String): Flow<List<Chapter>>
    suspend fun getChapter(id: String): Chapter?
    suspend fun createChapter(projectId: String, title: String, partId: String? = null): Chapter
    /** Updates metadata (title, synopsis, POV, status, notes, part). */
    suspend fun updateChapter(chapter: Chapter)
    suspend fun deleteChapter(id: String)
    /** Rewrites order_index of the given chapters to match list order. */
    suspend fun reorderChapters(orderedIds: List<String>)

    fun observeScenes(chapterId: String): Flow<List<Scene>>
    suspend fun getScene(id: String): Scene?
    suspend fun createScene(chapterId: String, title: String): Scene
    /** Updates metadata only; prose goes through [updateSceneContent]. */
    suspend fun updateScene(scene: Scene)
    /** Saves prose and recomputes the word count. */
    suspend fun updateSceneContent(sceneId: String, markdown: String)
    suspend fun deleteScene(id: String)
    /** Moves scenes into [chapterId] in the given order. */
    suspend fun reorderScenes(chapterId: String, orderedIds: List<String>)
}

interface TagRepository {
    fun observeTags(projectId: String): Flow<List<Tag>>
    /** Returns the existing tag with that name, or creates it. */
    suspend fun getOrCreateTag(projectId: String, name: String): Tag
    suspend fun deleteTag(id: String)
    fun observeChapterTags(chapterId: String): Flow<List<Tag>>
    fun observeSceneTags(sceneId: String): Flow<List<Tag>>
    suspend fun tagChapter(chapterId: String, tagId: String)
    suspend fun untagChapter(chapterId: String, tagId: String)
    suspend fun tagScene(sceneId: String, tagId: String)
    suspend fun untagScene(sceneId: String, tagId: String)
}

interface BibleRepository {
    fun observeEntities(projectId: String, type: EntityType? = null): Flow<List<BibleEntity>>
    suspend fun getEntity(id: String): BibleEntity?
    suspend fun createEntity(projectId: String, type: EntityType, name: String): BibleEntity
    suspend fun updateEntity(entity: BibleEntity)
    suspend fun deleteEntity(id: String)

    suspend fun getAliases(entityId: String): List<String>
    suspend fun addAlias(entityId: String, alias: String)
    suspend fun removeAlias(entityId: String, alias: String)

    fun observeAttributes(entityId: String): Flow<List<EntityAttribute>>
    suspend fun addAttribute(
        entityId: String,
        key: String,
        valueType: AttributeValueType,
        value: String,
        validFromChapterId: String? = null,
        validUntilChapterId: String? = null,
    ): EntityAttribute
    suspend fun updateAttribute(attribute: EntityAttribute)
    suspend fun deleteAttribute(id: String)

    suspend fun getRelationships(entityId: String): List<EntityRelationship>
    suspend fun addRelationship(fromEntityId: String, toEntityId: String, type: String, notes: String = ""): EntityRelationship
    suspend fun deleteRelationship(id: String)

    suspend fun getAppearances(entityId: String): List<EntityAppearance>
    suspend fun addAppearance(entityId: String, chapterId: String, sceneId: String?, source: AppearanceSource)
    suspend fun removeAppearance(entityId: String, chapterId: String, sceneId: String?)
}

interface TimelineRepository {
    fun observeEvents(projectId: String): Flow<List<TimelineEvent>>
    suspend fun getEvent(id: String): TimelineEvent?
    suspend fun createEvent(projectId: String, title: String, sortKey: Long, storyTimeLabel: String = ""): TimelineEvent
    suspend fun updateEvent(event: TimelineEvent)
    suspend fun deleteEvent(id: String)
    suspend fun getEventEntityIds(eventId: String): List<String>
    suspend fun linkEntity(eventId: String, entityId: String)
    suspend fun unlinkEntity(eventId: String, entityId: String)
}
