package com.jenrise.utils.csv

import org.supercsv.prefs.CsvPreference
import org.supercsv.quote.AlwaysQuoteMode

abstract class AbstractCsvDownloader<T:DownloadableCsv>(var csvSetup: CsvSetup, var csvWriter: CsvWriter) : IDownloader<T> {
    protected var outputFilename: String? = null

    override fun isStringBased(): Boolean {
        return this.csvWriter.isStringBased()
    }

    override fun isPojoBased(): Boolean {
        return this.csvWriter.isPojoBased()
    }

    override fun getOutputFileName(): String? {
        return this.outputFilename
    }

    companion object {
        val CSV_PREFERENCE = CsvPreference.Builder(CsvPreference.EXCEL_PREFERENCE).useQuoteMode(AlwaysQuoteMode()).build()
    }

}

