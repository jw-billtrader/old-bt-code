package com.jenrise.utils

object Utils {
    fun isNullOrEmpty(input:List<Any>?)= input.isNullOrEmpty()
    fun hasElements(input:List<Any>?) = !isNullOrEmpty(input)
}