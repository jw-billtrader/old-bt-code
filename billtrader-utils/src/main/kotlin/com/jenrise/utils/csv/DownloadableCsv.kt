package com.jenrise.utils.csv


import com.jenrise.utils.StringUtils
import org.apache.commons.beanutils.BeanUtils
import org.slf4j.LoggerFactory

import java.lang.invoke.MethodHandles
import java.lang.reflect.AccessibleObject
import java.lang.reflect.Field
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.math.BigDecimal
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import java.util.stream.IntStream
import kotlin.reflect.KFunction
import kotlin.reflect.KMutableProperty
import kotlin.reflect.KVisibility
import kotlin.reflect.full.memberFunctions
import kotlin.reflect.full.memberProperties

interface DownloadableCsv {
    @JvmDefault
    @Throws(Exception::class)
    fun <K> getCsvPojo(csvFieldDefns: Array<CsvFieldDefn>): CsvPojo {
        val csvPojo = CsvPojo()
        IntStream.range(0, csvFieldDefns.size)
                .forEach { idx ->
                    try {
                        val csvPojoFieldName = if (idx + 1 < 10) "field0" + (idx + 1) else "field" + (idx + 1)
                        val domainPojoMethodName = csvFieldDefns[idx].methodName
                        val domainGetter = this.javaClass.getMethod(domainPojoMethodName)
                        val domainValue = stringify(domainGetter.invoke(this) )

                        CsvPojo::class.memberProperties
                                .filterIsInstance<KMutableProperty<*>>()
                                .single{ it.name == csvPojoFieldName}
                                .setter.call(csvPojo,domainValue)

                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                }
        return csvPojo
    }

    @JvmDefault
    fun <T> nonNull(value: T): T {
        return if (value is BigDecimal) {
            Optional.ofNullable<T>(value).orElse(BigDecimal.valueOf(0) as T)
        } else if (value is String) {
            Optional.ofNullable<T>(value).orElse("" as T)
        } else {
            Any() as T
        }
    }

    @JvmDefault
    fun <T> stringify(value: T?, dateFormat:CsvSetup.DATEEXTENSION=CsvSetup.DATEEXTENSION.CSV): String {
        value?.let{
            return when(it) {
                is BigDecimal -> it.toPlainString()
                is String -> it
                is Int -> it.toString()
                is Long -> it.toString()
                is Date -> SimpleDateFormat(dateFormat.value).format(it)
                else -> ""
            }
        }
        return ""
    }

    companion object {
        val logger: org.slf4j.Logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass())
    }
}