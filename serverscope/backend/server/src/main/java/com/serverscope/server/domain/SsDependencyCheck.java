package com.serverscope.server.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "ss_dependency_check")
public class SsDependencyCheck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "server_id", nullable = false)
    private Long serverId;

    @Column(name = "capture_id", nullable = false)
    private Long captureId;

    @Column(name = "ip_address_private")
    private String ipAddressPrivate;

    @Column(name = "module")
    private String module;

    @Column(name = "name")
    private String name;

    @Column(name = "required", nullable = false)
    private boolean required;

    @Column(name = "required_package_name")
    private String requiredPackageName;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "details", columnDefinition = "text")
    private String details;

    @Column(name = "created_at")
    private Instant createdAt;

    public SsDependencyCheck() {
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

    public Long getCaptureId() {
        return captureId;
    }

    public String getIpAddressPrivate() {
        return ipAddressPrivate;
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

    public Instant getCreatedAt() {
        return createdAt;
    }
}
