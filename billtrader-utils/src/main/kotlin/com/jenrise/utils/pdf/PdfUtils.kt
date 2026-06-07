package com.jenrise.utils.pdf

import com.jenrise.utils.log.Loggable
import net.sf.jasperreports.engine.*
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import net.sf.jasperreports.engine.design.JasperDesign
import net.sf.jasperreports.engine.xml.JRXmlLoader
import org.slf4j.LoggerFactory

import java.io.InputStream
import java.io.OutputStream
import java.lang.invoke.MethodHandles
import java.util.Optional

/**
 * Created by jw on 18/11/16.
 */
class PdfUtils {
    private val logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass())

    companion object {
        private val PRIMARY_DATASOURCE = "primary_dataSource"

        fun generateAsByteArray(pdfConfig: PdfConfig): Optional<ByteArray> {
            val jasperPrint = getJasperPrint(pdfConfig)
            if (jasperPrint.isPresent()) {
                try {
                    return Optional.ofNullable(JasperExportManager.exportReportToPdf(jasperPrint.get()))
                } catch (e: JRException) {
                    e.printStackTrace()
                    //Loggable.error(e.getMessage(), PdfUtils::class.java)
                }

            }
            return Optional.ofNullable(null)
        }

        fun generateAsOutputStream(pdfConfig: PdfConfig, outputStream: OutputStream): Optional<OutputStream> {
            val jasperPrint = getJasperPrint(pdfConfig)
            if (jasperPrint.isPresent()) {
                try {
                    JasperExportManager.exportReportToPdfStream(jasperPrint.get(), outputStream)
                    return Optional.ofNullable(outputStream)
                } catch (e: JRException) {
                    e.printStackTrace()
                    //Loggable.error(e.getMessage(), PdfUtils::class.java)
                }

            }
            return Optional.empty()
        }

        fun generateAsFile(pdfConfig: PdfConfig): Boolean {
            val optionalJasperPrint = getJasperPrint(pdfConfig)

            if (optionalJasperPrint.isPresent()) {
                try {
                    JasperExportManager.exportReportToPdfFile(optionalJasperPrint.get(), pdfConfig.outputPdf)
                    return true
                } catch (e: JRException) {
                    e.printStackTrace()
                    //Loggable.error(e.getMessage(), PdfUtils::class.java)
                }

            }
            return false
        }

        /**
         * Returns JasperPrint object
         *
         * @param pdfConfig
         * @return
         * @throws JRException
         */
        private fun getJasperPrint(pdfConfig: PdfConfig): Optional<JasperPrint> {
            val dataSource = getBeanDataSource(pdfConfig.model)
            val compiledReport = compileJrxmlFile(pdfConfig.inputJrxml)
            var jasperPrint: JasperPrint? = null
            try {
                if (dataSource.isPresent() && compiledReport.isPresent()) {
                    jasperPrint = JasperFillManager.fillReport(compiledReport.get(), pdfConfig.getParameters(), dataSource.get())
                } else if (compiledReport.isPresent()) {
                    jasperPrint = JasperFillManager.fillReport(compiledReport.get(), pdfConfig.getParameters())
                }
            } catch (e: JRException) {
                e.printStackTrace()
                //Loggable.error(e.getMessage(), PdfUtils::class.java)
            }

            return Optional.ofNullable<JasperPrint>(jasperPrint)
        }


        /**
         * Compiles JRXML
         *
         * @param inputJrxml
         * @return
         */
        private fun compileJrxmlFile(inputJrxml: String?): Optional<JasperReport> {
            var jasperReport: JasperReport? = null
            try {
                val jrxmlStream = Thread.currentThread().contextClassLoader.getResourceAsStream(inputJrxml)
                if (null == jrxmlStream) {
                    val jasperDesign = JRXmlLoader.load(inputJrxml)
                    jasperReport = JasperCompileManager.compileReport(jasperDesign)
                } else {
                    jasperReport = JasperCompileManager.compileReport(jrxmlStream)
                }
            } catch (e: JRException) {
                e.printStackTrace()
                //Loggable.error(e.getMessage(), PdfUtils::class.java.name)
            }

            return Optional.ofNullable<JasperReport>(jasperReport)
        }

        /**
         * Converts java.util.Collection to JRDataSource
         *
         * @param dataSource
         * @return
         */
        private fun getBeanDataSource(dataSource: Collection<*>?): Optional<JRBeanCollectionDataSource> {
            var beanDataSource: JRBeanCollectionDataSource? = null
            if (null != dataSource) {
                beanDataSource = JRBeanCollectionDataSource(dataSource)
            }
            return Optional.ofNullable<JRBeanCollectionDataSource>(beanDataSource)
        }
    }

}
