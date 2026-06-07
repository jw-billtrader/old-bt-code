package com.jenrise.utils.pdf;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by jw on 18/11/16.
 */
public class PdfConfig {

    private String inputJrxml;
    private String outputPdf;
    private Collection model;
    private Map<String, Object> parameters;


    public static PdfConfig create() {
        return new PdfConfig();
    }

    private PdfConfig() {
        parameters = new HashMap<String, Object>();
    }

    public PdfConfig inputJrxml(String inputJrxml) {
        this.inputJrxml = inputJrxml;
        return this;
    }

    public PdfConfig outputPdf(String outputPdf) {
        this.outputPdf = outputPdf;
        return this;
    }

    public PdfConfig model(Collection model) {
        this.model = model;
        return this;
    }

    public PdfConfig parameters(Map<String, Object> parameters) {
        this.parameters.putAll(parameters);
        return this;
    }

    public String getInputJrxml() {
        return inputJrxml;
    }

    public String getOutputPdf() {
        return outputPdf;
    }

    public Collection getModel() {
        return model;
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }
}
