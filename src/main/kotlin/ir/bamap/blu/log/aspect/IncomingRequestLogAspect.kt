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
import org.springframework.core.annotation.AnnotationUtils
import org.springframework.web.bind.annotation.RequestMethod
import kotlin.collections.contentToString

@Aspect
open class IncomingRequestLogAspect(
    requestInfoService: ExecutionContextInfoService,
    argumentsFormatter: MethodArgumentsFormatter = JsonMethodArgumentsFormatter()
) : MethodExecutionLogger(requestInfoService, argumentsFormatter) {

    @Around("@annotation(annotation)")
    fun getMappingLogAround(joinPoint: ProceedingJoinPoint, annotation: LoggableGetMapping): Any? {

        val logConfig = ApiLogConfig(
            getServiceName(joinPoint), RequestMethod.GET.name, getStringUrl(annotation.value),
            annotation.level, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }

    @Around("@annotation(annotation)")
    fun postMappingLogAround(joinPoint: ProceedingJoinPoint, annotation: LoggablePostMapping): Any? {
        val logConfig = ApiLogConfig(
            getServiceName(joinPoint), RequestMethod.POST.name, getStringUrl(annotation.value),
            annotation.level, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }

    @Around("@annotation(annotation)")
    fun putMappingLogAround(joinPoint: ProceedingJoinPoint, annotation: LoggablePutMapping): Any? {
        val logConfig = ApiLogConfig(
            getServiceName(joinPoint), RequestMethod.PUT.name, getStringUrl(annotation.value),
            annotation.level, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }

    @Around("@annotation(annotation)")
    fun deleteMappingLogAround(joinPoint: ProceedingJoinPoint, annotation: LoggableDeleteMapping): Any? {
        val logConfig = ApiLogConfig(
            getServiceName(joinPoint), RequestMethod.DELETE.name, getStringUrl(annotation.value),
            annotation.level, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }

    override fun getExecutionStartedMessage(methodInfo: MethodCallInfoModel, logConfig: LogConfig): String {
        logConfig as ApiLogConfig
        return "⬇️ ⏳ Incoming request received: " + logConfig.method + " " + logConfig.url
    }

    override fun getExecutionCompletedMessage(methodInfo: MethodCallInfoModel, logConfig: LogConfig): String {
        logConfig as ApiLogConfig
        return "⬇️ ✅ Incoming request succeeded: " + logConfig.method + " " + logConfig.url
    }

    override fun getExecutionFailedMessage(methodInfo: MethodCallInfoModel, logConfig: LogConfig): String {
        logConfig as ApiLogConfig
        return "⬇️ ❌ Incoming request failed: " + logConfig.method + " " + logConfig.url
    }

    protected open fun getStringUrl(path: Array<String>): String {
        return if (path.size == 1)
            path[0]
        else
            path.contentToString()

    }

    protected open fun getServiceName(joinPoint: ProceedingJoinPoint): String {
        val type: Class<*> = joinPoint.signature.declaringType
        val client = AnnotationUtils.findAnnotation(type, LoggableWebClient::class.java)
        return client?.serviceName ?: ""
    }
}