package app.novelassistant.domain.model

enum class EntityType { CHARACTER, LOCATION, ITEM, LORE }

enum class AttributeValueType { TEXT, NUMBER, DATE, BOOLEAN }

enum class AppearanceSource { MANUAL, DETECTED }

data class BibleEntity(
    val id: String,
    val projectId: String,
    val type: EntityType,
    val name: String,
    val description: String = "",
    val notes: String = "",
    val createdAt: Long,
    val updatedAt: Long,
)

/**
 * A typed fact about an entity, e.g. eye colour = green, age = 34.
 * Optionally scoped to a chapter range, e.g. status = dead from chapter 12 onward.
 */
data class EntityAttribute(
    val id: String,
    val entityId: String,
    val key: String,
    val valueType: AttributeValueType,
    val value: String,
    val validFromChapterId: String? = null,
    val validUntilChapterId: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
)

data class EntityRelationship(
    val id: String,
    val fromEntityId: String,
    val toEntityId: String,
    val type: String,
    val notes: String = "",
)

data class EntityAppearance(
    val entityId: String,
    val chapterId: String,
    val sceneId: String? = null,
    val source: AppearanceSource,
)

data class TimelineEvent(
    val id: String,
    val projectId: String,
    val title: String,
    val description: String = "",
    /** Free-text in-story time, e.g. "Day 3, dawn". */
    val storyTimeLabel: String = "",
    /** Orders events in story time (smaller = earlier). */
    val sortKey: Long,
    val chapterId: String? = null,
    val sceneId: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
)
