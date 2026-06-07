package com.jenrise.utils.pdf

import java.util.HashMap

class PdfConfig private constructor() {

    var inputJrxml: String? = null
        private set
    var outputPdf: String? = null
        private set
    var model: Collection<*>? = null
        private set
    private val parameters: MutableMap<String, Any>

    init {
        parameters = HashMap()
    }

    fun inputJrxml(inputJrxml: String): PdfConfig {
        this.inputJrxml = inputJrxml
        return this
    }

    fun outputPdf(outputPdf: String): PdfConfig {
        this.outputPdf = outputPdf
        return this
    }

    fun model(model: Collection<*>): PdfConfig {
        this.model = model
        return this
    }

    fun parameters(parameters: Map<String, Any>): PdfConfig {
        this.parameters.putAll(parameters)
        return this
    }

    fun getParameters(): Map<String, Any> {
        return parameters
    }

    companion object {
        fun create(): PdfConfig  =PdfConfig()
    }
}
