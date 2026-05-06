package org.halkKatilim.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${automation.report.email.to}")
    private String toEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendTestReport(String filePath) {
        File file = new File(filePath);

        if (!file.exists()) {
            return;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Test Otomasyon Sonuçları");
            helper.setText("Merhaba,\n\nSon yapılan otomasyon testlerinin raporu ekte sunulmuştur.\n\nİyi çalışmalar.");

            FileSystemResource res = new FileSystemResource(file);
            helper.addAttachment(file.getName(), res);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("E-posta gönderimi sırasında hata oluştu: " + e.getMessage());
        }
    }
}
