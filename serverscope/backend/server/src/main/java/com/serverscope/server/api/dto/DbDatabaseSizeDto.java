package com.serverscope.server.api.dto;

public class DbDatabaseSizeDto {

    private String name;
    private long sizeBytes;
    private String sizeHuman;

    public DbDatabaseSizeDto() {
    }

    public DbDatabaseSizeDto(String name, long sizeBytes, String sizeHuman) {
        this.name = name;
        this.sizeBytes = sizeBytes;
        this.sizeHuman = sizeHuman;
    }

    public String getName() {
        return name;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public String getSizeHuman() {
        return sizeHuman;
    }
}
