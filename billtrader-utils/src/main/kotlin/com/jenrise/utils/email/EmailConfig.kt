package com.jenrise.utils.email

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class EmailConfig(var fromName: String?,
                  var fromAddress: String?,
                  var toAddress: String?,
                  var bccAddress: Array<String> = arrayOf(),
                  var ccAddress: Array<String> = arrayOf(),
                  var subject: String = "",
                  var body: String = ""
                  ) {

    @get:JsonIgnore
    var attachmentList: MutableList<EmailAttachment> = mutableListOf()

    fun attachments(vararg attachments: EmailAttachment): EmailConfig  {
        attachments.forEach {  this.attachmentList.add(it) }
        return this
    }

    fun from(fromAddress: String?): EmailConfig  {
        this.fromAddress = fromAddress
        return this
    }

    fun to(toAddress: String?): EmailConfig  {
        this.toAddress = toAddress
        return this
    }

    fun cc(vararg ccAddresses: String?): EmailConfig {
        this.ccAddress = ccAddresses.filterNotNull().toList().toTypedArray()
        return this
    }

    fun bcc(vararg bccAddresses: String?): EmailConfig  {
        this.bccAddress = bccAddresses.filterNotNull().toList().toTypedArray()
        return this
    }

    fun subject(subject: String): EmailConfig  {
        this.subject = subject
        return this
    }

    fun body(emailBody: String): EmailConfig {
        this.body = emailBody
        return this
    }

    fun isBccEmpty(): Boolean = this.bccAddress.isNullOrEmpty()
    fun isCcEmpty(): Boolean =  this.ccAddress.isNullOrEmpty()

    companion object {
        fun create() =  EmailConfig("","","")
    }
}