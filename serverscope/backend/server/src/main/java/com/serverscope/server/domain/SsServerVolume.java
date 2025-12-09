package com.serverscope.server.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "ss_server_volume")
public class SsServerVolume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "server_id", nullable = false)
    private Long serverId;

    @Column(name = "ip_address_private")
    private String ipAddressPrivate;

    @Column(name = "capture_id", nullable = false)
    private Long captureId;

    @Column(name = "filesystem")
    private String filesystem;

    @Column(name = "mount_point")
    private String mountPoint;

    @Column(name = "size_kb")
    private Long sizeKb;

    @Column(name = "used_kb")
    private Long usedKb;

    @Column(name = "use_percent")
    private Integer usePercent;

    @Column(name = "captured_at")
    private Instant capturedAt;

    public SsServerVolume() {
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

    public Long getCaptureId() {
        return captureId;
    }

    public String getFilesystem() {
        return filesystem;
    }

    public String getMountPoint() {
        return mountPoint;
    }

    public Long getSizeKb() {
        return sizeKb;
    }

    public Long getUsedKb() {
        return usedKb;
    }

    public Integer getUsePercent() {
        return usePercent;
    }

    public Instant getCapturedAt() {
        return capturedAt;
    }
}
