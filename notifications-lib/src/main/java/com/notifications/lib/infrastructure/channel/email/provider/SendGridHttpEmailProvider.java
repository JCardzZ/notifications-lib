package com.notifications.lib.infrastructure.channel.email.provider;

import com.notifications.lib.domain.model.EmailNotification;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static java.nio.charset.StandardCharsets.UTF_8;

public class SendGridHttpEmailProvider implements EmailProvider {

    private final HttpClient httpClient;
    private final String apiKey;
    private final URI endpoint;

    public SendGridHttpEmailProvider(HttpClient httpClient, String apiKey, URI endpoint) {
        this.httpClient = httpClient;
        this.apiKey = apiKey;
        this.endpoint = endpoint;
    }

    @Override
    public void send(EmailNotification notification) {
        String json = """
                {
                  "to":"%s",
                  "subject":"%s",
                  "content":"%s"
                }
                """.formatted(notification.recipient(), notification.subject(), notification.message());

        HttpRequest request = HttpRequest.newBuilder(endpoint)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, UTF_8))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new RuntimeException("Provider rejected request. status=" + response.statusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("HTTP provider error", e);
        }
    }
}
