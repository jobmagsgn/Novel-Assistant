package app.novelassistant.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.novelassistant.data.db.toDomain
import app.novelassistant.db.NovelDatabase
import app.novelassistant.domain.model.AppearanceSource
import app.novelassistant.domain.model.AttributeValueType
import app.novelassistant.domain.model.BibleEntity
import app.novelassistant.domain.model.EntityAppearance
import app.novelassistant.domain.model.EntityAttribute
import app.novelassistant.domain.model.EntityRelationship
import app.novelassistant.domain.model.EntityType
import app.novelassistant.domain.repository.BibleRepository
import app.novelassistant.util.AppClock
import app.novelassistant.util.IdGenerator
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlBibleRepository(
    private val db: NovelDatabase,
    private val io: CoroutineDispatcher,
    private val clock: AppClock,
    private val ids: IdGenerator,
) : BibleRepository {
    private val q get() = db.bibleQueries

    override fun observeEntities(projectId: String, type: EntityType?): Flow<List<BibleEntity>> {
        val query = if (type == null) q.selectEntitiesByProject(projectId) else q.selectEntitiesByType(projectId, type.name)
        return query.asFlow().mapToList(io).map { rows -> rows.map { it.toDomain() } }
    }

    override suspend fun getEntity(id: String): BibleEntity? = withContext(io) {
        q.selectEntityById(id).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun createEntity(projectId: String, type: EntityType, name: String): BibleEntity =
        withContext(io) {
            val now = clock.nowMillis()
            val entity = BibleEntity(ids.newId(), projectId, type, name.trim(), createdAt = now, updatedAt = now)
            q.insertEntity(entity.id, projectId, type.name, entity.name, "", "", now, now)
            entity
        }

    override suspend fun updateEntity(entity: BibleEntity) = io.exec {
        q.updateEntity(entity.type.name, entity.name, entity.description, entity.notes, clock.nowMillis(), entity.id)
    }

    override suspend fun deleteEntity(id: String) = io.exec { q.deleteEntity(id) }

    override suspend fun getAliases(entityId: String): List<String> = withContext(io) {
        q.selectAliases(entityId).executeAsList()
    }

    override suspend fun addAlias(entityId: String, alias: String) = io.exec {
        val clean = alias.trim()
        if (clean.isNotEmpty()) q.insertAlias(entityId, clean)
    }

    override suspend fun removeAlias(entityId: String, alias: String) = io.exec { q.deleteAlias(entityId, alias) }

    override fun observeAttributes(entityId: String): Flow<List<EntityAttribute>> =
        q.selectAttributes(entityId).asFlow().mapToList(io).map { rows -> rows.map { it.toDomain() } }

    override suspend fun addAttribute(
        entityId: String,
        key: String,
        valueType: AttributeValueType,
        value: String,
        validFromChapterId: String?,
        validUntilChapterId: String?,
    ): EntityAttribute = withContext(io) {
        val now = clock.nowMillis()
        val attr = EntityAttribute(
            ids.newId(), entityId, key.trim(), valueType, value.trim(),
            validFromChapterId, validUntilChapterId, now, now,
        )
        q.insertAttribute(
            attr.id, entityId, attr.key, valueType.name, attr.value,
            validFromChapterId, validUntilChapterId, now, now,
        )
        attr
    }

    override suspend fun updateAttribute(attribute: EntityAttribute) = io.exec {
        q.updateAttribute(
            attribute.key, attribute.valueType.name, attribute.value,
            attribute.validFromChapterId, attribute.validUntilChapterId, clock.nowMillis(), attribute.id,
        )
    }

    override suspend fun deleteAttribute(id: String) = io.exec { q.deleteAttribute(id) }

    override suspend fun getRelationships(entityId: String): List<EntityRelationship> = withContext(io) {
        q.selectRelationships(entityId).executeAsList().map { it.toDomain() }
    }

    override suspend fun addRelationship(
        fromEntityId: String,
        toEntityId: String,
        type: String,
        notes: String,
    ): EntityRelationship = withContext(io) {
        val rel = EntityRelationship(ids.newId(), fromEntityId, toEntityId, type.trim(), notes)
        q.insertRelationship(rel.id, fromEntityId, toEntityId, rel.type, notes)
        rel
    }

    override suspend fun deleteRelationship(id: String) = io.exec { q.deleteRelationship(id) }

    override suspend fun getAppearances(entityId: String): List<EntityAppearance> = withContext(io) {
        q.selectAppearances(entityId).executeAsList().map { it.toDomain() }
    }

    override suspend fun addAppearance(entityId: String, chapterId: String, sceneId: String?, source: AppearanceSource) =
        io.exec { q.insertAppearance(entityId, chapterId, sceneId, source.name) }

    override suspend fun removeAppearance(entityId: String, chapterId: String, sceneId: String?) =
        io.exec { q.deleteAppearance(entityId, chapterId, sceneId) }
}
