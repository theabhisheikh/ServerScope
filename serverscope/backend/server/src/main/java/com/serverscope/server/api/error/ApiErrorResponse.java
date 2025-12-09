package com.serverscope.server.api.error;

public class ApiErrorResponse {

    private final String error;
    private final String message;
    private final int status;
    private final String timestamp;

    public ApiErrorResponse(String error, String message, int status, String timestamp) {
        this.error = error;
        this.message = message;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public int getStatus() {
        return status;
    }

    public String getTimestamp() {
        return timestamp;
    }
}
