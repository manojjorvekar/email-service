package com.scaler.emailservice.consumers;

import com.scaler.emailservice.dtos.SendEmailEventDto;
import com.scaler.emailservice.utils.EmailUtil;
import jakarta.mail.Authenticator;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.Properties;

@Service
public class SendEmailEventConsumer {
    private ObjectMapper objectMapper;

    public SendEmailEventConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "sendEmail", groupId = "emailService")
    public void handleSendEmailEvent(String message)  {
        try {
            // This will only work if 'message' looks like {"to":"...", "body":"..."}
            SendEmailEventDto event = objectMapper.readValue(message, SendEmailEventDto.class);

            // ... rest of your email logic
            System.out.println("Sending email to: " + event.getTo());



        String to = event.getTo();
        String body = event.getBody();
        String from = event.getFrom();
        String subject = event.getSubject();

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com"); //SMTP Host
        props.put("mail.smtp.port", "587"); //TLS Port
        props.put("mail.smtp.auth", "true"); //enable authentication
        props.put("mail.smtp.starttls.enable", "true"); //enable STARTTLS

        //create Authenticator object to pass in Session.getInstance argument
        Authenticator auth = new Authenticator() {
            //override the getPasswordAuthentication method
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication("manojjorvekar@gmail.com", "dcgzbajisdvaaimg");
            }
        };
        Session session = Session.getInstance(props, auth);

        EmailUtil.sendEmail(session, to,subject, body);

        } catch (Exception e) {
            System.err.println("Failed to parse Kafka message. Raw content: " + message);
            // Do not throw the exception here, or the listener will stop/retry indefinitely
        }
    }
}
