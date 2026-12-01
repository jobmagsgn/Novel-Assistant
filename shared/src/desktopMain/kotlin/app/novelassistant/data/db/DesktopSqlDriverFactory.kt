package app.novelassistant.data.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.novelassistant.db.NovelDatabase
import java.io.File
import java.util.Properties

/** @param databaseFile file path, or null for an in-memory database (tests). */
class DesktopSqlDriverFactory(private val databaseFile: File?) : SqlDriverFactory {
    override fun create(): SqlDriver {
        val url = if (databaseFile == null) {
            JdbcSqliteDriver.IN_MEMORY
        } else {
            databaseFile.parentFile?.mkdirs()
            "jdbc:sqlite:${databaseFile.absolutePath}"
        }
        val props = Properties().apply {
            put("foreign_keys", "true")
            if (databaseFile != null) put("journal_mode", "WAL")
        }
        // Creates the schema on first run and migrates older databases (tracked via PRAGMA user_version).
        return JdbcSqliteDriver(url, props, NovelDatabase.Schema)
    }

    companion object {
        fun defaultFile(): File = File(System.getProperty("user.home"), ".novelassistant/novel_assistant.db")
    }
}
