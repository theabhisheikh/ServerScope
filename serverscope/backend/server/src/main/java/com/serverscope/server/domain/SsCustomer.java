package com.serverscope.server.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "ss_customer")
public class SsCustomer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ip_address_private")
    private String ipAddressPrivate;

    @Column(name = "ip_address_public")
    private String ipAddressPublic;

    @Column(name = "code", unique = true)
    private String code;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private Instant updatedAt;

    public SsCustomer() {
    }

    // Getters and setters

    public Long getId() {
        return id;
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
