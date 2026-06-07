package com.jenrise.utils.csv;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.JdkIdGenerator;
import scala.Enumeration;

import javax.servlet.http.HttpServletResponse;
import java.io.Writer;
import java.lang.invoke.MethodHandles;
import java.util.List;

public class CsvDownloader<K, T extends CsvWriter<K>> extends AbstractCsvDownloader implements IDownloader {

    @Override
    public void downloadPojoBasedCsv(HttpServletResponse response, List<? extends DownloadableCsv> domainPojos, String context, boolean hasHeader,  Enumeration.Value dateextension) throws Exception {
        Writer writer = this.getBufferedWriter(response, getDisplayName(context, dateextension));
        this.csvWriter = CsvWriter.CreatePojoBased(writer, CSV_PREFERENCE, domainPojos);
        download(context, hasHeader);
    }

    @Override
    public void downloadPojoBasedCsv(List<? extends DownloadableCsv> domainPojos, String context, boolean hasHeader,  Enumeration.Value dateextension) throws Exception {
        this.outputFilename = this.getFileNameWithPath(context, dateextension);
        Writer writer = this.getBufferedWriter(this.outputFilename);
        this.csvWriter = CsvWriter.CreatePojoBased(writer, CSV_PREFERENCE, domainPojos);
        download(context, hasHeader);
    }

    @Override
    public void downloadStringBasedCsv(HttpServletResponse response, List domainPojos, String context, boolean hasHeader, Enumeration.Value dateextension) throws Exception {
        Writer writer = this.getBufferedWriter(response, getDisplayName(context, dateextension));
        this.csvWriter = CsvWriter.CreateStringBased(writer, domainPojos);
        download(context, hasHeader);
    }

    @Override
    public void downloadStringBasedCsv(List domainPojos, String context, boolean hasHeader, Enumeration.Value dateextension) throws Exception {
        this.outputFilename = this.getFileNameWithPath(context, dateextension);
        Writer writer = this.getBufferedWriter(this.outputFilename);
        this.csvWriter = CsvWriter.CreateStringBased(writer, domainPojos);
        download(context, hasHeader);
    }

    @Override
    public boolean hasHeader() {
        return false;
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public CsvDownloader(CsvSetup csvSetup) {
        this.csvSetup = csvSetup;
    }

    private String getFileNameWithPath(String context, Enumeration.Value dateextension) {
        return csvSetup.TMP_PATH()
                + (new JdkIdGenerator()).generateId().toString()
                + "_"
                + getDisplayName(context, dateextension);
    }

    @Override
    public String getDisplayName(String context, Enumeration.Value dateextension) {
        return csvSetup.fileName(context, dateextension);
    }


    private void download(String context, boolean hasHeader) throws Exception {
        if (isPojoBased() && hasHeader) {
            csvWriter.writeHeader(csvSetup.getHeader(context));
        }
        csvWriter.download(domainPojo -> {
            try {
                if (isStringBased()) {
                    csvWriter.write((String[]) domainPojo, null);
                } else if (isPojoBased()) {
                    final CsvFieldDefn[] csvFieldDefns = csvSetup.getFieldDefns(context);
                    final String[] csvPojoFieldNames = CsvPojo.getFieldNames();
                    CsvPojo csvPojo = ((DownloadableCsv) domainPojo).getCsvPojo(csvFieldDefns);
                    csvWriter.write(csvPojo, csvPojoFieldNames);
                }

            } catch (Exception ex) {
                LOGGER.error(ex.getStackTrace().toString());
            }
        });
    }


}

