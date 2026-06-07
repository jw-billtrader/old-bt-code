package com.jenrise.utils.email;

import org.springframework.mail.MailException;
import org.springframework.mail.javamail.MimeMessageHelper;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;

public interface EmailSender {

    public void send(String to, String subject, String body);

    public void send(final EmailConfig configObj, final boolean htmlBody);

    public void errorRecovery(MailException ex, final EmailConfig configOb);

    public MimeMessageHelper prepareMessage(final EmailConfig configObj, MimeMessage mimeMessage, boolean htmlBody)throws MessagingException, UnsupportedEncodingException;

}
