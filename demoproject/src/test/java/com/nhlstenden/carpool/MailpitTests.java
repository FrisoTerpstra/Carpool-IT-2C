package com.nhlstenden.carpool;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.testcontainers.containers.GenericContainer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MailpitTests
{
    @Test
    void testMailSender_sendMessage_isCapturedByMailpit() throws Exception
    {
        // A disposable mail catcher proves delivery without contacting a real mailbox.
        try (GenericContainer<?> mailpit = new GenericContainer<>("axllent/mailpit:v1.27.4")
                .withExposedPorts(1025, 8025))
        {
            mailpit.start();

            JavaMailSenderImpl sender = new JavaMailSenderImpl();
            sender.setHost(mailpit.getHost());
            sender.setPort(mailpit.getMappedPort(1025));

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("carpool@example.test");
            message.setTo("passenger@example.test");
            message.setSubject("Carpool development delivery check");
            message.setText("This test message stays in Mailpit.");
            sender.send(message);

            String inboxUrl = "http://" + mailpit.getHost() + ":"
                    + mailpit.getMappedPort(8025) + "/api/v1/messages";
            HttpRequest request = HttpRequest.newBuilder(URI.create(inboxUrl)).GET().build();
            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            assertEquals(200, response.statusCode());
            assertTrue(response.body().contains("Carpool development delivery check"));
            assertTrue(response.body().contains("passenger@example.test"));
        }
    }
}