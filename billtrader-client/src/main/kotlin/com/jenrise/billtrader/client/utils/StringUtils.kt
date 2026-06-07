package com.jenrise.billtrader.client.utils

import com.jenrise.billtrader.client.model.ValidationException
import java.math.BigDecimal
import java.net.URLEncoder

fun String.noSlash(): String = this.replace("/", "~")
fun String.encode(): String = URLEncoder.encode(this, "UTF-8")
fun String?.empty():Boolean = this.isNullOrBlank() || this.isNullOrEmpty()

class Perform(var input:Any?="") {

     enum class OPERATIONS  {
        NONE,
        EMPTY_CHECK,
        ZERO_CHECK
    }
    var error = false
    var lastOperation:OPERATIONS = OPERATIONS.NONE

    infix inline fun `none`(input:Any?):Perform{
        return Perform(input)
    }


    infix fun `zero check on`(input: Any?): Perform {
        this.input = input
        this.error = when (input) {
            is BigDecimal -> input.compareTo(BigDecimal.ZERO) == 0
            is Int-> input.compareTo(0) == 0
            is Float-> input.compareTo(0) == 0
            is Double-> input.compareTo(0) == 0
            is Short-> input.compareTo(0) == 0
            else -> true
        }
        this.lastOperation = OPERATIONS.ZERO_CHECK
        return this
    }

    infix fun `empty check on`(input: Any?): Perform {
        this.input = input
        this.error = when (input){
            is String -> (input.isNullOrBlank() || input.isNullOrEmpty())
            else ->  (null == input)
        }
        this.lastOperation = OPERATIONS.EMPTY_CHECK
        return this
    }

    infix inline fun `on failure show`(message: String) {
        if (error) throw ValidationException(message)
    }

    infix fun and(input:Any?):Perform{
        this.error = this.error && when(this.lastOperation){
            OPERATIONS.EMPTY_CHECK -> Perform.`empty check on`(input).error
            OPERATIONS.ZERO_CHECK -> Perform.`zero check on`(input).error
            else -> true
        }
        return this
    }


    infix fun or(input:Any?):Perform{
        this.error = this.error || when(this.lastOperation){
            OPERATIONS.EMPTY_CHECK -> Perform.`empty check on`(input).error
            OPERATIONS.ZERO_CHECK -> Perform.`zero check on`(input).error
            else -> true
        }
        return this
    }

    companion object {
        infix fun `empty check on`(input: Any?): Perform {
            val instance = Perform(input)
            return instance `empty check on` input
        }

        infix fun `zero check on`(input: Any?): Perform {
            val instance = Perform(input)
            return instance `zero check on` input
        }

    }


}





