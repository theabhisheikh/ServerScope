package com.serverscope.server.config;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class ServerScopeConfig {

    private final List<String> keyPackages;
    private final List<String> importantMountPoints;
    private final List<Integer> pageSizeOptions;
    private final int recentCapturesLimit;
    private final String mainServerCode;

    private final String uiUsername;
    private final String uiPassword;

    private final List<String> agentIps;

    public ServerScopeConfig() {
        this.keyPackages = parseCsv(System.getenv("SERVERSCOPE_KEY_PACKAGES"), "ameyo,acp,postgres,zabbix");
        this.importantMountPoints = parseCsv(System.getenv("SERVERSCOPE_IMPORTANT_MOUNT_POINTS"), "/,/var,/home,/opt");
        this.pageSizeOptions = parseIntCsv(System.getenv("SERVERSCOPE_PAGE_SIZE_OPTIONS"), "25,50,100");
        this.recentCapturesLimit = parseInt(System.getenv("SERVERSCOPE_RECENT_CAPTURES_LIMIT"), 10);
        this.mainServerCode = defaultString(System.getenv("SERVERSCOPE_SERVER_NAME"), "main");

        this.uiUsername = defaultString(System.getenv("SERVERSCOPE_UI_USERNAME"), "admin");
        this.uiPassword = defaultString(System.getenv("SERVERSCOPE_UI_PASSWORD"), "admin");

        this.agentIps = parseCsv(System.getenv("SERVERSCOPE_AGENT_IPS"), "");
    }

    private List<String> parseCsv(String value, String defaultValue) {
        String v = (value == null || value.isBlank()) ? defaultValue : value;
        String[] parts = v.split(",");
        List<String> list = new ArrayList<>();
        for (String p : parts) {
            String t = p.trim();
            if (!t.isEmpty()) {
                list.add(t);
            }
        }
        return list;
    }

    private List<Integer> parseIntCsv(String value, String defaultValue) {
        String v = (value == null || value.isBlank()) ? defaultValue : value;
        String[] parts = v.split(",");
        List<Integer> list = new ArrayList<>();
        for (String p : parts) {
            String t = p.trim();
            if (t.isEmpty()) continue;
            try {
                list.add(Integer.parseInt(t));
            } catch (NumberFormatException ignored) {
            }
        }
        if (list.isEmpty()) {
            list.addAll(Arrays.asList(25, 50, 100));
        }
        return list;
    }

    private int parseInt(String value, int defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private String defaultString(String value, String defaultValue) {
        return (value == null || value.isBlank()) ? defaultValue : value.trim();
    }

    public List<String> getKeyPackages() {
        return keyPackages;
    }

    public List<String> getImportantMountPoints() {
        return importantMountPoints;
    }

    public List<Integer> getPageSizeOptions() {
        return pageSizeOptions;
    }

    public int getRecentCapturesLimit() {
        return recentCapturesLimit;
    }

    public String getMainServerCode() {
        return mainServerCode;
    }

    public String getUiUsername() {
        return uiUsername;
    }

    public String getUiPassword() {
        return uiPassword;
    }

    public List<String> getAgentIps() {
        return agentIps;
    }
}
