package ir.bamap.blu.log.aspect

import ir.bamap.blu.info.execution.service.ExecutionContextInfoService
import ir.bamap.blu.log.annotation.DebugExecution
import ir.bamap.blu.log.formatter.JsonMethodArgumentsFormatter
import ir.bamap.blu.log.formatter.MethodArgumentsFormatter
import org.aspectj.lang.ProceedingJoinPoint
import ir.bamap.blu.log.annotation.LogExecution
import ir.bamap.blu.log.enums.LogLevel
import ir.bamap.blu.log.model.LogConfig
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.springframework.web.bind.annotation.RequestMethod

@Aspect
class MethodExecutionLoggerAspect(
    requestInfoService: ExecutionContextInfoService,
    argumentsFormatter: MethodArgumentsFormatter = JsonMethodArgumentsFormatter()
) : MethodExecutionLogger(
    requestInfoService, argumentsFormatter,
    "Calling method",
    "Successful called method",
    "Exception occurred in method"
) {

    @Around("@annotation(annotation)")
    fun logExecutionAround(joinPoint: ProceedingJoinPoint, annotation: LogExecution): Any? {
        val methodName = annotation.name.takeIf { it.isNotBlank() } ?: joinPoint.signature.name

        val logConfig = LogConfig(
            annotation.level, methodName, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }

    @Around("@annotation(annotation)")
    fun debugExecutionAround(joinPoint: ProceedingJoinPoint, annotation: DebugExecution): Any? {
        val methodName = annotation.name.takeIf { it.isNotBlank() } ?: joinPoint.signature.name
        val logConfig = LogConfig(
            LogLevel.DEBUG, methodName, annotation.slowThresholdMs,
            annotation.maskArgs, annotation.ignoreArgs,
            annotation.maskResultFields, annotation.ignoreResultFields
        )
        return executeMethodAndLog(joinPoint, logConfig)
    }
}