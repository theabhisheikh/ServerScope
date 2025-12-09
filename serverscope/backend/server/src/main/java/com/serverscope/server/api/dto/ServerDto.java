package com.serverscope.server.api.dto;

public class ServerDto {

    private Long id;
    private String code;
    private String hostname;
    private String ipAddressPrivate;
    private String ipAddressPublic;

    public ServerDto() {
    }

    public ServerDto(Long id, String code, String hostname, String ipAddressPrivate, String ipAddressPublic) {
        this.id = id;
        this.code = code;
        this.hostname = hostname;
        this.ipAddressPrivate = ipAddressPrivate;
        this.ipAddressPublic = ipAddressPublic;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getHostname() {
        return hostname;
    }

    public String getIpAddressPrivate() {
        return ipAddressPrivate;
    }

    public String getIpAddressPublic() {
        return ipAddressPublic;
    }
}
