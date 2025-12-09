package com.serverscope.server.api.dto;

import java.time.Instant;

public class CaptureSummaryDto {

    private Long id;
    private String status;
    private String triggerType;
    private String triggerLabel;
    private String triggeredBy;
    private Instant startedAt;
    private Instant endedAt;

    public CaptureSummaryDto() {
    }

    public CaptureSummaryDto(Long id, String status, String triggerType, String triggerLabel,
                             String triggeredBy, Instant startedAt, Instant endedAt) {
        this.id = id;
        this.status = status;
        this.triggerType = triggerType;
        this.triggerLabel = triggerLabel;
        this.triggeredBy = triggeredBy;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
    }

    public Long getId() {
        return id;
    }

    public String getStatus() {
        return status;
    }

    public String getTriggerType() {
        return triggerType;
    }

    public String getTriggerLabel() {
        return triggerLabel;
    }

    public String getTriggeredBy() {
        return triggeredBy;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getEndedAt() {
        return endedAt;
    }
}
