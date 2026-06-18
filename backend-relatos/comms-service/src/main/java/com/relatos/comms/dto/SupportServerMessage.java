package com.relatos.comms.dto;

import java.time.Instant;

public class SupportServerMessage {
    private String sender;
    private String message;
    private boolean error;
    private Instant timestamp;

    public static SupportServerMessage assistant(String message) {
        SupportServerMessage response = new SupportServerMessage();
        response.setSender("assistant");
        response.setMessage(message);
        response.setError(false);
        response.setTimestamp(Instant.now());
        return response;
    }

    public static SupportServerMessage error(String message) {
        SupportServerMessage response = new SupportServerMessage();
        response.setSender("system");
        response.setMessage(message);
        response.setError(true);
        response.setTimestamp(Instant.now());
        return response;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isError() {
        return error;
    }

    public void setError(boolean error) {
        this.error = error;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
