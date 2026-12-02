package com.example.finalproject_patterns.exception;

public class ServiceException extends RuntimeException {
    private final String messageKey;

    public ServiceException(String messageKey) {
        super(messageKey);
        this.messageKey = messageKey;
    }

    public ServiceException(String messageKey, Throwable cause) {
        super(messageKey, cause);
        this.messageKey = messageKey;
    }

    public String getMessageKey() {
        return messageKey;
    }
}
