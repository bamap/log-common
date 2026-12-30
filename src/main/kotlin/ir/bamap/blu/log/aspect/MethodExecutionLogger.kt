package ir.bamap.blu.log.aspect

import ir.bamap.blu.info.execution.service.ExecutionContextInfoService
import ir.bamap.blu.log.LogUtil
import ir.bamap.blu.log.MethodCallInfoModel
import ir.bamap.blu.log.debugByParam
import ir.bamap.blu.log.enums.LogLevel
import ir.bamap.blu.log.errorByParam
import ir.bamap.blu.log.formatter.JsonMethodArgumentsFormatter
import ir.bamap.blu.log.formatter.MethodArgumentsFormatter
import ir.bamap.blu.log.infoByParam
import ir.bamap.blu.log.model.LogConfig
import ir.bamap.blu.log.warnByParam
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.reflect.MethodSignature
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.util.concurrent.ConcurrentHashMap

open class MethodExecutionLogger(
    protected val executionContextInfoService: ExecutionContextInfoService,
    protected val argumentsFormatter: MethodArgumentsFormatter = JsonMethodArgumentsFormatter()
) {

    protected val loggerMap: MutableMap<String, Logger> = ConcurrentHashMap()

    companion object {
        protected const val LOG_GROUP_ID = "groupId"
    }

    open fun executeMethodAndLog(joinPoint: ProceedingJoinPoint, logConfig: LogConfig): Any? {
        val startTime = System.currentTimeMillis()
        val result: Any?

        val methodInfo = initMethodExecutionInfo(joinPoint, logConfig)

        logMethodExecutionStarted(methodInfo, logConfig)

        try {
            result = joinPoint.proceed()
        } catch (throwable: Throwable) {
            val duration = System.currentTimeMillis() - startTime
            logMethodExecutionFailed(methodInfo.copy(duration = duration), throwable, logConfig)
            throw throwable
        }

        val duration = System.currentTimeMillis() - startTime

        val resultFormatted = argumentsFormatter.formatResult(
            result, logConfig.maskResultFields, logConfig.ignoreResultFields
        )
        val runMethodInfo = methodInfo.copy(result = resultFormatted, duration = duration)
        logMethodExecutionCompleted(runMethodInfo, logConfig)

        logMethodExecutionIfSlow(runMethodInfo, logConfig, duration)
        return result
    }

    protected fun initMethodExecutionInfo(joinPoint: ProceedingJoinPoint, logConfig: LogConfig): MethodCallInfoModel {

        val signature = joinPoint.signature as MethodSignature
        val argumentsMap = signature.parameterNames
            .zip(joinPoint.args)
            .toMap()

        val arguments = argumentsFormatter.formatArguments(argumentsMap, logConfig.maskArgs, logConfig.ignoreArgs)

        val requestInfo = executionContextInfoService.getInfo()
        val executionContext = requestInfo.getLogArguments()

        return MethodCallInfoModel(
            signature.declaringType?.simpleName ?: signature.declaringTypeName,
            signature.declaringTypeName,
            signature.name,
            arguments,
            executionContext
        )
    }

    protected open fun logMethodExecutionIfSlow(
        methodInfo: MethodCallInfoModel,
        logConfig: LogConfig,
        duration: Long
    ) {
        if (duration < logConfig.slowThresholdMs)
            return

        val logger = getLoggerByJoinPoint(methodInfo.clsName)
        val arguments = mapOf(
            LOG_GROUP_ID to logConfig.groupId,
            "duration" to duration,
            "context" to methodInfo.executionContext,
            "method" to methodInfo.getFullMethodSignatureMap(),
        )

        logger.warnByParam("Slow method", arguments)
    }

    protected open fun logMethodExecutionStarted(methodInfo: MethodCallInfoModel, logConfig: LogConfig) {

        val arguments = getInitLogArguments(methodInfo, logConfig)
        val message = getExecutionStartedMessage(methodInfo, logConfig)

        log(methodInfo.cls, message, arguments, logConfig.logLevel)
    }

    protected open fun logMethodExecutionCompleted(methodInfo: MethodCallInfoModel, logConfig: LogConfig) {
        val arguments = getInitLogArguments(methodInfo, logConfig)
        arguments["method"] = methodInfo.getFullMethodSignatureMap()
        val message = getExecutionCompletedMessage(methodInfo, logConfig)

        log(methodInfo.cls, message, arguments, logConfig.logLevel)
    }

    protected open fun logMethodExecutionFailed(
        methodInfo: MethodCallInfoModel,
        throwable: Throwable?,
        logConfig: LogConfig
    ) {
        val logger = getLoggerByJoinPoint(methodInfo.cls)

        val logArguments = getInitLogArguments(methodInfo, logConfig)
        logArguments["cause"] = throwable
        logArguments["stack"] = LogUtil.getStackTrace(throwable).take(2000)

        val message = getExecutionFailedMessage(methodInfo, logConfig)
        logger.errorByParam(message, logArguments)
    }

    protected open fun getLoggerByJoinPoint(cls: String): Logger {
        return loggerMap.computeIfAbsent(cls) { LoggerFactory.getLogger(it) }
    }

    protected fun log(cls: String, message: String, arguments: Map<String, Any?>, level: LogLevel) {
        val logger = getLoggerByJoinPoint(cls)
        if (level == LogLevel.INFO)
            logger.infoByParam(message, arguments)
        else // its DEBUG
            logger.debugByParam(message, arguments)
    }

    protected open fun getExecutionStartedMessage(methodInfo: MethodCallInfoModel, logConfig: LogConfig): String {
        return "⚙️ ⏳ Method execution started"
    }

    protected open fun getExecutionCompletedMessage(methodInfo: MethodCallInfoModel, logConfig: LogConfig): String {
        return "⚙️ ✅ Method execution succeeded"
    }

    protected open fun getExecutionFailedMessage(methodInfo: MethodCallInfoModel, logConfig: LogConfig): String {
        return "⚙️ ❌ Method execution failed"
    }

    protected open fun getInitLogArguments(methodInfo: MethodCallInfoModel, logConfig: LogConfig): MutableMap<String, Any?> {
        return mutableMapOf(
            LOG_GROUP_ID to logConfig.groupId,
            "context" to methodInfo.executionContext,
            "method" to methodInfo.getMethodSignatureMap()
        )
    }
}