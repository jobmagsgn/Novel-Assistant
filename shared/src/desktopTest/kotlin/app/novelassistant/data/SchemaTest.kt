package app.novelassistant.data

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.novelassistant.db.NovelDatabase
import java.io.File
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SchemaTest {

    private fun userVersion(driver: JdbcSqliteDriver): Long =
        driver.executeQuery(null, "PRAGMA user_version", { c -> QueryResult.Value(if (c.next().value) c.getLong(0) else null) }, 0).value ?: 0

    @Test fun freshDatabaseIsAtCurrentVersion() {
        val file = File.createTempFile("novel", ".db").apply { delete(); deleteOnExit() }
        val driver = JdbcSqliteDriver("jdbc:sqlite:${file.absolutePath}", Properties(), NovelDatabase.Schema)
        assertEquals(NovelDatabase.Schema.version, userVersion(driver))
        driver.close()
    }

    /**
     * Opens every committed schema snapshot (databases/N.db), migrates it to the current version
     * and checks the app's queries still work. Guards against shipping a migration that breaks upgrades.
     */
    @Test fun everySnapshotMigratesToCurrent() {
        val dir = File("src/commonMain/sqldelight/databases")
        val snapshots = dir.listFiles { f -> f.name.matches(Regex("""\d+\.db""")) }.orEmpty()
        assertTrue(snapshots.isNotEmpty(), "No schema snapshots found in $dir — run generateCommonMainNovelDatabaseSchema")
        for (snapshot in snapshots) {
            val from = snapshot.nameWithoutExtension.toLong()
            val copy = File.createTempFile("migrate", ".db").apply { deleteOnExit() }
            snapshot.copyTo(copy, overwrite = true)
            val driver = JdbcSqliteDriver("jdbc:sqlite:${copy.absolutePath}", Properties().apply { put("foreign_keys", "true") })
            NovelDatabase.Schema.migrate(driver, from, NovelDatabase.Schema.version)
            val db = NovelDatabase(driver)
            db.projectQueries.insert("p", "T", null, null, null, 0, 0)
            assertEquals(1, db.projectQueries.selectAllWithWordCount().executeAsList().size)
            driver.close()
        }
    }
}
