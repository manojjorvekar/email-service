package com.scaler.emailservice.consumers;

import com.scaler.emailservice.dtos.SendEmailEventDto;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;
import java.util.Properties;

@Service
public class SimpleEmailEvent {
    private ObjectMapper objectMapper;

    @Autowired
    public void SimpleEmailEvent(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

   // @KafkaListener(topics = "sendEmail", groupId = "emailService")
    public void handleSendEmailEvent(String message) {
        try {
            SendEmailEventDto event = objectMapper.readValue(message, SendEmailEventDto.class);

            Properties props = new Properties();
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");

            Session session = Session.getInstance(props, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication("manojjorvekar@gmail.com", "dcgzbajisdvaaimg");
                }
            });

            MimeMessage msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress("manojjorvekar@gmail.com", "App Team"));
            msg.setRecipient(Message.RecipientType.TO, new InternetAddress(event.getTo()));
            msg.setSubject(event.getSubject());
            msg.setText(event.getBody());
            System.out.println("msg created successfully..");

            Transport.send(msg);
            System.out.println("Email Sent Successfully to: " + event.getTo());

        } catch (Exception e) {
            System.err.println("Error processing email: " + e.getMessage());
        }
    }

}
