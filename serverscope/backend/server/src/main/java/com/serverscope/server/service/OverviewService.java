package com.serverscope.server.service;

import com.serverscope.server.api.dto.*;
import com.serverscope.server.api.error.ApiNotFoundException;
import com.serverscope.server.config.ServerScopeConfig;
import com.serverscope.server.domain.*;
import com.serverscope.server.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OverviewService {

    private final CustomerRepository customerRepository;
    private final ServerRepository serverRepository;
    private final CaptureSessionRepository captureSessionRepository;
    private final ServerSpecRepository serverSpecRepository;
    private final PackageInventoryRepository packageInventoryRepository;
    private final DependencyCheckRepository dependencyCheckRepository;
    private final ServerVolumeRepository serverVolumeRepository;
    private final JdbcTemplate jdbcTemplate;
    private final ServerScopeConfig config;

    public OverviewService(CustomerRepository customerRepository,
                           ServerRepository serverRepository,
                           CaptureSessionRepository captureSessionRepository,
                           ServerSpecRepository serverSpecRepository,
                           PackageInventoryRepository packageInventoryRepository,
                           DependencyCheckRepository dependencyCheckRepository,
                           ServerVolumeRepository serverVolumeRepository,
                           JdbcTemplate jdbcTemplate,
                           ServerScopeConfig config) {
        this.customerRepository = customerRepository;
        this.serverRepository = serverRepository;
        this.captureSessionRepository = captureSessionRepository;
        this.serverSpecRepository = serverSpecRepository;
        this.packageInventoryRepository = packageInventoryRepository;
        this.dependencyCheckRepository = dependencyCheckRepository;
        this.serverVolumeRepository = serverVolumeRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.config = config;
    }

    public ServerOverviewResponse getOverviewLatest(String customerCode, String serverCode) {
        SsCustomer customer = resolveCustomer(customerCode);
        SsServer server = resolveServer(customer, serverCode);

        SsCaptureSession capture = captureSessionRepository
                .findTop1ByServerIdOrderByStartedAtDesc(server.getId())
                .orElseThrow(() -> new ApiNotFoundException("No captures found for server: " + serverCode));

        return buildOverview(customer, server, capture);
    }

    public ServerOverviewResponse getOverviewByCapture(String customerCode, String serverCode, Long captureId) {
        SsCustomer customer = resolveCustomer(customerCode);
        SsServer server = resolveServer(customer, serverCode);

        SsCaptureSession capture = captureSessionRepository
                .findByIdAndServerId(captureId, server.getId())
                .orElseThrow(() -> new ApiNotFoundException("Capture not found: " + captureId));

        return buildOverview(customer, server, capture);
    }

    private SsCustomer resolveCustomer(String customerCode) {
        return customerRepository.findByCode(customerCode)
                .orElseThrow(() -> new ApiNotFoundException("Customer not found: " + customerCode));
    }

    private SsServer resolveServer(SsCustomer customer, String serverCode) {
        return serverRepository.findByCustomerIdAndCode(customer.getId(), serverCode)
                .orElseThrow(() -> new ApiNotFoundException("Server not found for customer " +
                        customer.getCode() + ": " + serverCode));
    }

    private ServerOverviewResponse buildOverview(SsCustomer customer, SsServer server, SsCaptureSession capture) {
        // recent captures
        int limit = config.getRecentCapturesLimit();
        List<SsCaptureSession> recentEntities = captureSessionRepository
                .findByServerIdOrderByStartedAtDesc(server.getId(), PageRequest.of(0, limit));
        List<CaptureSummaryDto> recent = recentEntities.stream()
                .map(this::toCaptureSummary)
                .collect(Collectors.toList());

        CaptureSummaryDto captureDto = toCaptureSummary(capture);

        // specs
        List<SsServerSpec> specsEntities = serverSpecRepository.findByServerIdAndCaptureId(server.getId(), capture.getId());
        SpecsDto specs = buildSpecs(specsEntities, server);

        // volumes
        List<SsServerVolume> volumeEntities = serverVolumeRepository.findByServerIdAndCaptureId(server.getId(), capture.getId());
        List<VolumeDto> volumes = volumeEntities.stream()
                .map(this::toVolumeDto)
                .collect(Collectors.toList());

        List<VolumeDto> volumesImportant = volumes.stream()
                .filter(v -> config.getImportantMountPoints().contains(v.getMountPoint()))
                .collect(Collectors.toList());

        // packages
        List<SsPackageInventory> pkgEntities = packageInventoryRepository.findByServerIdAndCaptureId(server.getId(), capture.getId());
        List<PackageDto> packages = pkgEntities.stream()
                .map(this::toPackageDto)
                .collect(Collectors.toList());
        List<PackageDto> keyPackages = packages.stream()
                .filter(p -> p.getGroupTag() != null && p.getGroupTag().startsWith("key_"))
                .collect(Collectors.toList());

        // dependencies
        List<SsDependencyCheck> depEntities = dependencyCheckRepository.findByServerIdAndCaptureId(server.getId(), capture.getId());
        List<DependencyCheckDto> dependencies = depEntities.stream()
                .map(this::toDependencyDto)
                .collect(Collectors.toList());

        // db storage (now always tries; if fails, dbRunning=false)
        DbStorageInfoDto dbStorage = buildDbStorageInfo(server);

        CustomerDto customerDto = new CustomerDto(customer.getId(), customer.getCode(), customer.getName(), customer.getDescription());
        ServerDto serverDto = new ServerDto(server.getId(), server.getCode(), server.getHostname(),
                server.getIpAddressPrivate(), server.getIpAddressPublic());

        return new ServerOverviewResponse(
                customerDto,
                serverDto,
                captureDto,
                recent,
                specs,
                volumes,
                volumesImportant,
                packages,
                keyPackages,
                dependencies,
                dbStorage,
                config.getPageSizeOptions(),
                config.getRecentCapturesLimit()
        );
    }

    private CaptureSummaryDto toCaptureSummary(SsCaptureSession e) {
        String triggerType = safeLower(e.getTriggerType());
        String label;
        if ("manual".equals(triggerType)) {
            label = "Manual";
        } else if ("api".equals(triggerType)) {
            label = "Web";
        } else if ("schedule".equals(triggerType) || "agent".equals(triggerType)) {
            label = "Scheduled";
        } else {
            label = triggerType;
        }
        return new CaptureSummaryDto(
                e.getId(),
                e.getStatus(),
                e.getTriggerType(),
                label,
                e.getTriggeredBy(),
                e.getStartedAt(),
                e.getEndedAt()
        );
    }

    private SpecsDto buildSpecs(List<SsServerSpec> specsEntities, SsServer server) {
        Map<String, String> map = new HashMap<>();
        for (SsServerSpec s : specsEntities) {
            String fullKey = s.getNamespace() + "." + s.getKey();
            map.put(fullKey, s.getValue());
        }

        String hostname = map.getOrDefault("system.system.hostname", server.getHostname());
        String ipPrivate = map.getOrDefault("system.system.ip_address_private", server.getIpAddressPrivate());
        String hostnameIps = map.getOrDefault("system.system.hostname_ips", "");
        String publicIpsRaw = map.getOrDefault("system.system.ip_address_public", "");
        List<String> publicIps = new ArrayList<>();
        if (!publicIpsRaw.isBlank()) {
            for (String line : publicIpsRaw.split("\\r?\\n")) {
                String t = line.trim();
                if (!t.isEmpty() && !publicIps.contains(t)) {
                    publicIps.add(t);
                }
            }
        }

        SpecsDto.SystemSpecs systemSpecs = new SpecsDto.SystemSpecs(
                hostname,
                ipPrivate,
                hostnameIps,
                publicIps
        );

        SpecsDto.OsSpecs osSpecs = new SpecsDto.OsSpecs(
                map.getOrDefault("os.os.os_name", ""),
                map.getOrDefault("os.os.os_version", ""),
                map.getOrDefault("os.os.kernel", "")
        );

        Integer cores = null;
        String coresStr = map.get("cpu.cpu.cpu_cores");
        if (coresStr != null && !coresStr.isBlank()) {
            try {
                cores = Integer.parseInt(coresStr.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        SpecsDto.CpuSpecs cpuSpecs = new SpecsDto.CpuSpecs(cores);

        Long totalMb = parseLongOrNull(map.get("memory.memory.ram_mb_total"));
        Long usedMb = parseLongOrNull(map.get("memory.memory.ram_mb_used"));
        SpecsDto.MemorySpecs memorySpecs = new SpecsDto.MemorySpecs(totalMb, usedMb);

        SpecsDto.LoadSpecs loadSpecs = new SpecsDto.LoadSpecs(
                map.getOrDefault("load.load.load_1", ""),
                map.getOrDefault("load.load.load_5", ""),
                map.getOrDefault("load.load.load_15", "")
        );

        Long uptimeSeconds = parseLongOrNull(map.get("uptime.uptime.uptime_seconds"));
        SpecsDto.UptimeSpecs uptimeSpecs = new SpecsDto.UptimeSpecs(uptimeSeconds);

        SpecsDto.ExtraSpecs extraSpecs = new SpecsDto.ExtraSpecs(
            map.getOrDefault("file_hosts.raw", ""),
            map.getOrDefault("cmd_ifconfig.raw", ""),
            map.getOrDefault("cmd_route.raw", "")
        );

        String ameyoRaw = map.getOrDefault("cmd_ameyo_status.raw", "");
        List<AmeyoStatusEntryDto> ameyoStatus = parseAmeyoStatus(ameyoRaw);

        return new SpecsDto(systemSpecs, osSpecs, cpuSpecs, memorySpecs, loadSpecs, uptimeSpecs, extraSpecs,
                ameyoRaw, ameyoStatus, map);
    }

    private List<AmeyoStatusEntryDto> parseAmeyoStatus(String raw) {
        List<AmeyoStatusEntryDto> list = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return list;
        }
        String[] lines = raw.split("\\r?\\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            String component = null;
            String status = "UNKNOWN";
            String details = trimmed;

            String[] parts = trimmed.split("\\s+");
            if (parts.length >= 3) {
                component = parts[0];
                // look for "is" token
                for (int i = 1; i < parts.length; i++) {
                    if ("is".equalsIgnoreCase(parts[i]) && i + 1 < parts.length) {
                        String st = parts[i + 1].toUpperCase(Locale.ROOT);
                        if (st.contains("RUNNING")) {
                            status = st.contains("NOT") ? "NOT_RUNNING" : "RUNNING";
                        } else {
                            status = st;
                        }
                        break;
                    }
                }
            }
            if (component == null) {
                component = "UNKNOWN";
            }
            list.add(new AmeyoStatusEntryDto(component, status, details));
        }
        return list;
    }

    private VolumeDto toVolumeDto(SsServerVolume v) {
        return new VolumeDto(
                v.getFilesystem(),
                v.getMountPoint(),
                v.getSizeKb() == null ? 0L : v.getSizeKb(),
                v.getUsedKb() == null ? 0L : v.getUsedKb(),
                v.getUsePercent() == null ? 0 : v.getUsePercent(),
                v.getCapturedAt()
        );
    }

    private PackageDto toPackageDto(SsPackageInventory p) {
        return new PackageDto(
                p.getName(),
                p.getPkgName(),
                p.getVersion(),
                p.getRelease(),
                p.getArch(),
                p.getGroupTag()
        );
    }

    private DependencyCheckDto toDependencyDto(SsDependencyCheck d) {
        return new DependencyCheckDto(
                d.getModule(),
                d.getName(),
                d.isRequired(),
                d.getRequiredPackageName(),
                d.getStatus(),
                d.getDetails()
        );
    }

    private DbStorageInfoDto buildDbStorageInfo(SsServer server) {
        // Always attempt to read DB storage using the current datasource.
        // If DB is down or inaccessible, return dbRunning=false with a message.
        try {
            String sql = "SELECT datname, pg_database_size(datname) AS size FROM pg_database";
            List<DbDatabaseSizeDto> dbs = jdbcTemplate.query(sql, (ResultSet rs, int rowNum) -> {
                String name = rs.getString("datname");
                long size = rs.getLong("size");
                return new DbDatabaseSizeDto(name, size, humanSize(size));
            });
            return new DbStorageInfoDto(true, "OK", dbs);
        } catch (Exception e) {
            return new DbStorageInfoDto(false, "DB not running or inaccessible: " + e.getMessage(), List.of());
        }
    }

    private String humanSize(long bytes) {
        double b = bytes;
        if (b < 1024) return bytes + " B";
        double kb = b / 1024.0;
        if (kb < 1024) return String.format(Locale.ROOT, "%.2f KB", kb);
        double mb = kb / 1024.0;
        if (mb < 1024) return String.format(Locale.ROOT, "%.2f MB", mb);
        double gb = mb / 1024.0;
        if (gb < 1024) return String.format(Locale.ROOT, "%.2f GB", gb);
        double tb = gb / 1024.0;
        return String.format(Locale.ROOT, "%.2f TB", tb);
    }

    private String safeLower(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }

    private Long parseLongOrNull(String v) {
        if (v == null || v.isBlank()) return null;
        try {
            return Long.parseLong(v.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
