package com.jenrise.utils.csv

import com.opencsv.CSVWriter
import org.slf4j.LoggerFactory
import org.supercsv.io.CsvBeanWriter
import org.supercsv.io.ICsvBeanWriter
import org.supercsv.prefs.CsvPreference

import java.io.IOException
import java.io.Writer
import java.lang.invoke.MethodHandles
import java.util.Optional
import java.util.function.Consumer

class CsvWriter() {
    private var csvPojoWriter: Optional<ICsvBeanWriter>? = null
    private var csvStringBasedwriter: Optional<CSVWriter>? = null
    private var fileType: FILETYPE? = null
    var domainPojos: List<Any>? = null


    fun isStringBased() = fileType == FILETYPE.STRINGBASED

    fun isPojoBased() = fileType == FILETYPE.POJOBASED

    @Throws(IOException::class)
    fun write(data: Any, fieldNames: Array<String>?) {
        if (isPojoBased() && csvPojoWriter!!.isPresent)
            writePojo(data,fieldNames)
        if (isStringBased() && csvStringBasedwriter!!.isPresent && data is Array<*>)
            csvStringBasedwriter!!.get().writeNext(data as Array<String>)
    }

    @Throws(IOException::class)
    fun writePojo(data: Any, fieldNames: Array<String>?) {
        fieldNames?.let{
            csvPojoWriter!!.get().write(data, *it)
            return
        }
        csvPojoWriter!!.get().write(data, null)
    }

    private enum class FILETYPE {
        STRINGBASED,
        POJOBASED
    }

    @Throws(IOException::class)
    fun writeHeader(header: Array<String>) {
        if (this.csvPojoWriter!!.isPresent)
            this.csvPojoWriter!!.get().writeHeader(*header)
    }

    @Throws(Exception::class)
    fun download(action:(domainPojo:Any)->Unit) {
        domainPojos?.let{
            try {
                for (domainPojo in it) {
                    action(domainPojo)
                }
                close()
            } catch (ex: Exception) {
                logger.error(ex.stackTrace.toString())
            }
        }
    }

    @Throws(Exception::class)
    private fun close() {
        if (isPojoBased() && csvPojoWriter!!.isPresent) {
            csvPojoWriter!!.get().close()
        } else if (isStringBased() && csvStringBasedwriter!!.isPresent) {
            csvStringBasedwriter!!.get().close()
        }
    }



    companion object {

        fun CreatePojoBased(writer: Writer, csvPreference: CsvPreference, domainPojos: List<Any>): CsvWriter {
            val csvWriter = CsvWriter()
            csvWriter.csvPojoWriter = Optional.ofNullable(CsvBeanWriter(writer, csvPreference))
            csvWriter.csvStringBasedwriter = Optional.empty()
            csvWriter.fileType = FILETYPE.POJOBASED
            csvWriter.domainPojos = domainPojos
            return csvWriter
        }

        fun CreateStringBased(writer: Writer, domainPojos: List<Any>?, separator:Char = ','): CsvWriter {
            val csvWriter = CsvWriter()
            csvWriter.csvPojoWriter = Optional.empty()
            csvWriter.csvStringBasedwriter = Optional.ofNullable(CSVWriter(writer, separator, CSVWriter.NO_QUOTE_CHARACTER, "\r\n"))
            csvWriter.fileType = FILETYPE.STRINGBASED
            csvWriter.domainPojos = domainPojos
            return csvWriter
        }


        private val logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass())




    }

}
