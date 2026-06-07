package com.jenrise.utils.csv


import org.springframework.http.server.PathContainer.Separator
import javax.servlet.http.HttpServletResponse
import java.io.*
import java.lang.Exception
import java.util.*

interface IDownloader<T:DownloadableCsv> {

    fun getOutputFileName(): String?
    fun isStringBased(): Boolean
    fun isPojoBased(): Boolean
    fun hasHeader(): Boolean

    @JvmDefault
    @Throws(IOException::class)
    fun getBufferedWriter(fileName: String): Writer {
        val file = File(fileName)
        val fw = FileWriter(file)
        return BufferedWriter(fw)
    }

    @JvmDefault
    @Throws(IOException::class)
    fun getBufferedWriter(response: HttpServletResponse, attachmentName: String): Writer {
        val headerKey = "Content-Disposition"
        val headerValue = String.format("attachment; filename=\"%s\"", attachmentName)
        response.setHeader(headerKey, headerValue)
        return response.getWriter()
    }

    fun getDisplayName(context: String, dateextension: CsvSetup.DATEEXTENSION): String

    @Throws(Exception::class)
    fun downloadPojoBasedCsv(domainPojos: List<T>, context: String, hasHeader: Boolean, dateextension: CsvSetup.DATEEXTENSION)

    @Throws(Exception::class)
    fun downloadPojoBasedCsv(response: HttpServletResponse, domainPojos: List<DownloadableCsv>, context: String, hasHeader: Boolean, dateextension: CsvSetup.DATEEXTENSION)

    @Throws(Exception::class)
    fun downloadStringBasedCsv(response: HttpServletResponse, domainPojos: List<Array<String>>, context: String, hasHeader: Boolean, dateextension: CsvSetup.DATEEXTENSION, separator: Char)

    @Throws(Exception::class)
    fun downloadStringBasedCsv(domainPojos: List<Array<String>>, context: String, hasHeader: Boolean, dateextension: CsvSetup.DATEEXTENSION, separator: Char)

}
