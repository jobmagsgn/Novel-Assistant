package app.novelassistant.di

import app.novelassistant.data.db.DesktopSqlDriverFactory
import app.novelassistant.data.db.SqlDriverFactory
import app.novelassistant.domain.repository.BibleRepository
import app.novelassistant.domain.repository.ManuscriptRepository
import app.novelassistant.domain.repository.ProjectRepository
import app.novelassistant.domain.repository.TagRepository
import app.novelassistant.domain.repository.TimelineRepository
import app.novelassistant.ui.projects.ProjectListViewModel
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertNotNull

/** Resolves the whole production DI graph so a wiring mistake fails CI instead of crashing on launch. */
class KoinGraphTest {
    @AfterTest fun tearDown() = stopKoin()

    @Test fun everyBindingResolves() {
        val koin = startKoin {
            allowOverride(true)
            modules(sharedModules() + module { single<SqlDriverFactory> { DesktopSqlDriverFactory(null) } })
        }.koin
        assertNotNull(koin.get<ProjectRepository>())
        assertNotNull(koin.get<ManuscriptRepository>())
        assertNotNull(koin.get<TagRepository>())
        assertNotNull(koin.get<BibleRepository>())
        assertNotNull(koin.get<TimelineRepository>())
        assertNotNull(koin.get<ProjectListViewModel>())
    }
}
