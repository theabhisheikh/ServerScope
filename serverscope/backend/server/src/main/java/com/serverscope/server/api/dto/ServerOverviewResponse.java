package com.serverscope.server.api.dto;

import java.util.List;

public class ServerOverviewResponse {

    private CustomerDto customer;
    private ServerDto server;
    private CaptureSummaryDto capture;
    private List<CaptureSummaryDto> capturesRecent;
    private SpecsDto specs;
    private List<VolumeDto> volumes;
    private List<VolumeDto> volumesImportant;
    private List<PackageDto> packages;
    private List<PackageDto> keyPackages;
    private List<DependencyCheckDto> dependencies;
    private DbStorageInfoDto dbStorage;
    private List<Integer> pageSizeOptions;
    private int recentCapturesLimit;

    public ServerOverviewResponse() {
    }

    public ServerOverviewResponse(CustomerDto customer,
                                  ServerDto server,
                                  CaptureSummaryDto capture,
                                  List<CaptureSummaryDto> capturesRecent,
                                  SpecsDto specs,
                                  List<VolumeDto> volumes,
                                  List<VolumeDto> volumesImportant,
                                  List<PackageDto> packages,
                                  List<PackageDto> keyPackages,
                                  List<DependencyCheckDto> dependencies,
                                  DbStorageInfoDto dbStorage,
                                  List<Integer> pageSizeOptions,
                                  int recentCapturesLimit) {
        this.customer = customer;
        this.server = server;
        this.capture = capture;
        this.capturesRecent = capturesRecent;
        this.specs = specs;
        this.volumes = volumes;
        this.volumesImportant = volumesImportant;
        this.packages = packages;
        this.keyPackages = keyPackages;
        this.dependencies = dependencies;
        this.dbStorage = dbStorage;
        this.pageSizeOptions = pageSizeOptions;
        this.recentCapturesLimit = recentCapturesLimit;
    }

    public CustomerDto getCustomer() {
        return customer;
    }

    public ServerDto getServer() {
        return server;
    }

    public CaptureSummaryDto getCapture() {
        return capture;
    }

    public List<CaptureSummaryDto> getCapturesRecent() {
        return capturesRecent;
    }

    public SpecsDto getSpecs() {
        return specs;
    }

    public List<VolumeDto> getVolumes() {
        return volumes;
    }

    public List<VolumeDto> getVolumesImportant() {
        return volumesImportant;
    }

    public List<PackageDto> getPackages() {
        return packages;
    }

    public List<PackageDto> getKeyPackages() {
        return keyPackages;
    }

    public List<DependencyCheckDto> getDependencies() {
        return dependencies;
    }

    public DbStorageInfoDto getDbStorage() {
        return dbStorage;
    }

    public List<Integer> getPageSizeOptions() {
        return pageSizeOptions;
    }

    public int getRecentCapturesLimit() {
        return recentCapturesLimit;
    }
}
