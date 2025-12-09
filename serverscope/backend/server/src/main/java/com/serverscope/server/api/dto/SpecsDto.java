package com.serverscope.server.api.dto;

import java.util.List;
import java.util.Map;

public class SpecsDto {

    public static class SystemSpecs {
        private String hostname;
        private String ipAddressPrivate;
        private String hostnameIps;
        private List<String> publicIps;

        public SystemSpecs() {}

        public SystemSpecs(String hostname, String ipAddressPrivate, String hostnameIps, List<String> publicIps) {
            this.hostname = hostname;
            this.ipAddressPrivate = ipAddressPrivate;
            this.hostnameIps = hostnameIps;
            this.publicIps = publicIps;
        }

        public String getHostname() {
            return hostname;
        }

        public String getIpAddressPrivate() {
            return ipAddressPrivate;
        }

        public String getHostnameIps() {
            return hostnameIps;
        }

        public List<String> getPublicIps() {
            return publicIps;
        }
    }

    public static class OsSpecs {
        private String osName;
        private String osVersion;
        private String kernel;

        public OsSpecs() {}

        public OsSpecs(String osName, String osVersion, String kernel) {
            this.osName = osName;
            this.osVersion = osVersion;
            this.kernel = kernel;
        }

        public String getOsName() {
            return osName;
        }

        public String getOsVersion() {
            return osVersion;
        }

        public String getKernel() {
            return kernel;
        }
    }

    public static class CpuSpecs {
        private Integer cores;

        public CpuSpecs() {}

        public CpuSpecs(Integer cores) {
            this.cores = cores;
        }

        public Integer getCores() {
            return cores;
        }
    }

    public static class MemorySpecs {
        private Long ramMbTotal;
        private Long ramMbUsed;

        public MemorySpecs() {}

        public MemorySpecs(Long ramMbTotal, Long ramMbUsed) {
            this.ramMbTotal = ramMbTotal;
            this.ramMbUsed = ramMbUsed;
        }

        public Long getRamMbTotal() {
            return ramMbTotal;
        }

        public Long getRamMbUsed() {
            return ramMbUsed;
        }
    }

    public static class LoadSpecs {
        private String load1;
        private String load5;
        private String load15;

        public LoadSpecs() {}

        public LoadSpecs(String load1, String load5, String load15) {
            this.load1 = load1;
            this.load5 = load5;
            this.load15 = load15;
        }

        public String getLoad1() {
            return load1;
        }

        public String getLoad5() {
            return load5;
        }

        public String getLoad15() {
            return load15;
        }
    }

    public static class UptimeSpecs {
        private Long uptimeSeconds;

        public UptimeSpecs() {}

        public UptimeSpecs(Long uptimeSeconds) {
            this.uptimeSeconds = uptimeSeconds;
        }

        public Long getUptimeSeconds() {
            return uptimeSeconds;
        }
    }

    public static class ExtraSpecs {
        private String etcHosts;
        private String ifconfig;
        private String route;

        public ExtraSpecs() {}

        public ExtraSpecs(String etcHosts, String ifconfig, String route) {
            this.etcHosts = etcHosts;
            this.ifconfig = ifconfig;
            this.route = route;
        }

        public String getEtcHosts() {
            return etcHosts;
        }

        public String getIfconfig() {
            return ifconfig;
        }

        public String getRoute() {
            return route;
        }
    }

    private SystemSpecs system;
    private OsSpecs os;
    private CpuSpecs cpu;
    private MemorySpecs memory;
    private LoadSpecs load;
    private UptimeSpecs uptime;
    private ExtraSpecs extra;
    private String ameyoStatusRaw;
    private java.util.List<AmeyoStatusEntryDto> ameyoStatus;
    private Map<String, String> flatSpecs;

    public SpecsDto() {
    }

    public SpecsDto(SystemSpecs system, OsSpecs os, CpuSpecs cpu, MemorySpecs memory,
                    LoadSpecs load, UptimeSpecs uptime, ExtraSpecs extra,
                    String ameyoStatusRaw,
                    java.util.List<AmeyoStatusEntryDto> ameyoStatus,
                    Map<String, String> flatSpecs) {
        this.system = system;
        this.os = os;
        this.cpu = cpu;
        this.memory = memory;
        this.load = load;
        this.uptime = uptime;
        this.extra = extra;
        this.ameyoStatusRaw = ameyoStatusRaw;
        this.ameyoStatus = ameyoStatus;
        this.flatSpecs = flatSpecs;
    }

    public SystemSpecs getSystem() {
        return system;
    }

    public OsSpecs getOs() {
        return os;
    }

    public CpuSpecs getCpu() {
        return cpu;
    }

    public MemorySpecs getMemory() {
        return memory;
    }

    public LoadSpecs getLoad() {
        return load;
    }

    public UptimeSpecs getUptime() {
        return uptime;
    }

    public ExtraSpecs getExtra() {
        return extra;
    }

    public String getAmeyoStatusRaw() {
        return ameyoStatusRaw;
    }

    public java.util.List<AmeyoStatusEntryDto> getAmeyoStatus() {
        return ameyoStatus;
    }

    public Map<String, String> getFlatSpecs() {
        return flatSpecs;
    }
}
