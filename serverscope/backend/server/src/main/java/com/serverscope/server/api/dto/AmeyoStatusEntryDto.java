package com.serverscope.server.api.dto;

public class AmeyoStatusEntryDto {

    private String component;
    private String status;
    private String details;

    public AmeyoStatusEntryDto() {
    }

    public AmeyoStatusEntryDto(String component, String status, String details) {
        this.component = component;
        this.status = status;
        this.details = details;
    }

    public String getComponent() {
        return component;
    }

    public String getStatus() {
        return status;
    }

    public String getDetails() {
        return details;
    }
}
