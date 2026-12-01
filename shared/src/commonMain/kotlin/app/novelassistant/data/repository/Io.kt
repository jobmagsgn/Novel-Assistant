package app.novelassistant.data.repository

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/** Runs a database write on [this] dispatcher and discards the row count. */
internal suspend inline fun CoroutineDispatcher.exec(crossinline block: () -> Any?) {
    withContext(this) { block() }
}
