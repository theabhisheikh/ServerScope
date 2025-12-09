package com.serverscope.server.api.dto;

public class CustomerDto {

    private Long id;
    private String code;
    private String name;
    private String description;

    public CustomerDto() {
    }

    public CustomerDto(Long id, String code, String name, String description) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
