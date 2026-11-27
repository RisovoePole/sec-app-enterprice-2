package org.example.orders.boot.notification;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableConfigurationProperties(NotificationProperties.class)
public class NotificationAutoConfiguration {

    @Bean
    @ConditionalOnProperty(name = "app.notification.sms-client-enabled", havingValue = "true")
    @ConditionalOnMissingBean(NotificationSender.class)
    public SmsClient smsClient() {
        return new SmsClient();
    }

    @Bean
    @ConditionalOnBean(SmsClient.class)
    @ConditionalOnMissingBean(NotificationSender.class)
    public NotificationSender smsNotificationSender() {
        return new SmsNotificationSender();
    }

    @Bean
    @ConditionalOnMissingBean({SmsClient.class, NotificationSender.class})
    public NotificationSender consoleNotificationSender() {
        return new ConsoleNotificationSender();
    }
}
