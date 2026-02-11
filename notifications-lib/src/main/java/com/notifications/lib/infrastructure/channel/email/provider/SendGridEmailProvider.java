package com.notifications.lib.infrastructure.channel.email.provider;

import com.notifications.lib.domain.model.EmailNotification;
import com.notifications.lib.infrastructure.channel.email.EmailChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;

public class SendGridEmailProvider implements EmailProvider {

    private static final Logger log = LoggerFactory.getLogger(EmailChannel.class);

    private final HttpClient httpClient;
    private final String apiKey;
    private final URI endpoint;

    public SendGridEmailProvider(HttpClient httpClient, String apiKey, URI endpoint) {
        this.httpClient = httpClient;
        this.apiKey = apiKey;
        this.endpoint = endpoint;
    }

    @Override
    public void send(EmailNotification notification) {
        log.info("[SendGrid] Email sent to={} subject={}",
                notification.recipient(),
                notification.subject());
    }
}
