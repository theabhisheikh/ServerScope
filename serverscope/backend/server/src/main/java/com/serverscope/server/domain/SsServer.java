package com.serverscope.server.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "ss_server")
public class SsServer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "code", nullable = false)
    private String code;

    @Column(name = "hostname", nullable = false)
    private String hostname;

    @Column(name = "ip_address_private")
    private String ipAddressPrivate;

    @Column(name = "ip_address_public")
    private String ipAddressPublic;

    @Column(name = "environment")
    private String environment;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private Instant updatedAt;

    public SsServer() {
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getHostname() {
        return hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }

    public String getIpAddressPrivate() {
        return ipAddressPrivate;
    }

    public void setIpAddressPrivate(String ipAddressPrivate) {
        this.ipAddressPrivate = ipAddressPrivate;
    }

    public String getIpAddressPublic() {
        return ipAddressPublic;
    }

    public void setIpAddressPublic(String ipAddressPublic) {
        this.ipAddressPublic = ipAddressPublic;
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
