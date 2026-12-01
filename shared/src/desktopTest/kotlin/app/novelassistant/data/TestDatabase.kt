package app.novelassistant.data

import app.novelassistant.data.db.DesktopSqlDriverFactory
import app.novelassistant.data.db.createDatabase
import app.novelassistant.db.NovelDatabase
import app.novelassistant.util.AppClock
import app.novelassistant.util.IdGenerator
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope

/** Deterministic clock and ids for repository tests. */
class TestEnv(scope: TestScope) {
    val driver = DesktopSqlDriverFactory(null).create()
    val db: NovelDatabase = createDatabase(driver)
    val io: CoroutineDispatcher = StandardTestDispatcher(scope.testScheduler)
    var now = 1_000L
    val clock = AppClock { now++ }
    private var nextId = 0
    val ids = IdGenerator { "id-${nextId++}" }
}
