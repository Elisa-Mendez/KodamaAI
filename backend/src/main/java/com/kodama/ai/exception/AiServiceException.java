package com.kodama.ai.exception;

public class AiServiceException extends RuntimeException {
    private final boolean rateLimited;

    public AiServiceException(String message) {
        super(message);
        this.rateLimited = false;
    }

    public AiServiceException(String message, Throwable cause) {
        super(message, cause);
        this.rateLimited = false;
    }

    public AiServiceException(String message, boolean rateLimited, Throwable cause) {
        super(message, cause);
        this.rateLimited = rateLimited;
    }

    public boolean isRateLimited() {
        return rateLimited;
    }
}
