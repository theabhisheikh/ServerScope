package com.serverscope.server.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "ss_capture_session")
public class SsCaptureSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "server_id", nullable = false)
    private Long serverId;

    @Column(name = "ip_address_private")
    private String ipAddressPrivate;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "trigger_type", nullable = false)
    private String triggerType;

    @Column(name = "triggered_by")
    private String triggeredBy;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "ended_at")
    private Instant endedAt;

    @Column(name = "error_message")
    private String errorMessage;

    public SsCaptureSession() {
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Long getServerId() {
        return serverId;
    }

    public String getIpAddressPrivate() {
        return ipAddressPrivate;
    }

    public String getStatus() {
        return status;
    }

    public String getTriggerType() {
        return triggerType;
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

    public String getErrorMessage() {
        return errorMessage;
    }
}
