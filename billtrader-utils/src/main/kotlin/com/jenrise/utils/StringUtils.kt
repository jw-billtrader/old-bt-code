package com.jenrise.utils

import org.apache.commons.lang3.StringUtils
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*

class StringUtils{


    companion object{
        val EMPTY =""

        fun defaultString(input:String?) = input ?: EMPTY

        fun isNotBlank(input:String?)= !input.isNullOrBlank()

        @Throws(StringUtilsException::class)
        fun domain(emailAddress: String): String {
            return if (emailAddress.toLowerCase().contains("@")) {
                emailAddress.toLowerCase().split("@".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()[1]
            } else {
                throw StringUtilsException("Invalid email address. Email address does not contain @")
            }
        }

        @Throws(ParseException::class)
        fun formatDate(dateText: String?, sourceFarmat: String?, targetFormat: String?): String? {
            if (null == dateText || null == sourceFarmat || null == targetFormat) {
                return null
            }
            val formatter = SimpleDateFormat(sourceFarmat)
            val date = formatter.parse(dateText)
            val sdf = SimpleDateFormat(targetFormat)
            return sdf.format(date)
        }

        @Throws(ParseException::class)
        fun formatDate(date: Date?, targetFormat: String?): String {
            if (null == date || null == targetFormat) {
                return ""
            }
            val sdf = SimpleDateFormat(targetFormat)
            return sdf.format(date)
        }

        fun paramReplace(parameterString: String, vararg individualValues: String): String {
            var mainString = parameterString
            var index = 0
            for (replaceString in individualValues) {
                index++
                mainString = mainString.replace("$$index", replaceString)
            }
            return mainString
        }

        fun isNumeric(input:String?) = StringUtils.isNumeric(input)

        fun left(input:String, pos:Int) = StringUtils.left(input,pos)
        fun right(input:String, pos:Int) = StringUtils.right(input,pos)

    }
}

class StringUtilsException(message: String) : Exception(message)