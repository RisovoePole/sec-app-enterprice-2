package org.example.orders.boot.notification;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.notification")
public class NotificationProperties {

    /**
     * Simulates presence of an external SMS integration on the classpath/infrastructure.
     */
    private boolean smsClientEnabled = false;

    public boolean isSmsClientEnabled() {
        return smsClientEnabled;
    }

    public void setSmsClientEnabled(boolean smsClientEnabled) {
        this.smsClientEnabled = smsClientEnabled;
    }
}
