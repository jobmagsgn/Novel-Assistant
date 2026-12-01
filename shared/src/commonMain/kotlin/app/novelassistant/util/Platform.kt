package app.novelassistant.util

import kotlin.time.Clock as KotlinClock
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** Injectable time source so tests can control timestamps. */
fun interface AppClock {
    fun nowMillis(): Long

    companion object {
        val System = AppClock { KotlinClock.System.now().toEpochMilliseconds() }
    }
}

/** Injectable ID source. Production uses random UUIDs so projects can be merged/imported safely. */
fun interface IdGenerator {
    fun newId(): String

    companion object {
        @OptIn(ExperimentalUuidApi::class)
        val Uuid = IdGenerator { kotlin.uuid.Uuid.random().toString() }
    }
}
