package com.jenrise.utils.csv;

import scala.Enumeration;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.List;

public interface IDownloader {

    default Writer getBufferedWriter(String fileName) throws IOException {
        File file = new File(fileName);
        FileWriter fw = new FileWriter(file);
        BufferedWriter bufferedWriter = new BufferedWriter(fw);
        return bufferedWriter;
    }

    default Writer getBufferedWriter(HttpServletResponse response, String attachmentName) throws IOException {
        String headerKey = "Content-Disposition";
        String headerValue = String.format("attachment; filename=\"%s\"", attachmentName);
        response.setHeader(headerKey, headerValue);
        return response.getWriter();
    }

    String getDisplayName(String context, Enumeration.Value dateextension);

    String getOutputFileName();

    boolean isStringBased();

    boolean isPojoBased();

    void downloadPojoBasedCsv(HttpServletResponse response, List<? extends DownloadableCsv> domainPojos, String context, boolean hasHeader, Enumeration.Value dateextension) throws Exception;

    void downloadPojoBasedCsv(List<? extends DownloadableCsv> domainPojos, String context, boolean hasHeader, Enumeration.Value dateextension) throws Exception;


    void downloadStringBasedCsv(HttpServletResponse response, List domainPojos, String context, boolean hasHeader, Enumeration.Value dateextension) throws Exception;

    void downloadStringBasedCsv(List domainPojos, String context, boolean hasHeader, Enumeration.Value dateextension) throws Exception;


    boolean hasHeader();


}
