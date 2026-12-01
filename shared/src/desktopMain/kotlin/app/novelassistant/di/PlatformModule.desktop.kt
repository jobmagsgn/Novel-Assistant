package app.novelassistant.di

import app.novelassistant.data.db.DesktopSqlDriverFactory
import app.novelassistant.data.db.SqlDriverFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single<SqlDriverFactory> { DesktopSqlDriverFactory(DesktopSqlDriverFactory.defaultFile()) }
    single<CoroutineDispatcher> { Dispatchers.IO }
}
