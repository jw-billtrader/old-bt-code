package com.jenrise.utils.email

import org.springframework.mail.MailException
import org.springframework.mail.javamail.MimeMessageHelper
import java.io.UnsupportedEncodingException
import javax.mail.MessagingException
import javax.mail.internet.MimeMessage

interface EmailSender {

    fun send(to: String, subject: String, body: String)

    fun send(configObj: EmailConfig, htmlBody: Boolean)

    fun errorRecovery(ex: MailException, emailConfig: EmailConfig)

    @Throws(MessagingException::class, UnsupportedEncodingException::class)
    fun prepareMessage(emailConfig: EmailConfig, mimeMessage: MimeMessage, htmlBody: Boolean): MimeMessageHelper

}