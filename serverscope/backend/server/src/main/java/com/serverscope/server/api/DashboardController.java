package com.serverscope.server.api;

import com.serverscope.server.api.dto.ServerOverviewResponse;
import com.serverscope.server.service.OverviewService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Dashboard summary endpoint.
 * Uses the same overview data but returns a lighter payload for the top cards.
 */
@RestController
public class DashboardController {

    private final OverviewService overviewService;

    public DashboardController(OverviewService overviewService) {
        this.overviewService = overviewService;
    }

    @GetMapping("/api/dashboard/summary")
    public Map<String, Object> summary(@RequestParam("customer_code") String customerCode,
                                       @RequestParam("server_code") String serverCode) {
        ServerOverviewResponse overview = overviewService.getOverviewLatest(customerCode, serverCode);

        int totalServersForCustomer = 1; // The UI will compute this from /api/servers list; we keep this minimal.

        return Map.of(
                "customer", overview.getCustomer(),
                "server", overview.getServer(),
                "capture", overview.getCapture(),
                "specs", overview.getSpecs(),
                "volumesImportant", overview.getVolumesImportant(),
                "keyPackages", overview.getKeyPackages(),
                "capturesRecent", overview.getCapturesRecent(),
                "dbStorage", overview.getDbStorage(),
                "config", Map.of(
                        "pageSizeOptions", overview.getPageSizeOptions(),
                        "recentCapturesLimit", overview.getRecentCapturesLimit()
                ),
                "totalServersForCustomer", totalServersForCustomer
        );
    }
}
