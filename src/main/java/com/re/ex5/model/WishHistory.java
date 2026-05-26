package com.re.ex5.model;

import java.time.Instant;

public class WishHistory {
    private Long id;
    private String endpoint;
    private String requestData;
    private String result; // SUCCESS or REJECTED
    private int httpStatus;
    private String message;
    private Instant timestamp;

    public WishHistory() {
    }

    public WishHistory(Long id, String endpoint, String requestData, String result, int httpStatus, String message) {
        this.id = id;
        this.endpoint = endpoint;
        this.requestData = requestData;
        this.result = result;
        this.httpStatus = httpStatus;
        this.message = message;
        this.timestamp = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getRequestData() {
        return requestData;
    }

    public void setRequestData(String requestData) {
        this.requestData = requestData;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public void setHttpStatus(int httpStatus) {
        this.httpStatus = httpStatus;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}

