package com.serverscope.server.api.dto;

public class DependencyCheckDto {

    private String module;
    private String name;
    private boolean required;
    private String requiredPackageName;
    private String status;
    private String details;

    public DependencyCheckDto() {
    }

    public DependencyCheckDto(String module, String name, boolean required, String requiredPackageName,
                              String status, String details) {
        this.module = module;
        this.name = name;
        this.required = required;
        this.requiredPackageName = requiredPackageName;
        this.status = status;
        this.details = details;
    }

    public String getModule() {
        return module;
    }

    public String getName() {
        return name;
    }

    public boolean isRequired() {
        return required;
    }

    public String getRequiredPackageName() {
        return requiredPackageName;
    }

    public String getStatus() {
        return status;
    }

    public String getDetails() {
        return details;
    }
}
