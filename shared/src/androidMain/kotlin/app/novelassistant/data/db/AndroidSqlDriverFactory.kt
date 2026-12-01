package app.novelassistant.data.db

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import app.novelassistant.db.NovelDatabase

class AndroidSqlDriverFactory(private val context: Context) : SqlDriverFactory {
    override fun create(): SqlDriver = AndroidSqliteDriver(
        schema = NovelDatabase.Schema,
        context = context,
        name = DATABASE_NAME,
        callback = object : AndroidSqliteDriver.Callback(NovelDatabase.Schema) {
            override fun onConfigure(db: SupportSQLiteDatabase) {
                super.onConfigure(db)
                db.setForeignKeyConstraintsEnabled(true)
                // WAL: committed writes survive crashes and readers never block the autosave writer.
                db.enableWriteAheadLogging()
            }
        },
    )

    companion object {
        const val DATABASE_NAME = "novel_assistant.db"
    }
}
