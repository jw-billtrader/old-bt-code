package com.jenrise.utils.email

import java.util
import java.util.List

import scala.annotation.varargs


case class EmailConfig() {

  var fromName: String = null
  var fromAddress: String = null
  var toAddress: String = null
  var bccAddress: Seq[String] = null
  var ccAddress: Seq[String] = null
  var subject: String = null
  var body: String = null
  var attachmentList: List[EmailAttachment] = null


  //def transform(addresses: Array[String]): Array[String] = util.Arrays.stream(addresses).map((e: String) => e.trim.replace(";", ",")).collect(Collectors.joining(",")).split(",")

  def attachments(attachments: EmailAttachment*): EmailConfig = {
    this.attachmentList = new util.ArrayList[EmailAttachment]
    attachments.foreach((e: EmailAttachment) => setAttachment(e))
    this
  }

  def attachments(attachments: java.util.List[EmailAttachment]): EmailConfig = {
    this.attachmentList = new util.ArrayList[EmailAttachment]
    attachments.stream().forEach((e: EmailAttachment) => setAttachment(e))
    this
  }

  private def setAttachment(emailAttachment: EmailAttachment) = {
    this.attachmentList.add(emailAttachment)
  }

  def from(fromAddress: String): EmailConfig = {
    this.fromAddress = fromAddress
    this
  }

  def to(toAddress: String): EmailConfig = {
    this.toAddress = toAddress
    this
  }

  @varargs
  def cc(ccAddress: String*): EmailConfig = {
    this.ccAddress = ccAddress
    this
  }

  @varargs
  def bcc(bccAddress: String*): EmailConfig = {
    this.bccAddress = bccAddress
    this
  }

  def subject(subject: String): EmailConfig = {
    this.subject = subject
    this
  }

  def body(emailBody: String): EmailConfig = {
    this.body = emailBody
    this
  }

  def isBccEmpty(): Boolean = {
    Option(this.bccAddress).isEmpty
  }

  def isCcEmpty(): Boolean = {
    Option(this.ccAddress).isEmpty
  }

}

object EmailConfig {
//  val DO_NO_REPLY_EMAIL_ADDRESS = "donotreply@company.com"
//  val SUPPORT_EMAIL_ADDRESS = "support@company.com"
//  val BACK_OFFICE_EMAIL_ADDRESS = "backoffice@company.com"
//  val FINANCE_EMAIL_ADDRESS = "finance@company.com"

  def create = new EmailConfig
}
