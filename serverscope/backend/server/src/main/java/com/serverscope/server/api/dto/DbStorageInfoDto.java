package com.serverscope.server.api.dto;

import java.util.List;

public class DbStorageInfoDto {

    private boolean dbRunning;
    private String message;
    private List<DbDatabaseSizeDto> databases;

    public DbStorageInfoDto() {
    }

    public DbStorageInfoDto(boolean dbRunning, String message, List<DbDatabaseSizeDto> databases) {
        this.dbRunning = dbRunning;
        this.message = message;
        this.databases = databases;
    }

    public boolean isDbRunning() {
        return dbRunning;
    }

    public String getMessage() {
        return message;
    }

    public List<DbDatabaseSizeDto> getDatabases() {
        return databases;
    }
}
