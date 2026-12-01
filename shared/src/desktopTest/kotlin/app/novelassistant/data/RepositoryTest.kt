package app.novelassistant.data

import app.novelassistant.data.repository.SqlBibleRepository
import app.novelassistant.data.repository.SqlManuscriptRepository
import app.novelassistant.data.repository.SqlProjectRepository
import app.novelassistant.data.repository.SqlTagRepository
import app.novelassistant.data.repository.SqlTimelineRepository
import app.novelassistant.domain.model.AppearanceSource
import app.novelassistant.domain.model.AttributeValueType
import app.novelassistant.domain.model.EntityType
import app.novelassistant.domain.model.WritingStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RepositoryTest {

    @Test fun projectCrudAndWordCountAggregation() = runTest {
        val env = TestEnv(this)
        val projects = SqlProjectRepository(env.db, env.io, env.clock, env.ids)
        val manuscript = SqlManuscriptRepository(env.db, env.io, env.clock, env.ids)

        val p = projects.createProject("  My Novel  ", genre = "Fantasy", targetWordCount = 80_000)
        assertEquals("My Novel", p.title)

        val ch1 = manuscript.createChapter(p.id, "One")
        val ch2 = manuscript.createChapter(p.id, "Two")
        val s1 = manuscript.createScene(ch1.id, "Opening")
        val s2 = manuscript.createScene(ch2.id, "Middle")
        manuscript.updateSceneContent(s1.id, "The quick brown fox.")
        manuscript.updateSceneContent(s2.id, "Jumps *over* the lazy dog.")

        val summary = projects.observeProjects().first().single()
        assertEquals(9, summary.wordCount)
        assertEquals(4, manuscript.getChapter(ch1.id)!!.wordCount)
        assertEquals(80_000, summary.project.targetWordCount)

        projects.updateProject(summary.project.copy(title = "Renamed"))
        assertEquals("Renamed", projects.getProject(p.id)!!.title)
    }

    @Test fun orderIndexesAppendAndReorder() = runTest {
        val env = TestEnv(this)
        val projects = SqlProjectRepository(env.db, env.io, env.clock, env.ids)
        val manuscript = SqlManuscriptRepository(env.db, env.io, env.clock, env.ids)
        val p = projects.createProject("Book")
        val a = manuscript.createChapter(p.id, "A")
        val b = manuscript.createChapter(p.id, "B")
        val c = manuscript.createChapter(p.id, "C")
        assertEquals(listOf(0, 1, 2), listOf(a, b, c).map { it.orderIndex })

        manuscript.reorderChapters(listOf(c.id, a.id, b.id))
        assertEquals(listOf("C", "A", "B"), manuscript.observeChapters(p.id).first().map { it.title })

        // Moving a scene into another chapter.
        val s = manuscript.createScene(a.id, "Wanderer")
        val t = manuscript.createScene(b.id, "Stayer")
        manuscript.reorderScenes(b.id, listOf(s.id, t.id))
        assertEquals(listOf("Wanderer", "Stayer"), manuscript.observeScenes(b.id).first().map { it.title })
        assertTrue(manuscript.observeScenes(a.id).first().isEmpty())
    }

    @Test fun metadataUpdatesDoNotTouchProse() = runTest {
        val env = TestEnv(this)
        val projects = SqlProjectRepository(env.db, env.io, env.clock, env.ids)
        val manuscript = SqlManuscriptRepository(env.db, env.io, env.clock, env.ids)
        val p = projects.createProject("Book")
        val ch = manuscript.createChapter(p.id, "One")
        val scene = manuscript.createScene(ch.id, "S")
        manuscript.updateSceneContent(scene.id, "Precious words here.")

        val stale = scene // has empty contentMarkdown
        manuscript.updateScene(stale.copy(title = "New title", status = WritingStatus.DRAFTING))

        val reloaded = manuscript.getScene(scene.id)!!
        assertEquals("Precious words here.", reloaded.contentMarkdown)
        assertEquals("New title", reloaded.title)
        assertEquals(WritingStatus.DRAFTING, reloaded.status)
    }

    @Test fun deletingProjectCascadesEverything() = runTest {
        val env = TestEnv(this)
        val projects = SqlProjectRepository(env.db, env.io, env.clock, env.ids)
        val manuscript = SqlManuscriptRepository(env.db, env.io, env.clock, env.ids)
        val bible = SqlBibleRepository(env.db, env.io, env.clock, env.ids)
        val timeline = SqlTimelineRepository(env.db, env.io, env.clock, env.ids)
        val tags = SqlTagRepository(env.db, env.io, env.ids)

        val p = projects.createProject("Doomed")
        val ch = manuscript.createChapter(p.id, "One")
        val scene = manuscript.createScene(ch.id, "S")
        val kat = bible.createEntity(p.id, EntityType.CHARACTER, "Katherine")
        bible.addAttribute(kat.id, "eye colour", AttributeValueType.TEXT, "green")
        bible.addAppearance(kat.id, ch.id, scene.id, AppearanceSource.MANUAL)
        val ev = timeline.createEvent(p.id, "Battle", sortKey = 10)
        timeline.linkEntity(ev.id, kat.id)
        val tag = tags.getOrCreateTag(p.id, "flashback")
        tags.tagScene(scene.id, tag.id)

        projects.deleteProject(p.id)

        assertNull(manuscript.getChapter(ch.id))
        assertNull(manuscript.getScene(scene.id))
        assertNull(bible.getEntity(kat.id))
        assertNull(timeline.getEvent(ev.id))
        assertTrue(tags.observeTags(p.id).first().isEmpty())
        assertEquals(0L, env.db.bibleQueries.selectAttributes(kat.id).executeAsList().size.toLong())
    }

    @Test fun deletingPovCharacterNullsReference() = runTest {
        val env = TestEnv(this)
        val projects = SqlProjectRepository(env.db, env.io, env.clock, env.ids)
        val manuscript = SqlManuscriptRepository(env.db, env.io, env.clock, env.ids)
        val bible = SqlBibleRepository(env.db, env.io, env.clock, env.ids)
        val p = projects.createProject("Book")
        val ch = manuscript.createChapter(p.id, "One")
        val hero = bible.createEntity(p.id, EntityType.CHARACTER, "Hero")
        manuscript.updateChapter(ch.copy(povCharacterId = hero.id))
        assertEquals(hero.id, manuscript.getChapter(ch.id)!!.povCharacterId)

        bible.deleteEntity(hero.id)
        val after = manuscript.getChapter(ch.id)!!
        assertNull(after.povCharacterId)
        assertEquals("One", after.title)
    }

    @Test fun bibleAliasesAttributesRelationships() = runTest {
        val env = TestEnv(this)
        val projects = SqlProjectRepository(env.db, env.io, env.clock, env.ids)
        val manuscript = SqlManuscriptRepository(env.db, env.io, env.clock, env.ids)
        val bible = SqlBibleRepository(env.db, env.io, env.clock, env.ids)
        val p = projects.createProject("Book")
        val ch12 = manuscript.createChapter(p.id, "Twelve")

        val kat = bible.createEntity(p.id, EntityType.CHARACTER, "Katherine")
        val tom = bible.createEntity(p.id, EntityType.CHARACTER, "Tom")
        bible.addAlias(kat.id, "Kat")
        bible.addAlias(kat.id, "Kat") // duplicate ignored
        bible.addAlias(kat.id, "  ")  // blank ignored
        assertEquals(listOf("Kat"), bible.getAliases(kat.id))

        bible.addAttribute(kat.id, "age", AttributeValueType.NUMBER, "34")
        bible.addAttribute(kat.id, "status", AttributeValueType.TEXT, "dead", validFromChapterId = ch12.id)
        val attrs = bible.observeAttributes(kat.id).first()
        assertEquals(listOf("age", "status"), attrs.map { it.key })
        assertEquals(ch12.id, attrs.last().validFromChapterId)

        bible.addRelationship(kat.id, tom.id, "sister of")
        assertEquals(1, bible.getRelationships(tom.id).size)

        assertEquals(listOf("Katherine", "Tom"), bible.observeEntities(p.id, EntityType.CHARACTER).first().map { it.name })
        assertTrue(bible.observeEntities(p.id, EntityType.LOCATION).first().isEmpty())
    }

    @Test fun tagsAreUniquePerProject() = runTest {
        val env = TestEnv(this)
        val projects = SqlProjectRepository(env.db, env.io, env.clock, env.ids)
        val tags = SqlTagRepository(env.db, env.io, env.ids)
        val p = projects.createProject("Book")
        val a = tags.getOrCreateTag(p.id, "romance")
        val b = tags.getOrCreateTag(p.id, " romance ")
        assertEquals(a.id, b.id)
    }

    @Test fun timelineSortsByStoryTime() = runTest {
        val env = TestEnv(this)
        val projects = SqlProjectRepository(env.db, env.io, env.clock, env.ids)
        val timeline = SqlTimelineRepository(env.db, env.io, env.clock, env.ids)
        val p = projects.createProject("Book")
        timeline.createEvent(p.id, "Wedding", sortKey = 30)
        timeline.createEvent(p.id, "Birth", sortKey = 1)
        timeline.createEvent(p.id, "War", sortKey = 20)
        assertEquals(listOf("Birth", "War", "Wedding"), timeline.observeEvents(p.id).first().map { it.title })
    }
}
