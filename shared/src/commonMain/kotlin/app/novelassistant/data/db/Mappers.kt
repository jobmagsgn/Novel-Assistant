package app.novelassistant.data.db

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
import app.novelassistant.domain.model.WritingStatus
import app.novelassistant.db.Bible_entity
import app.novelassistant.db.Entity_appearance
import app.novelassistant.db.Entity_attribute
import app.novelassistant.db.Entity_relationship
import app.novelassistant.db.SelectAllWithWordCount
import app.novelassistant.db.SelectChapterById
import app.novelassistant.db.SelectChaptersByProject
import app.novelassistant.db.Timeline_event
import app.novelassistant.db.Part as DbPart
import app.novelassistant.db.Project as DbProject
import app.novelassistant.db.Scene as DbScene
import app.novelassistant.db.Tag as DbTag

/** Unknown enum strings (e.g. from a newer app version's backup) fall back to a safe default. */
internal inline fun <reified E : Enum<E>> parseEnum(value: String, default: E): E =
    enumValues<E>().firstOrNull { it.name == value } ?: default

internal fun DbProject.toDomain() = Project(
    id = id, title = title, genre = genre, premise = premise,
    targetWordCount = target_word_count?.toInt(), createdAt = created_at, updatedAt = updated_at,
)

internal fun SelectAllWithWordCount.toDomain() = ProjectSummary(
    project = Project(
        id = id, title = title, genre = genre, premise = premise,
        targetWordCount = target_word_count?.toInt(), createdAt = created_at, updatedAt = updated_at,
    ),
    wordCount = word_count.toInt(),
)

internal fun DbPart.toDomain() = Part(
    id = id, projectId = project_id, title = title, synopsis = synopsis, orderIndex = order_index.toInt(),
)

internal fun SelectChaptersByProject.toDomain() = Chapter(
    id = id, projectId = project_id, partId = part_id, title = title, synopsis = synopsis,
    povCharacterId = pov_character_id, status = parseEnum(status, WritingStatus.IDEA), notes = notes,
    orderIndex = order_index.toInt(), wordCount = word_count.toInt(), createdAt = created_at, updatedAt = updated_at,
)

internal fun SelectChapterById.toDomain() = Chapter(
    id = id, projectId = project_id, partId = part_id, title = title, synopsis = synopsis,
    povCharacterId = pov_character_id, status = parseEnum(status, WritingStatus.IDEA), notes = notes,
    orderIndex = order_index.toInt(), wordCount = word_count.toInt(), createdAt = created_at, updatedAt = updated_at,
)

internal fun DbScene.toDomain() = Scene(
    id = id, chapterId = chapter_id, title = title, synopsis = synopsis, povCharacterId = pov_character_id,
    status = parseEnum(status, WritingStatus.IDEA), notes = notes, orderIndex = order_index.toInt(),
    contentMarkdown = content_md, wordCount = word_count.toInt(), createdAt = created_at, updatedAt = updated_at,
)

internal fun DbTag.toDomain() = Tag(id = id, projectId = project_id, name = name)

internal fun Bible_entity.toDomain() = BibleEntity(
    id = id, projectId = project_id, type = parseEnum(type, EntityType.LORE), name = name,
    description = description, notes = notes, createdAt = created_at, updatedAt = updated_at,
)

internal fun Entity_attribute.toDomain() = EntityAttribute(
    id = id, entityId = entity_id, key = attr_key,
    valueType = parseEnum(value_type, AttributeValueType.TEXT), value = attr_value,
    validFromChapterId = valid_from_chapter_id, validUntilChapterId = valid_until_chapter_id,
    createdAt = created_at, updatedAt = updated_at,
)

internal fun Entity_relationship.toDomain() = EntityRelationship(
    id = id, fromEntityId = from_entity_id, toEntityId = to_entity_id, type = relation_type, notes = notes,
)

internal fun Entity_appearance.toDomain() = EntityAppearance(
    entityId = entity_id, chapterId = chapter_id, sceneId = scene_id,
    source = parseEnum(source, AppearanceSource.MANUAL),
)

internal fun Timeline_event.toDomain() = TimelineEvent(
    id = id, projectId = project_id, title = title, description = description,
    storyTimeLabel = story_time_label, sortKey = sort_key, chapterId = chapter_id, sceneId = scene_id,
    createdAt = created_at, updatedAt = updated_at,
)
