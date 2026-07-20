package com.sdn.controller;

import com.sdn.dto.ApiResponse;
import com.sdn.dto.DiscoveryResponse;
import com.sdn.entity.DiscoveryLog;
import com.sdn.service.DiscoveryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/discovery")
public class DiscoveryController {

    private final DiscoveryService discoveryService;

    public DiscoveryController(DiscoveryService discoveryService) {
        this.discoveryService = discoveryService;
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<DiscoveryResponse>>> search(
            @RequestParam(value = "systemId", required = false) Long systemId,
            @RequestParam("category") String category) {
        
        List<DiscoveryResponse> results = discoveryService.discover(systemId, category);
        return ResponseEntity.ok(ApiResponse.success("Capability search completed successfully", results));
    }

    @GetMapping("/logs")
    public ResponseEntity<ApiResponse<List<DiscoveryLog>>> getLogs() {
        List<DiscoveryLog> logs = discoveryService.getDiscoveryLogs();
        return ResponseEntity.ok(ApiResponse.success("Fetched discovery query audit logs", logs));
    }
}
