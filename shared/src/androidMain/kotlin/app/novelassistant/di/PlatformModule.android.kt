package app.novelassistant.di

import app.novelassistant.data.db.AndroidSqlDriverFactory
import app.novelassistant.data.db.SqlDriverFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single<SqlDriverFactory> { AndroidSqlDriverFactory(androidContext()) }
    single<CoroutineDispatcher> { Dispatchers.IO }
}
