package com.jenrise.billtrader.client.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.util.*
@JsonIgnoreProperties(ignoreUnknown = true)
data class Workflow(
    val lookupRef: String? = null
) {
    var id: String? = null
    var receiptBankId: String? = null
    var contactName: String? = null
    var contactEmail: String? = null
    var contactCode: String? = null
    var approverName: String? = null
    var approverEmail: String? = null
    var approverCode: String? = null
    var lookupDomain: String? = null
    var status: String? = null
    var lastActionDate: Date? = null
    var lastActionBy: String? = null
    var comments: String? = null
    var billerName: String? = null
    var invoiceNumber: String? = null
    var invoiceDate: Date? = null
    var invoiceAmount: String? = null
    var otherRef: String? = null
    var url: String? = null
    var aseanFlag: String? = null
    var integrationStatus: Boolean = false
    var integrationStatusMessage: String? = null

    fun valid(): Boolean {
        return this.approverName.isNotEmpty()
                && this.approverCode.isNotEmpty()
                && this.approverEmail.isNotEmpty()
                && this.contactName.isNotEmpty()
                && this.contactCode.isNotEmpty()
                && this.contactEmail.isNotEmpty()
                && this.aseanFlag.isNotEmpty()
    }

    private fun String?.isNotEmpty(): Boolean {
        return !(this.isNullOrEmpty() || this.isNullOrBlank())
    }


    fun set(input: Workflow) {
        this.approverName = (input.approverName)
        this.approverCode = (input.approverCode)
        this.approverEmail = (input.approverEmail)
        this.contactName = (input.contactName)
        this.contactCode = (input.contactCode)
        this.contactEmail = (input.contactEmail)
        this.aseanFlag = (input.aseanFlag)
        this.integrationStatus = (input.integrationStatus)
        this.integrationStatusMessage = (input.integrationStatusMessage)
    }
}
