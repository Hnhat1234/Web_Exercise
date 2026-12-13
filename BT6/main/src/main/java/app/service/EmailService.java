package app.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import app.util.Otp;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String from;

    public EmailService(JavaMailSender mailSender,
            @Value("${app.mail.from:}") String from,
            @Value("${spring.mail.username:}") String username) {
        this.mailSender = mailSender;
        this.from = from.isBlank() ? username : from;
    }

    public void sendVerificationCode(String to, String username, String code) {
        send(to, "Verify your Web Exercise account",
                "Hello " + username + ",\n\n"
                        + "Your verification code is: " + code + "\n\n"
                        + "It expires in " + Otp.VALID_MINUTES + " minutes.");
    }

    public void sendPasswordResetCode(String to, String code) {
        send(to, "Reset your Web Exercise password",
                "Your password reset code is: " + code + "\n\n"
                        + "It expires in " + Otp.VALID_MINUTES + " minutes.");
    }

    private void send(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        if (from != null && !from.isBlank()) {
            message.setFrom(from);
        }
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }
}
