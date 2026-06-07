package com.jenrise.utils.pdf;

import com.jenrise.utils.log.Loggable;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.OutputStream;
import java.lang.invoke.MethodHandles;
import java.util.Collection;
import java.util.Optional;

/**
 * Created by jw on 18/11/16.
 */
public class PdfUtils {
    private static final String PRIMARY_DATASOURCE = "primary_dataSource";
    private final org.slf4j.Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public static Optional<byte[]> generateAsByteArray(PdfConfig pdfConfig) {
        Optional<JasperPrint> jasperPrint = getJasperPrint(pdfConfig);
        if (jasperPrint.isPresent()) {
            try {
                return Optional.ofNullable(JasperExportManager.exportReportToPdf(jasperPrint.get()));
            } catch (JRException e) {
                Loggable.error(e.getMessage(), PdfUtils.class);
            }
        }
        return Optional.ofNullable(null);
    }

    public static Optional<OutputStream> generateAsOutputStream(PdfConfig pdfConfig, OutputStream outputStream) {
        Optional<JasperPrint> jasperPrint = getJasperPrint(pdfConfig);
        if (jasperPrint.isPresent()) {
            try {
                JasperExportManager.exportReportToPdfStream(jasperPrint.get(), outputStream);
                return Optional.ofNullable(outputStream);
            } catch (JRException e) {
                Loggable.error(e.getMessage(), PdfUtils.class);
            }
        }
        return Optional.empty();
    }

    public static boolean generateAsFile(PdfConfig pdfConfig) {
        Optional<JasperPrint> optionalJasperPrint = getJasperPrint(pdfConfig);

        if (optionalJasperPrint.isPresent()) {
            try {
                JasperExportManager.exportReportToPdfFile(optionalJasperPrint.get(), pdfConfig.getOutputPdf());
                return true;
            } catch (JRException e) {
                Loggable.error(e.getMessage(), PdfUtils.class);
            }
        }
        return false;
    }

    /**
     * Returns JasperPrint object
     *
     * @param pdfConfig
     * @return
     * @throws JRException
     */
    private static Optional<JasperPrint> getJasperPrint(PdfConfig pdfConfig) {
        Optional<JRBeanCollectionDataSource> dataSource = getBeanDataSource(pdfConfig.getModel());
        Optional<JasperReport> compiledReport = compileJrxmlFile(pdfConfig.getInputJrxml());
        JasperPrint jasperPrint = null;
        try {
            if (dataSource.isPresent() && compiledReport.isPresent()) {
                jasperPrint = JasperFillManager.fillReport(compiledReport.get(), pdfConfig.getParameters(), dataSource.get());
            } else if (compiledReport.isPresent()) {
                jasperPrint = JasperFillManager.fillReport(compiledReport.get(), pdfConfig.getParameters());
            }
        } catch (JRException e) {
            Loggable.error(e.getMessage(), PdfUtils.class);
        }
        return Optional.ofNullable(jasperPrint);
    }


    /**
     * Compiles JRXML
     *
     * @param inputJrxml
     * @return
     */
    private static Optional<JasperReport> compileJrxmlFile(String inputJrxml) {
        JasperReport jasperReport = null;
        try {
            InputStream jrxmlStream = Thread.currentThread().getContextClassLoader().getResourceAsStream(inputJrxml);
            if (null == jrxmlStream) {
                JasperDesign jasperDesign = JRXmlLoader.load(inputJrxml);
                jasperReport = JasperCompileManager.compileReport(jasperDesign);
            } else {
                jasperReport = JasperCompileManager.compileReport(jrxmlStream);
            }
        } catch (JRException e) {
            Loggable.error(e.getMessage(), PdfUtils.class.getName());
        }
        return Optional.ofNullable(jasperReport);
    }

    /**
     * Converts java.util.Collection to JRDataSource
     *
     * @param dataSource
     * @return
     */
    private static Optional<JRBeanCollectionDataSource> getBeanDataSource(Collection dataSource) {
        JRBeanCollectionDataSource beanDataSource = null;
        if (null != dataSource) {
            beanDataSource = new JRBeanCollectionDataSource(dataSource);
        }
        return Optional.ofNullable(beanDataSource);
    }

}
