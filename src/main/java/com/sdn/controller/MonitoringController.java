package com.sdn.controller;

import com.sdn.dto.ApiResponse;
import com.sdn.entity.IntegrationHistory;
import com.sdn.entity.SystemProfile;
import com.sdn.service.MonitoringService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/monitoring")
public class MonitoringController {

    private final MonitoringService monitoringService;

    public MonitoringController(MonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<IntegrationHistory>>> getHistory() {
        List<IntegrationHistory> history = monitoringService.getMonitoringHistory();
        return ResponseEntity.ok(ApiResponse.success("Fetched system health checking histories", history));
    }

    @PostMapping("/check/{systemId}")
    public ResponseEntity<ApiResponse<SystemProfile>> checkSystem(@PathVariable("systemId") Long systemId) {
        SystemProfile updated = monitoringService.triggerManualCheck(systemId);
        return ResponseEntity.ok(ApiResponse.success("Manual health check completed", updated));
    }
}
