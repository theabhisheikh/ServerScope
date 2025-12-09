package com.serverscope.server.api.dto;

import java.time.Instant;

public class VolumeDto {

    private String filesystem;
    private String mountPoint;
    private long sizeKb;
    private long usedKb;
    private int usePercent;
    private Instant capturedAt;

    public VolumeDto() {
    }

    public VolumeDto(String filesystem, String mountPoint, long sizeKb, long usedKb, int usePercent, Instant capturedAt) {
        this.filesystem = filesystem;
        this.mountPoint = mountPoint;
        this.sizeKb = sizeKb;
        this.usedKb = usedKb;
        this.usePercent = usePercent;
        this.capturedAt = capturedAt;
    }

    public String getFilesystem() {
        return filesystem;
    }

    public String getMountPoint() {
        return mountPoint;
    }

    public long getSizeKb() {
        return sizeKb;
    }

    public long getUsedKb() {
        return usedKb;
    }

    public int getUsePercent() {
        return usePercent;
    }

    public Instant getCapturedAt() {
        return capturedAt;
    }
}
