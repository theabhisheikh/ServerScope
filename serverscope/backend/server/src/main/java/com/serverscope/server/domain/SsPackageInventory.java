package com.serverscope.server.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "ss_package_inventory")
public class SsPackageInventory {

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

    @Column(name = "name")
    private String name;

    @Column(name = "pkg_name")
    private String pkgName;

    @Column(name = "version")
    private String version;

    @Column(name = "release")
    private String release;

    @Column(name = "arch")
    private String arch;

    @Column(name = "group_tag")
    private String groupTag;

    @Column(name = "raw_line", nullable = false, columnDefinition = "text")
    private String rawLine;

    @Column(name = "created_at")
    private Instant createdAt;

    public SsPackageInventory() {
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

    public String getName() {
        return name;
    }

    public String getPkgName() {
        return pkgName;
    }

    public String getVersion() {
        return version;
    }

    public String getRelease() {
        return release;
    }

    public String getArch() {
        return arch;
    }

    public String getGroupTag() {
        return groupTag;
    }

    public String getRawLine() {
        return rawLine;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
