package ir.bamap.blu.log.aspect

import ir.bamap.blu.info.execution.service.ExecutionContextInfoService
import ir.bamap.blu.log.annotation.*
import ir.bamap.blu.log.formatter.JsonMethodArgumentsFormatter
import ir.bamap.blu.log.formatter.MethodArgumentsFormatter
import ir.bamap.blu.log.model.LogConfig
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.springframework.web.bind.annotation.RequestMethod
import kotlin.collections.contentToString

@Aspect
class IncomingRequestLogAspect(
    requestInfoService: ExecutionContextInfoService,
    argumentsFormatter: MethodArgumentsFormatter = JsonMethodArgumentsFormatter()
) : MethodExecutionLogger(
    requestInfoService, argumentsFormatter,
    "⬇️ ⏳ Incoming request received",
    "⬇️ ✅ Incoming request succeeded",
    "⬇️ ❌ Incoming request failed"
) {

    @Around("@annotation(annotation)")
    fun getMappingLogAround(joinPoint: ProceedingJoinPoint, annotation: LoggableGetMapping): Any? {
        val name = RequestMethod.GET.toString() + " " +
                if (annotation.value.size == 1)
                    annotation.value[0]
                else
                    annotation.value.contentToString()
        val logConfig = LogConfig(
            annotation.level, name, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }

    @Around("@annotation(annotation)")
    fun postMappingLogAround(joinPoint: ProceedingJoinPoint, annotation: LoggablePostMapping): Any? {
        val methodName = RequestMethod.POST.toString() + " " +
                if (annotation.value.size == 1)
                    annotation.value[0]
                else
                    annotation.value.contentToString()
        val logConfig = LogConfig(
            annotation.level, methodName, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }

    @Around("@annotation(annotation)")
    fun putMappingLogAround(joinPoint: ProceedingJoinPoint, annotation: LoggablePutMapping): Any? {
        val methodName = RequestMethod.PUT.toString() + " " +
                if (annotation.value.size == 1)
                    annotation.value[0]
                else
                    annotation.value.contentToString()

        val logConfig = LogConfig(
            annotation.level, methodName, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }

    @Around("@annotation(annotation)")
    fun deleteMappingLogAround(joinPoint: ProceedingJoinPoint, annotation: LoggableDeleteMapping): Any? {
        val methodName = RequestMethod.DELETE.toString() + " " +
                if (annotation.value.size == 1)
                    annotation.value[0]
                else
                    annotation.value.contentToString()
        val logConfig = LogConfig(
            annotation.level, methodName, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }
}