package ir.bamap.blu.log.aspect

import ir.bamap.blu.info.execution.service.ExecutionContextInfoService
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

@Aspect
class OutgoingRequestLogAspect(
    requestInfoService: ExecutionContextInfoService,
    argumentsFormatter: MethodArgumentsFormatter = JsonMethodArgumentsFormatter()
) : MethodExecutionLogger(
    requestInfoService, argumentsFormatter,
    "⬆️ ⏳ Outgoing request started",
    "⬆️ ✅ Outgoing request succeeded",
    "⬆️ ❌ Outgoing request failed"
) {
    // Exchange
    @Around("@annotation(annotation)")
    fun getExchangeLogAround(joinPoint: ProceedingJoinPoint, annotation: LoggableGetExchange): Any? {
        val methodName = RequestMethod.GET.toString() + " " + annotation.value

        val logConfig = ApiLogConfig(
            getServiceName(joinPoint), RequestMethod.GET.name, annotation.value,
            annotation.level, methodName, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }

    @Around("@annotation(annotation)")
    fun postExchangeLogAround(joinPoint: ProceedingJoinPoint, annotation: LoggablePostExchange): Any? {
        val methodName = RequestMethod.POST.toString() + " " + annotation.value
        val logConfig = ApiLogConfig(
            getServiceName(joinPoint), RequestMethod.GET.name, annotation.value,
            annotation.level, methodName, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }

    @Around("@annotation(annotation)")
    fun putExchangeLogAround(joinPoint: ProceedingJoinPoint, annotation: LoggablePutExchange): Any? {
        val methodName = RequestMethod.PUT.toString() + " " + annotation.value
        val logConfig = ApiLogConfig(
            getServiceName(joinPoint), RequestMethod.GET.name, annotation.value,
            annotation.level, methodName, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }

    @Around("@annotation(annotation)")
    fun deleteExchangeLogAround(joinPoint: ProceedingJoinPoint, annotation: LoggableDeleteExchange): Any? {
        val methodName = RequestMethod.DELETE.toString() + " " + annotation.value
        val logConfig = ApiLogConfig(
            getServiceName(joinPoint), RequestMethod.GET.name, annotation.value,
            annotation.level, methodName, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }

    protected open fun getServiceName(joinPoint: ProceedingJoinPoint): String {
        val type: Class<*> = (joinPoint.signature as MethodSignature).declaringType
        val client = AnnotationUtils.findAnnotation(type, LoggableClient::class.java)
        return client?.serviceName ?: ""
    }
}