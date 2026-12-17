package com.janus.exam.common.exception;

/**
 * Thrown when SMTP email configuration is missing or sending a verification email fails.
 */
public class EmailDeliveryException extends RuntimeException {

    private final boolean configurationMissing;

    public EmailDeliveryException(String message, boolean configurationMissing) {
        super(message);
        this.configurationMissing = configurationMissing;
    }

    public EmailDeliveryException(String message, Throwable cause) {
        super(message, cause);
        this.configurationMissing = false;
    }

    public boolean isConfigurationMissing() {
        return configurationMissing;
    }
}
