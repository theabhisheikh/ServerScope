package com.serverscope.agent.capture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FullCaptureService {

    private static final Logger log = LoggerFactory.getLogger(FullCaptureService.class);

    private final JdbcTemplate jdbcTemplate;
    private final CommandRunner commandRunner;

    public FullCaptureService(JdbcTemplate jdbcTemplate, CommandRunner commandRunner) {
        this.jdbcTemplate = jdbcTemplate;
        this.commandRunner = commandRunner;
    }

    public boolean runFullCapture(String customerCodeArg, String serverCodeArg, String triggerType, String triggeredBy) {
        // Env configuration for naming
        String customerCodeEnv = System.getenv("SERVERSCOPE_CUSTOMER_CODE");
        String customerNameEnv = System.getenv("SERVERSCOPE_CUSTOMER_NAME");
        String serverCodeEnv = System.getenv("SERVERSCOPE_SERVER_CODE");
        String serverNameEnv = System.getenv("SERVERSCOPE_SERVER_NAME");

        // Choose codes: CLI > env > defaults
        String effectiveCustomerCode =
                !isBlank(customerCodeArg) ? customerCodeArg :
                (!isBlank(customerCodeEnv) ? customerCodeEnv : "default");

        String effectiveServerCode =
                !isBlank(serverCodeArg) ? serverCodeArg :
                (!isBlank(serverCodeEnv) ? serverCodeEnv : "main");

        String effectiveTriggerType = isBlank(triggerType) ? "api" : triggerType;
        String effectiveTriggeredBy = isBlank(triggeredBy) ? "serverscope-agent" : triggeredBy;

        String effectiveCustomerName =
                !isBlank(customerNameEnv) ? customerNameEnv : effectiveCustomerCode;

        // serverName can be null here; ensureServer will derive hostname when null/blank
        String effectiveServerName =
                !isBlank(serverNameEnv) ? serverNameEnv : null;

        try {
            long customerId = ensureCustomer(effectiveCustomerCode, effectiveCustomerName);
            long serverId = ensureServer(customerId, effectiveServerCode, effectiveServerName);

            String ipPrivate = detectPrimaryIp();

            long captureId = insertCaptureSession(customerId, serverId, ipPrivate,
                    "running", effectiveTriggerType, effectiveTriggeredBy, null);

            try {
                collectSystemSpecs(serverId, captureId, ipPrivate);
                collectVolumes(customerId, serverId, captureId, ipPrivate);
                collectPackages(customerId, serverId, captureId, ipPrivate);
                collectDependencies(customerId, serverId, captureId, ipPrivate);
                collectAmeyoStatus(serverId, captureId, ipPrivate);

                markCapture(captureId, "success", null);
                log.info("Full capture completed successfully (capture_id={})", captureId);
                return true;
            } catch (Exception e) {
                log.error("Capture failed for capture_id={}: {}", captureId, e.getMessage(), e);
                markCapture(captureId, "failed", e.getMessage());
                return false;
            }
        } catch (Exception e) {
            log.error("Failed to start capture: {}", e.getMessage(), e);
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Customer / server helpers
    // -------------------------------------------------------------------------

    private long ensureCustomer(String customerCode, String customerName) {
        List<Map<String, Object>> rows =
                jdbcTemplate.queryForList("SELECT id, name FROM ss_customer WHERE code = ?", customerCode);

        if (!rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            long id = ((Number) r.get("id")).longValue();
            String existingName = (String) r.get("name");
            if (!isBlank(customerName) && !customerName.equals(existingName)) {
                log.info("Updating customer name for code={} from '{}' to '{}'", customerCode, existingName, customerName);
                jdbcTemplate.update("UPDATE ss_customer SET name = ?, updated_at = NOW() WHERE id = ?",
                        customerName, id);
            }
            return id;
        }

        String nameToUse = !isBlank(customerName) ? customerName : customerCode;
        log.info("Creating customer with code={} name={}", customerCode, nameToUse);
        String sql = "INSERT INTO ss_customer (ip_address_private, ip_address_public, code, name, description, created_at, updated_at) " +
                     "VALUES (NULL, NULL, ?, ?, NULL, NOW(), NOW()) RETURNING id";
        return jdbcTemplate.queryForObject(sql, Long.class, customerCode, nameToUse);
    }

    private long ensureServer(long customerId, String serverCode, String serverName) throws Exception {
        List<Map<String, Object>> rows =
                jdbcTemplate.queryForList("SELECT id, hostname FROM ss_server WHERE customer_id = ? AND code = ?",
                        customerId, serverCode);

        if (!rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            long id = ((Number) r.get("id")).longValue();
            String existingHostname = (String) r.get("hostname");
            if (!isBlank(serverName) && !serverName.equals(existingHostname)) {
                log.info("Updating server hostname for customer_id={}, code={} from '{}' to '{}'",
                        customerId, serverCode, existingHostname, serverName);
                jdbcTemplate.update("UPDATE ss_server SET hostname = ?, updated_at = NOW() WHERE id = ?",
                        serverName, id);
            }
            return id;
        }

        String hostname = !isBlank(serverName)
                ? serverName
                : runSimpleCommand(List.of("hostname"), "unknown-host");
        String ipPrivate = detectPrimaryIp();

        log.info("Creating server for customer_id={} code={} hostname={}", customerId, serverCode, hostname);

        String sql = "INSERT INTO ss_server (customer_id, code, hostname, ip_address_private, ip_address_public, environment, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, NULL, NULL, NOW(), NOW()) RETURNING id";
        return jdbcTemplate.queryForObject(sql, Long.class, customerId, serverCode, hostname, ipPrivate);
    }

    private String detectPrimaryIp() throws Exception {
        String out = runSimpleCommand(List.of("hostname", "-I"), null);
        if (out == null || out.isBlank()) {
            return "127.0.0.1";
        }
        String[] parts = out.trim().split("\\s+");
        return parts.length > 0 ? parts[0] : "127.0.0.1";
    }

    private long insertCaptureSession(long customerId,
                                      long serverId,
                                      String ipPrivate,
                                      String status,
                                      String triggerType,
                                      String triggeredBy,
                                      String errorMessage) {
        String sql = "INSERT INTO ss_capture_session (" +
                     "customer_id, server_id, ip_address_private, status, trigger_type, triggered_by, started_at, ended_at, error_message" +
                     ") VALUES (?, ?, ?, ?, ?, ?, NOW(), NULL, ?) RETURNING id";
        return jdbcTemplate.queryForObject(sql, Long.class,
                customerId, serverId, ipPrivate, status, triggerType, triggeredBy, errorMessage);
    }

    private void markCapture(long captureId, String status, String errorMessage) {
        String sql = "UPDATE ss_capture_session SET status = ?, ended_at = NOW(), error_message = ? WHERE id = ?";
        jdbcTemplate.update(sql, status, errorMessage, captureId);
    }

    // -------------------------------------------------------------------------
    // Collection routines
    // -------------------------------------------------------------------------

    private void collectSystemSpecs(long serverId, long captureId, String ipPrivate) throws Exception {
        log.info("Collecting system specs for server_id={} capture_id={}", serverId, captureId);

        String hostname = runSimpleCommand(List.of("hostname"), "unknown");
        String hostnameIps = runSimpleCommand(List.of("hostname", "-I"), "");
        String osRelease = readFileSafe("/etc/os-release");
        String kernel = runSimpleCommand(List.of("uname", "-r"), "");
        String meminfo = readFileSafe("/proc/meminfo");
        String loadavg = readFileSafe("/proc/loadavg");
        String uptime = readFileSafe("/proc/uptime");

        // CPU cores
        String cpuCoresStr = runSimpleCommand(List.of("nproc"), "0");

        // Extra system/network files/commands
        String etcHosts = readFileSafe("/etc/hosts");
        String ifconfigOut = runCmdOrError(List.of("ifconfig", "-a"));
        String routeOut = runCmdOrError(List.of("route", "-n"));

        // Public IPs via curl ifconfig.me 20 times at 0.5s
        List<String> publicIps = collectPublicIps();

        insertSpec(serverId, captureId, ipPrivate, "system", "system.hostname", hostname);
        insertSpec(serverId, captureId, ipPrivate, "system", "system.ip_address_private", ipPrivate);
        insertSpec(serverId, captureId, ipPrivate, "system", "system.hostname_ips", hostnameIps);
        if (!publicIps.isEmpty()) {
            insertSpec(serverId, captureId, ipPrivate, "system", "system.ip_address_public",
                    String.join("\n", publicIps));
        }

        Map<String, String> osInfo = parseOsRelease(osRelease);
        insertSpec(serverId, captureId, ipPrivate, "os", "os.os_name", osInfo.getOrDefault("NAME", ""));
        insertSpec(serverId, captureId, ipPrivate, "os", "os.os_version", osInfo.getOrDefault("VERSION", ""));
        insertSpec(serverId, captureId, ipPrivate, "os", "os.kernel", kernel);

        Map<String, String> mem = parseMeminfo(meminfo);
        insertSpec(serverId, captureId, ipPrivate, "memory", "memory.ram_mb_total", mem.getOrDefault("ram_mb_total", ""));
        insertSpec(serverId, captureId, ipPrivate, "memory", "memory.ram_mb_used", mem.getOrDefault("ram_mb_used", ""));

        Map<String, String> load = parseLoadavg(loadavg);
        insertSpec(serverId, captureId, ipPrivate, "load", "load.load_1", load.getOrDefault("load_1", ""));
        insertSpec(serverId, captureId, ipPrivate, "load", "load.load_5", load.getOrDefault("load_5", ""));
        insertSpec(serverId, captureId, ipPrivate, "load", "load.load_15", load.getOrDefault("load_15", ""));

        String uptimeSeconds = parseUptimeSeconds(uptime);
        insertSpec(serverId, captureId, ipPrivate, "uptime", "uptime.uptime_seconds", uptimeSeconds);

        insertSpec(serverId, captureId, ipPrivate, "cpu", "cpu.cpu_cores", cpuCoresStr);

        insertSpec(serverId, captureId, ipPrivate, "file_hosts", "raw", etcHosts);
        insertSpec(serverId, captureId, ipPrivate, "cmd_ifconfig", "raw", ifconfigOut);
        insertSpec(serverId, captureId, ipPrivate, "cmd_route", "raw", routeOut);
    }

    private void collectVolumes(long customerId, long serverId, long captureId, String ipPrivate) throws Exception {
        log.info("Collecting volumes for server_id={} capture_id={}", serverId, captureId);
        CommandResult result = commandRunner.run(List.of("df", "-kP"));
        if (result.getExitCode() != 0) {
            log.warn("df -kP failed: {}", result.getStderr());
            return;
        }
        List<String> lines = Arrays.stream(result.getStdout().split("\\r?\\n"))
                .collect(Collectors.toList());
        if (lines.isEmpty()) {
            return;
        }
        // Skip header
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split("\\s+");
            if (parts.length < 6) continue;
            String filesystem = parts[0];
            long sizeKb = parseLongSafe(parts[1]);
            long usedKb = parseLongSafe(parts[2]);
            String usePctRaw = parts[4];
            int usePct = 0;
            if (usePctRaw.endsWith("%")) {
                usePct = (int) parseLongSafe(usePctRaw.substring(0, usePctRaw.length() - 1));
            }
            String mountPoint = parts[5];

            String sql = "INSERT INTO ss_server_volume (" +
                         "customer_id, server_id, ip_address_private, capture_id, filesystem, mount_point, size_kb, used_kb, use_percent, captured_at" +
                         ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";
            jdbcTemplate.update(sql, customerId, serverId, ipPrivate, captureId,
                    filesystem, mountPoint, sizeKb, usedKb, usePct);
        }
    }

    private void collectPackages(long customerId, long serverId, long captureId, String ipPrivate) throws Exception {
        log.info("Collecting package inventory for server_id={} capture_id={}", serverId, captureId);
        CommandResult result = commandRunner.run(List.of("rpm", "-qa"));
        if (result.getExitCode() != 0) {
            log.warn("rpm -qa failed: {}", result.getStderr());
            return;
        }
        String[] lines = result.getStdout().split("\\r?\\n");
        String keyPkgsVar = System.getenv("SERVERSCOPE_KEY_PACKAGES");
        List<String> keyTokens = new ArrayList<>();
        if (keyPkgsVar != null && !keyPkgsVar.isBlank()) {
            for (String t : keyPkgsVar.split(",")) {
                String v = t.trim().toLowerCase(Locale.ROOT);
                if (!v.isEmpty()) keyTokens.add(v);
            }
        }

        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty()) continue;
            PackageParts pp = parseRpmLine(line);

            String groupTag = null;
            if (!keyTokens.isEmpty()) {
                String lower = pp.pkgName.toLowerCase(Locale.ROOT);
                for (String token : keyTokens) {
                    if (lower.contains(token)) {
                        groupTag = "key_" + token;
                        break;
                    }
                }
            }

            String sql = "INSERT INTO ss_package_inventory (" +
                         "customer_id, server_id, capture_id, ip_address_private, " +
                         "name, pkg_name, version, release, arch, group_tag, raw_line, created_at" +
                         ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";
            jdbcTemplate.update(sql, customerId, serverId, captureId, ipPrivate,
                    pp.fullName, pp.pkgName, pp.version, pp.release, pp.arch, groupTag, line);
        }
    }

    /**
     * Collect dependencies:
     * - For each package in SERVERSCOPE_DEPENDENCY_PACKAGES
     * - Run: rpm -qR <package-name>
     * - Insert ONE ROW PER dependency line into ss_dependency_check.
     */
    private void collectDependencies(long customerId, long serverId, long captureId, String ipPrivate) throws Exception {
        log.info("Collecting dependencies for server_id={} capture_id={}", serverId, captureId);
        String depsVar = System.getenv("SERVERSCOPE_DEPENDENCY_PACKAGES");
        if (depsVar == null || depsVar.isBlank()) {
            return;
        }
        String[] pkgs = depsVar.split(",");
        for (String rawName : pkgs) {
            String pkgName = rawName.trim();
            if (pkgName.isEmpty()) continue;

            CommandResult result = commandRunner.run(List.of("rpm", "-qR", pkgName));
            if (result.getExitCode() != 0) {
                // Package itself missing – record a single row
                String sql = "INSERT INTO ss_dependency_check (" +
                             "customer_id, server_id, capture_id, ip_address_private, " +
                             "module, name, required, required_package_name, status, details, created_at" +
                             ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";
                jdbcTemplate.update(sql,
                        customerId, serverId, captureId, ipPrivate,
                        pkgName,
                        pkgName + " dependencies",
                        true,
                        pkgName,
                        "missing",
                        result.getStderr());
                continue;
            }

            String stdout = result.getStdout();
            if (stdout == null || stdout.isBlank()) {
                continue;
            }

            String[] lines = stdout.split("\\r?\\n");
            for (String rawLine : lines) {
                String dep = rawLine.trim();
                if (dep.isEmpty()) {
                    continue;
                }
                String sql = "INSERT INTO ss_dependency_check (" +
                             "customer_id, server_id, capture_id, ip_address_private, " +
                             "module, name, required, required_package_name, status, details, created_at" +
                             ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";
                jdbcTemplate.update(sql,
                        customerId, serverId, captureId, ipPrivate,
                        pkgName,          // module
                        dep,              // each dependency line
                        true,
                        pkgName,
                        "ok",             // we are just recording what rpm says this package requires
                        dep);
            }
        }
    }

    private void collectAmeyoStatus(long serverId, long captureId, String ipPrivate) throws Exception {
        log.info("Collecting ameyo status (if available) for server_id={} capture_id={}", serverId, captureId);
        try {
            CommandResult result = commandRunner.run(List.of("ameyoctl", "status"));
            String value;
            if (result.getExitCode() == 0) {
                value = result.getStdout();
            } else {
                value = "ERROR: " + result.getStderr();
            }
            insertSpec(serverId, captureId, ipPrivate, "cmd_ameyo_status", "raw", value);
        } catch (Exception e) {
            insertSpec(serverId, captureId, ipPrivate, "cmd_ameyo_status", "raw",
                    "ERROR: ameyoctl status failed: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void insertSpec(long serverId, long captureId, String ipPrivate,
                            String namespace, String key, String value) {
        String sql = "INSERT INTO ss_server_spec (" +
                     "server_id, capture_id, ip_address_private, namespace, key, value, created_at" +
                     ") VALUES (?, ?, ?, ?, ?, ?, NOW())";
        jdbcTemplate.update(sql, serverId, captureId, ipPrivate, namespace, key, value);
    }

    private String runSimpleCommand(List<String> cmd, String defaultValue) throws Exception {
        try {
            CommandResult result = commandRunner.run(cmd);
            if (result.getExitCode() != 0) {
                return defaultValue;
            }
            String out = result.getStdout();
            if (out == null) return defaultValue;
            return out.trim();
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private String runCmdOrError(List<String> cmd) {
        try {
            CommandResult result = commandRunner.run(cmd);
            if (result.getExitCode() == 0) {
                return result.getStdout();
            } else {
                return "ERROR: " + result.getStderr();
            }
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String readFileSafe(String path) {
        try {
            return Files.readString(Path.of(path));
        } catch (Exception e) {
            log.warn("Unable to read {}: {}", path, e.getMessage());
            return "";
        }
    }

    private Map<String, String> parseOsRelease(String content) {
        Map<String, String> map = new HashMap<>();
        for (String line : content.split("\\r?\\n")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
            int idx = trimmed.indexOf('=');
            if (idx <= 0) continue;
            String key = trimmed.substring(0, idx).trim();
            String val = trimmed.substring(idx + 1).trim();
            val = val.replaceAll("^\"|\"$", "");
            map.put(key, val);
        }
        return map;
    }

    private Map<String, String> parseMeminfo(String content) {
        Map<String, String> result = new HashMap<>();
        long totalKb = 0;
        long freeKb = 0;
        for (String line : content.split("\\r?\\n")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("MemTotal:")) {
                String[] parts = trimmed.split("\\s+");
                if (parts.length >= 2) totalKb = parseLongSafe(parts[1]);
            } else if (trimmed.startsWith("MemAvailable:")) {
                String[] parts = trimmed.split("\\s+");
                if (parts.length >= 2) freeKb = parseLongSafe(parts[1]);
            }
        }
        long usedKb = totalKb - freeKb;
        long totalMb = totalKb / 1024;
        long usedMb = usedKb / 1024;
        result.put("ram_mb_total", Long.toString(totalMb));
        result.put("ram_mb_used", Long.toString(usedMb));
        return result;
    }

    private Map<String, String> parseLoadavg(String content) {
        Map<String, String> map = new HashMap<>();
        String[] parts = content.trim().split("\\s+");
        if (parts.length >= 3) {
            map.put("load_1", parts[0]);
            map.put("load_5", parts[1]);
            map.put("load_15", parts[2]);
        }
        return map;
    }

    private String parseUptimeSeconds(String content) {
        String trimmed = content.trim();
        if (trimmed.isEmpty()) return "0";
        String[] parts = trimmed.split("\\s+");
        if (parts.length == 0) return "0";
        try {
            double seconds = Double.parseDouble(parts[0]);
            long s = (long) seconds;
            return Long.toString(s);
        } catch (NumberFormatException e) {
            return "0";
        }
    }

    private long parseLongSafe(String s) {
        try {
            return Long.parseLong(s);
        } catch (Exception e) {
            return 0L;
        }
    }

    private List<String> collectPublicIps() {
        List<String> ips = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            try {
                CommandResult result = commandRunner.run(List.of("curl", "-s", "--max-time", "5", "ifconfig.me"));
                if (result.getExitCode() == 0) {
                    String ip = result.getStdout();
                    if (ip != null) {
                        String trimmed = ip.trim();
                        if (!trimmed.isEmpty() && !ips.contains(trimmed)) {
                            ips.add(trimmed);
                        }
                    }
                }
            } catch (Exception e) {
                log.debug("curl ifconfig.me failed: {}", e.getMessage());
            }
            try {
                Thread.sleep(500);
            } catch (InterruptedException ignored) {
            }
        }
        return ips;
    }

    private PackageParts parseRpmLine(String line) {
        String full = line;
        String arch = "";
        int lastDot = line.lastIndexOf('.');
        if (lastDot > 0) {
            arch = line.substring(lastDot + 1);
            line = line.substring(0, lastDot);
        }
        int lastDash = line.lastIndexOf('-');
        String release = "";
        String nameVersion = line;
        if (lastDash > 0) {
            release = line.substring(lastDash + 1);
            nameVersion = line.substring(0, lastDash);
        }
        int secondLastDash = nameVersion.lastIndexOf('-');
        String version = "";
        String pkgName = nameVersion;
        if (secondLastDash > 0) {
            version = nameVersion.substring(secondLastDash + 1);
            pkgName = nameVersion.substring(0, secondLastDash);
        }
        PackageParts pp = new PackageParts();
        pp.fullName = full;
        pp.pkgName = pkgName;
        pp.version = version;
        pp.release = release;
        pp.arch = arch;
        return pp;
    }

    private static class PackageParts {
        String fullName;
        String pkgName;
        String version;
        String release;
        String arch;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
