package com.jenrise.utils.email

import java.io.File

import org.springframework.core.io.{AbstractResource, FileSystemResource}

case class EmailAttachment() {

  var attachmentFilePath: String = null
  var attachmentApperanceName: String = null
  var attachmentAsResource: AbstractResource = null


  def setAttachmentAsResource(attachmentByteArrayResource: AbstractResource, fileName: String): Unit = {
    this.attachmentAsResource = attachmentByteArrayResource
    this.attachmentApperanceName = fileName
  }

  def setAttachmentAsResource(filePathWithFileName: String, attachmentApperanceName: String): Unit = {
    this.attachmentFilePath = filePathWithFileName
    this.attachmentApperanceName = attachmentApperanceName
    this.attachmentAsResource = new FileSystemResource(new File(this.attachmentFilePath))
  }
}
