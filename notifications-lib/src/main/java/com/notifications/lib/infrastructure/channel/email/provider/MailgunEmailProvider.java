package com.notifications.lib.infrastructure.channel.email.provider;

import com.notifications.lib.domain.model.EmailNotification;
import com.notifications.lib.infrastructure.channel.email.EmailChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MailgunEmailProvider implements EmailProvider {

    private static final Logger log = LoggerFactory.getLogger(EmailChannel.class);

    private final String apiKey;

    public MailgunEmailProvider(String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public void send(EmailNotification notification) {
        log.info("[Mailgun] Email sent to={} subject={}",
                notification.recipient(),
                notification.subject());
    }
}
