package com.voltfix.admin.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class ResendEmailSender {
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String fromAddress;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();

    public ResendEmailSender(ObjectMapper objectMapper,
                             @Value("${voltfix.email.resend-api-key:}") String apiKey,
                             @Value("${voltfix.email.from:VoltFix <onboarding@resend.dev>}") String fromAddress) {
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.fromAddress = fromAddress;
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    public void send(String recipient, String subject, String text) {
        if (!isConfigured()) throw new IllegalStateException("Password reset email is not configured yet.");
        try {
            String body = objectMapper.writeValueAsString(Map.of(
                    "from", fromAddress,
                    "to", List.of(recipient),
                    "subject", subject,
                    "text", text));
            HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.resend.com/emails"))
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300)
                throw new IllegalStateException("The email provider rejected the password reset message (HTTP "
                        + response.statusCode() + ").");
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Unable to prepare the password reset email.", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Sending the password reset email was interrupted.", ex);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to reach the email provider.", ex);
        }
    }
}
