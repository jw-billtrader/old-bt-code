package com.jenrise.utils.email

import org.springframework.core.io.AbstractResource
import org.springframework.core.io.FileSystemResource
import java.io.File

class EmailAttachment() {
    var awsFilePath:String? = ""
    var attachmentFilePath: String? = null
    var attachmentApperanceName: String? = null
    var attachmentAsResource: AbstractResource? = null

    fun setAttachmentAsResource(attachmentByteArrayResource: AbstractResource, fileName: String){
        this.attachmentAsResource = attachmentByteArrayResource
        this.attachmentApperanceName = fileName
    }

    fun setAttachmentAsResource(filePathWithFileName: String, attachmentApperanceName: String){
        this.attachmentFilePath = filePathWithFileName
        this.attachmentApperanceName = attachmentApperanceName
        var file = File(this.attachmentFilePath)
        this.attachmentAsResource =  FileSystemResource( file)

    }




}