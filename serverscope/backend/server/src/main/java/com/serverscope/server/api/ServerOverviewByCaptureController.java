package com.serverscope.server.api;

import com.serverscope.server.api.dto.ServerOverviewResponse;
import com.serverscope.server.service.OverviewService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ServerOverviewByCaptureController {

    private final OverviewService overviewService;

    public ServerOverviewByCaptureController(OverviewService overviewService) {
        this.overviewService = overviewService;
    }

    @GetMapping("/api/server/overview")
    public ServerOverviewResponse overview(@RequestParam("customer_code") String customerCode,
                                           @RequestParam("server_code") String serverCode) {
        return overviewService.getOverviewLatest(customerCode, serverCode);
    }

    @GetMapping("/api/server/overview/by-capture")
    public ServerOverviewResponse overviewByCapture(@RequestParam("customer_code") String customerCode,
                                                    @RequestParam("server_code") String serverCode,
                                                    @RequestParam("capture_id") Long captureId) {
        return overviewService.getOverviewByCapture(customerCode, serverCode, captureId);
    }
}
