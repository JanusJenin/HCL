package com.janus.day25;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@SpringBootApplication
public class NotificationLabApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationLabApplication.class, args);
    }
}

interface NotificationSender {
    void send(String message);
}

@Component
@Primary
class EmailNotificationSender implements NotificationSender {

    @PostConstruct
    void start() {
        System.out.println("Email sender bean created.");
    }

    @Override
    public void send(String message) {
        System.out.println("Email: " + message);
    }

    @PreDestroy
    void stop() {
        System.out.println("Email sender bean closed.");
    }
}

@Component
class SmsNotificationSender implements NotificationSender {

    @Override
    public void send(String message) {
        System.out.println("SMS: " + message);
    }
}

@Service
class NotificationService {

    private final NotificationSender defaultSender;
    private final NotificationSender smsSender;

    NotificationService(
            NotificationSender defaultSender,
            @Qualifier("smsNotificationSender") NotificationSender smsSender) {
        this.defaultSender = defaultSender;
        this.smsSender = smsSender;
    }

    void sendBoth(String message) {
        defaultSender.send(message);
        smsSender.send(message);
    }
}

@Configuration
class LabConfiguration {

    @Bean
    CommandLineRunner runLab(NotificationService service) {
        return args -> service.sendBoth("Your library book is due tomorrow.");
    }
}
