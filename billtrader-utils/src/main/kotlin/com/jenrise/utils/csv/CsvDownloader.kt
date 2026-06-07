package com.jenrise.utils.csv

import org.springframework.http.server.PathContainer.Separator
import org.springframework.util.JdkIdGenerator
import javax.servlet.http.HttpServletResponse

class CsvDownloader<T:DownloadableCsv>(csvSetup: CsvSetup,csvWriter: CsvWriter= CsvWriter()) : AbstractCsvDownloader<T>(csvSetup=csvSetup,csvWriter = csvWriter){

    constructor(csvSetup: CsvSetup) : this(csvSetup=csvSetup,csvWriter = CsvWriter())


    override fun getDisplayName(context: String, dateextension: CsvSetup.DATEEXTENSION): String {
        return csvSetup.fileName(context, dateextension)
    }

    override fun hasHeader(): Boolean = false


    @Throws(Exception::class)
    override fun downloadPojoBasedCsv(response: HttpServletResponse, domainPojos: List<DownloadableCsv>, context: String, hasHeader: Boolean, dateextension: CsvSetup.DATEEXTENSION) {
        val writer = this.getBufferedWriter(response, getDisplayName(context, dateextension))
        this.csvWriter = CsvWriter.CreatePojoBased(writer, AbstractCsvDownloader.CSV_PREFERENCE, domainPojos)
        download(context, hasHeader)
    }

    override fun downloadPojoBasedCsv(domainPojos: List<T>, context: String, hasHeader: Boolean, dateextension: CsvSetup.DATEEXTENSION) {
        this.outputFilename = this.getFileNameWithPath(context, dateextension)
        this.outputFilename?.let {
            val writer = this.getBufferedWriter(it)
            this.csvWriter = CsvWriter.CreatePojoBased(writer, AbstractCsvDownloader.CSV_PREFERENCE, domainPojos)
            download(context, hasHeader)
        }
    }

    @Throws(Exception::class)
    override fun downloadStringBasedCsv(
        response: HttpServletResponse,
        domainPojos: List<Array<String>>,
        context: String,
        hasHeader: Boolean,
        dateextension: CsvSetup.DATEEXTENSION,
        separator: Char
    ) {
        val writer = this.getBufferedWriter(response, getDisplayName(context, dateextension))
        this.csvWriter = CsvWriter.CreateStringBased(writer, domainPojos, separator)
        download(context, hasHeader)
    }

    @Throws(Exception::class)
    override fun downloadStringBasedCsv(domainPojos: List<Array<String>>, context: String, hasHeader: Boolean, dateextension: CsvSetup.DATEEXTENSION,  separator: Char ) {
        this.outputFilename = this.getFileNameWithPath(context, dateextension)
        val writer = this.getBufferedWriter(this.outputFilename!!)
        this.csvWriter = CsvWriter.CreateStringBased(writer, domainPojos,separator)
        download(context, hasHeader)
    }

    private fun getFileNameWithPath(context: String, dateextension: CsvSetup.DATEEXTENSION): String {
        return (csvSetup.TMP_PATH   + JdkIdGenerator().generateId().toString()
                + "_"
                + getDisplayName(context, dateextension))
    }

    private fun download(context: String, hasHeader: Boolean) {
        if (isPojoBased() && hasHeader) {
            csvWriter.writeHeader(csvSetup.header(context))
        }
        csvWriter.download { domainPojo ->
            try {
                if (isStringBased()) {
                    csvWriter.write(domainPojo, null)
                } else if (isPojoBased()) {
                    val csvFieldDefns = csvSetup.fieldDefns(context)
                    val csvPojoFieldNames = CsvPojoHelper.getFieldNames()
                    val csvPojo = (domainPojo as DownloadableCsv).getCsvPojo<T>(csvFieldDefns.toTypedArray())
                    csvWriter.write(csvPojo, csvPojoFieldNames)
                }

            } catch (ex: Exception) {
                ex.printStackTrace()
                //LOGGER.error(ex.stackTrace.toString())
            }
        }
    }

}

