package com.jenrise.utils.csv

import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.HashSet

data class CsvFieldDefn(var header: String, var methodName: String, var targetFormat: String?)

class CsvFieldDefns(var fieldDefns:MutableList<CsvFieldDefn> = mutableListOf<CsvFieldDefn>()) {
    fun add(header: String, methodName: String, targetFormat: String?): CsvFieldDefns  {
        fieldDefns.add(CsvFieldDefn(header, methodName, targetFormat))
        return this
    }

    internal fun get() = fieldDefns

    companion object {
        fun Create(): CsvFieldDefns =  CsvFieldDefns()
    }
}


data class CsvFile(val context: String = "unknown", val fileName: String = "unknown.csv", val fieldDefns: CsvFieldDefns =  CsvFieldDefns()){

    companion object {
        val UNKNOWN_FILENAME = "unknown.csv"
    }
}

class CsvFiles(var files: MutableSet<CsvFile> =  HashSet<CsvFile>()) {
    fun add(file: CsvFile): CsvFiles  {
        files.add(file)
        return this
    }

    internal fun get(): MutableSet<CsvFile> = files

    companion object {
        fun Create(): CsvFiles = CsvFiles()
    }
}

/**
 * CsvSetup - Contains set of CSV files.
 */
class CsvSetup(val FIELD_SEPARATOR: String = ";", val TMP_PATH: String = "/tmp/",val csvFiles: CsvFiles) {

    companion object{
        val TODAY_DATE_PLACEHOLDER = "<today_date>"
    }

    fun fileName(context: String, dateFormat: DATEEXTENSION=DATEEXTENSION.EXTENDED): String  {
        val today = Calendar.getInstance().getTime()
        val formatter =  SimpleDateFormat(dateFormat.value)
        return findFile(context).fileName.replace(TODAY_DATE_PLACEHOLDER, formatter.format(today))
    }

    fun header(context: String):Array<String> {
        val csvFieldDefns = findFile(context).fieldDefns.get()
        return if (!csvFieldDefns.isEmpty())
            csvFieldDefns.map{it.header}.toTypedArray()
        else
            arrayOf<String>()
    }

    fun fieldDefns(context: String) = findFile(context).fieldDefns.get()

    private fun findFile(context: String): CsvFile = csvFiles.get().filter{csvFile -> csvFile.context == context}.firstOrNull() ?: CsvFile()

    enum class DATEEXTENSION(val value: String) {
        SIMPLE("ddMMyy"),
        EXTENDED("yyyyMMddHHmmss"),
        CSV("yyyy-MM-dd"),
        NONE("")
    }

}

