package app.novelassistant.data.db

import app.cash.sqldelight.db.SqlDriver
import app.novelassistant.db.NovelDatabase

/** Creates the platform SQLite driver. Implementations must enable foreign keys. */
fun interface SqlDriverFactory {
    fun create(): SqlDriver
}

fun createDatabase(driver: SqlDriver): NovelDatabase = NovelDatabase(driver)
