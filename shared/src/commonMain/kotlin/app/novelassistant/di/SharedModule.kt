package app.novelassistant.di

import app.novelassistant.data.db.SqlDriverFactory
import app.novelassistant.data.db.createDatabase
import app.novelassistant.data.repository.SqlBibleRepository
import app.novelassistant.data.repository.SqlManuscriptRepository
import app.novelassistant.data.repository.SqlProjectRepository
import app.novelassistant.data.repository.SqlTagRepository
import app.novelassistant.data.repository.SqlTimelineRepository
import app.novelassistant.domain.repository.BibleRepository
import app.novelassistant.domain.repository.ManuscriptRepository
import app.novelassistant.domain.repository.ProjectRepository
import app.novelassistant.domain.repository.TagRepository
import app.novelassistant.domain.repository.TimelineRepository
import app.novelassistant.ui.projects.ProjectListViewModel
import app.novelassistant.util.AppClock
import app.novelassistant.util.IdGenerator
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Platform bindings. Each platform must provide:
 *  - [SqlDriverFactory]
 *  - a [kotlinx.coroutines.CoroutineDispatcher] for database I/O
 */
expect fun platformModule(): Module

val dataModule = module {
    single<AppClock> { AppClock.System }
    single<IdGenerator> { IdGenerator.Uuid }
    single { createDatabase(get<SqlDriverFactory>().create()) }
    single<ProjectRepository> { SqlProjectRepository(get(), get(), get(), get()) }
    single<ManuscriptRepository> { SqlManuscriptRepository(get(), get(), get(), get()) }
    single<TagRepository> { SqlTagRepository(get(), get(), get()) }
    single<BibleRepository> { SqlBibleRepository(get(), get(), get(), get()) }
    single<TimelineRepository> { SqlTimelineRepository(get(), get(), get(), get()) }
}

val viewModelModule = module {
    viewModelOf(::ProjectListViewModel)
}

fun sharedModules(): List<Module> = listOf(platformModule(), dataModule, viewModelModule)
