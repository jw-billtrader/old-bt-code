package com.jenrise.utils.csv;

import com.opencsv.CSVWriter;
import org.slf4j.LoggerFactory;
import org.supercsv.io.CsvBeanWriter;
import org.supercsv.io.ICsvBeanWriter;
import org.supercsv.prefs.CsvPreference;

import java.io.IOException;
import java.io.Writer;
import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class CsvWriter<T> {
    private Optional<ICsvBeanWriter> csvPojoWriter;
    private Optional<CSVWriter> csvStringBasedwriter;
    private FILETYPE fileType;
    List<T> domainPojos;

    private static final org.slf4j.Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public void write(T data, String[] fieldNames) throws IOException {
        if (isPojoBased() && csvPojoWriter.isPresent())
            csvPojoWriter.get().write(data, fieldNames);
        if (isStringBased() && csvStringBasedwriter.isPresent())
            csvStringBasedwriter.get().writeNext((String[]) data);
    }


    public boolean isStringBased() {
        return fileType == FILETYPE.STRINGBASED;
    }

    public boolean isPojoBased() {
        return fileType == FILETYPE.POJOBASED;
    }

    private static enum FILETYPE {
        STRINGBASED,
        POJOBASED
    }

    public static CsvWriter CreateStringBased(Writer writer, List domainPojos) {
        CsvWriter csvWriter = new CsvWriter();
        csvWriter.csvPojoWriter = Optional.empty();
        csvWriter.csvStringBasedwriter = Optional.ofNullable(new CSVWriter(writer, ',', CSVWriter.NO_QUOTE_CHARACTER, "\r\n"));
        csvWriter.fileType = FILETYPE.STRINGBASED;
        csvWriter.domainPojos = domainPojos;
        return csvWriter;
    }

    public static CsvWriter CreatePojoBased(Writer writer, CsvPreference csvPreference, List<? extends DownloadableCsv> domainPojos) {
        CsvWriter csvWriter = new CsvWriter();
        csvWriter.csvPojoWriter = Optional.ofNullable(new CsvBeanWriter(writer, csvPreference));
        csvWriter.fileType = FILETYPE.POJOBASED;
        csvWriter.csvStringBasedwriter = Optional.empty();
        csvWriter.domainPojos = domainPojos;
        return csvWriter;
    }

    private CsvWriter() {

    }

    public void writeHeader(String[] header) throws IOException {
        if (this.csvPojoWriter.isPresent())
            this.csvPojoWriter.get().writeHeader(header);
    }

    public void download(Consumer<? super T> action) throws Exception {
        try {
            for (T domainPojo : domainPojos) {
                action.accept(domainPojo);
            }
            close();
        } catch (Exception ex) {
            logger.error(ex.getStackTrace().toString());
        }
    }

    private void close() throws Exception {
        if (isPojoBased() && csvPojoWriter.isPresent()) {
            csvPojoWriter.get().close();
        } else if (isStringBased() && csvStringBasedwriter.isPresent()) {
            csvStringBasedwriter.get().close();
        }
    }

}
