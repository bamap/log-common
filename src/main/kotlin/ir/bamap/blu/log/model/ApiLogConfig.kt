package ir.bamap.blu.log.model

import ir.bamap.blu.log.enums.LogLevel

class ApiLogConfig(
    val serviceName: String = "",
    val method: String = "",
    val url: String? = null,
    logLevel: LogLevel = LogLevel.INFO,
    methodName: String = "",
    slowThresholdMs: Int,
    maskArgs: Array<String> = emptyArray(),
    ignoreArgs: Array<String> = emptyArray(),
    maskResultFields: Array<String> = emptyArray(),
    ignoreResultFields: Array<String> = emptyArray()
) : LogConfig(logLevel, methodName, slowThresholdMs, maskArgs, ignoreArgs, maskResultFields, ignoreResultFields) {
}