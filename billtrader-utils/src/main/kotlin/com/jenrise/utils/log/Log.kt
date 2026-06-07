package com.jenrise.utils.log

import java.util.Arrays
import java.util.stream.Collectors

object Log {
    fun error(log: org.slf4j.Logger, ex: Exception) {
        log.error(ex.toString())
        log.error(
                ex.stackTrace
                        .map { element -> "\t" + element.lineNumber + ":" + element.className + "." + element.methodName }
                        .take(20)
                        .joinToString ("\n"))
        log.error("...")
    }
}
