package ir.bamap.blu.log.model

import ir.bamap.blu.log.enums.LogLevel
import ir.bamap.blu.util.RandomUtil
import java.util.concurrent.atomic.AtomicLong

open class LogConfig(
    val logLevel: LogLevel = LogLevel.INFO,
    val methodName: String = "",
    val slowThresholdMs: Int,
    val maskArgs: Array<String> = emptyArray(),
    val ignoreArgs: Array<String> = emptyArray(),
    val maskResultFields: Array<String> = emptyArray(),
    val ignoreResultFields: Array<String> = emptyArray()
) {

    val groupId: String = PREFIX_LOG + LOG_COUNTER.incrementAndGet()
        .toString().reversed().chunked(3)
        .map { it.reversed() }
        .reversed()
        .mapIndexed { index, chunk -> if (index == 0) chunk.padStart(3, '0') else chunk }
        .joinToString("-")

    companion object {
        private val PREFIX_LOG = RandomUtil.nextString(3, RandomUtil.BIG_LETTERS).uppercase() + "-"
        private var LOG_COUNTER: AtomicLong = AtomicLong(0)
    }
}