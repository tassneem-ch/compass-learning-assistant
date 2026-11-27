package com.compass.ai;

/** Signals that an AI provider is unavailable. Triggers the fallback chain. */
public class AIServiceException extends RuntimeException {

    public AIServiceException(String message) {
        super(message);
    }

    public AIServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
