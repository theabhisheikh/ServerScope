package com.serverscope.server.api.dto;

public class PackageDto {

    private String name;
    private String pkgName;
    private String version;
    private String release;
    private String arch;
    private String groupTag;

    public PackageDto() {
    }

    public PackageDto(String name, String pkgName, String version, String release, String arch, String groupTag) {
        this.name = name;
        this.pkgName = pkgName;
        this.version = version;
        this.release = release;
        this.arch = arch;
        this.groupTag = groupTag;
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
}
