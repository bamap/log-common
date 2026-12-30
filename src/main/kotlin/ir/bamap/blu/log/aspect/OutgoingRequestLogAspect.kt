package ir.bamap.blu.log.aspect

import ir.bamap.blu.info.execution.service.ExecutionContextInfoService
import ir.bamap.blu.log.MethodCallInfoModel
import ir.bamap.blu.log.annotation.*
import ir.bamap.blu.log.formatter.JsonMethodArgumentsFormatter
import ir.bamap.blu.log.formatter.MethodArgumentsFormatter
import ir.bamap.blu.log.model.ApiLogConfig
import ir.bamap.blu.log.model.LogConfig
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.reflect.MethodSignature
import org.springframework.core.annotation.AnnotationUtils
import org.springframework.web.bind.annotation.RequestMethod
import kotlin.jvm.java

@Aspect
class OutgoingRequestLogAspect(
    requestInfoService: ExecutionContextInfoService,
    argumentsFormatter: MethodArgumentsFormatter = JsonMethodArgumentsFormatter()
) : MethodExecutionLogger(requestInfoService, argumentsFormatter) {
    // Exchange
    @Around("@annotation(annotation)")
    fun getExchangeLogAround(joinPoint: ProceedingJoinPoint, annotation: LoggableGetExchange): Any? {
        val logConfig = ApiLogConfig(
            getServiceName(joinPoint), RequestMethod.GET.name, annotation.value,
            annotation.level, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }

    @Around("@annotation(annotation)")
    fun postExchangeLogAround(joinPoint: ProceedingJoinPoint, annotation: LoggablePostExchange): Any? {
        val logConfig = ApiLogConfig(
            getServiceName(joinPoint), RequestMethod.GET.name, annotation.value,
            annotation.level, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }

    @Around("@annotation(annotation)")
    fun putExchangeLogAround(joinPoint: ProceedingJoinPoint, annotation: LoggablePutExchange): Any? {
        val logConfig = ApiLogConfig(
            getServiceName(joinPoint), RequestMethod.GET.name, annotation.value,
            annotation.level, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }

    @Around("@annotation(annotation)")
    fun deleteExchangeLogAround(joinPoint: ProceedingJoinPoint, annotation: LoggableDeleteExchange): Any? {
        val logConfig = ApiLogConfig(
            getServiceName(joinPoint), RequestMethod.GET.name, annotation.value,
            annotation.level, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }

    protected open fun getServiceName(joinPoint: ProceedingJoinPoint): String {
        val type: Class<*> = (joinPoint.signature as MethodSignature).declaringType
        val client = AnnotationUtils.findAnnotation(type, LoggableWebClient::class.java)
        return client?.serviceName ?: ""
    }

    override fun getExecutionStartedMessage(methodInfo: MethodCallInfoModel, logConfig: LogConfig): String {
        logConfig as ApiLogConfig
        return "⬆️ ⏳ Outgoing request started" + logConfig.method + " " + logConfig.url
    }

    override fun getExecutionCompletedMessage(methodInfo: MethodCallInfoModel, logConfig: LogConfig): String {
        logConfig as ApiLogConfig
        return "⬆️ ✅ Outgoing request succeeded" + logConfig.method + " " + logConfig.url
    }

    override fun getExecutionFailedMessage(methodInfo: MethodCallInfoModel, logConfig: LogConfig): String {
        logConfig as ApiLogConfig
        return "⬆️ ❌ Outgoing request failed" + logConfig.method + " " + logConfig.url
    }

    override fun getInitLogArguments(
        methodInfo: MethodCallInfoModel,
        logConfig: LogConfig
    ): MutableMap<String, Any?> {
        val arguments = super.getInitLogArguments(methodInfo, logConfig)
        logConfig as ApiLogConfig

        arguments["targetService"] = mapOf(
            "name" to logConfig.serviceName,
            "url" to logConfig.url,
            "method" to logConfig.method
        )

        return arguments
    }
}