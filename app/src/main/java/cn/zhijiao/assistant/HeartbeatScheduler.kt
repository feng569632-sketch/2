package cn.zhijiao.assistant

import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.currentCoroutineContext
import kotlin.random.Random

/**
 * Interval scheduler for application-side periodic work.
 * The caller owns the coroutine scope and the work performed on each tick.
 * It does not fabricate elapsed time: consumers must measure elapsed time
 * with a monotonic clock and persist only confirmed server responses.
 */
class HeartbeatScheduler(
    private val minSeconds: Int = 10,
    private val maxSeconds: Int = 50,
    private val random: Random = Random.Default
) {
    init {
        require(minSeconds > 0) { "minSeconds must be positive" }
        require(maxSeconds >= minSeconds) { "maxSeconds must be >= minSeconds" }
    }

    fun nextIntervalMillis(): Long =
        random.nextInt(minSeconds, maxSeconds + 1).toLong() * 1_000L

    suspend fun run(onTick: suspend (intervalMillis: Long) -> Unit) {
        while (currentCoroutineContext().isActive) {
            val interval = nextIntervalMillis()
            delay(interval)
            if (currentCoroutineContext().isActive) onTick(interval)
        }
    }
}
