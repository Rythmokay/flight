package org.flight.backend.service;

import org.flight.backend.config.AppProperties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Keeps the app awake on free hosting.
 * <p>
 * Render's free plan puts the app to sleep after 15 minutes without visitors. Every 5 minutes this
 * job calls the app's own public address ({@code /api/health}), which counts as a visitor.
 * <p>
 * It only runs when a public address is configured: on Render that happens automatically (Render
 * sets RENDER_EXTERNAL_URL). On your own computer there is no address, so the job does nothing.
 */
@Component
public class KeepAliveJob {

    private static final Logger log = LoggerFactory.getLogger(KeepAliveJob.class);

    private final String publicUrl;
    private final RestClient restClient = RestClient.create();

    public KeepAliveJob(AppProperties properties) {
        this.publicUrl = properties.keepAlive().url();
        if (isEnabled()) {
            log.info("Keep-alive is on: calling {}/api/health every 5 minutes", publicUrl);
        }
    }

    @Scheduled(fixedDelayString = "PT5M", initialDelayString = "PT1M")
    public void pingHealthRoute() {
        if (!isEnabled()) {
            return;
        }
        try {
            restClient.get().uri(publicUrl + "/api/health").retrieve().toBodilessEntity();
        } catch (RestClientException error) {
            // Not serious: the next ping is in 5 minutes.
            log.warn("Keep-alive ping failed: {}", error.getMessage());
        }
    }

    private boolean isEnabled() {
        return publicUrl != null && !publicUrl.isBlank();
    }
}
