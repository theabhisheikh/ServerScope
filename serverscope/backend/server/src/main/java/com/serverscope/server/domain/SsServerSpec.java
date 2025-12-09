package com.serverscope.server.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "ss_server_spec")
public class SsServerSpec {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "server_id", nullable = false)
    private Long serverId;

    @Column(name = "capture_id", nullable = false)
    private Long captureId;

    @Column(name = "ip_address_private")
    private String ipAddressPrivate;

    @Column(name = "namespace", nullable = false)
    private String namespace;

    @Column(name = "key", nullable = false)
    private String key;

    @Column(name = "value", nullable = false, columnDefinition = "text")
    private String value;

    @Column(name = "created_at")
    private Instant createdAt;

    public SsServerSpec() {
    }

    public Long getId() {
        return id;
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

    public String getNamespace() {
        return namespace;
    }

    public String getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
