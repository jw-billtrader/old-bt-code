package com.jenrise.utils.csv;

import org.supercsv.prefs.CsvPreference;
import org.supercsv.quote.AlwaysQuoteMode;

public abstract class AbstractCsvDownloader<K,T extends CsvWriter<K>> implements IDownloader {

    protected static final CsvPreference CSV_PREFERENCE = new CsvPreference.Builder(CsvPreference.EXCEL_PREFERENCE).useQuoteMode(new AlwaysQuoteMode()).build();

    protected CsvSetup csvSetup;
    protected T csvWriter;

    protected String outputFilename;

    @Override
    public boolean isStringBased() {
        return this.csvWriter.isStringBased();
    }

    @Override
    public boolean isPojoBased() {
        return this.csvWriter.isPojoBased();
    }

    public String getOutputFileName() {
        return this.outputFilename;
    }



}

