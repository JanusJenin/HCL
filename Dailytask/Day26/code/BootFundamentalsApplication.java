package com.janus.day26;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@EnableConfigurationProperties(AppSettings.class)
public class BootFundamentalsApplication {

    public static void main(String[] args) {
        SpringApplication.run(BootFundamentalsApplication.class, args);
    }
}

@ConfigurationProperties(prefix = "app")
record AppSettings(String name, String environment) {
}

@RestController
class StatusController {

    private final AppSettings settings;

    StatusController(AppSettings settings) {
        this.settings = settings;
    }

    @GetMapping("/api/status")
    String status() {
        return settings.name() + " is running in " + settings.environment() + " mode.";
    }
}
