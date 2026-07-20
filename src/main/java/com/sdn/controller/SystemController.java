package com.sdn.controller;

import com.sdn.dto.ApiResponse;
import com.sdn.dto.RegisterSystemRequest;
import com.sdn.entity.SystemProfile;
import com.sdn.service.SystemProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/systems")
public class SystemController {

    private final SystemProfileService systemProfileService;

    public SystemController(SystemProfileService systemProfileService) {
        this.systemProfileService = systemProfileService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SystemProfile>> registerSystem(@Valid @RequestBody RegisterSystemRequest request) {
        SystemProfile saved = systemProfileService.registerSystem(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("System profile registered successfully", saved));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SystemProfile>>> getAllSystems(
            @RequestParam(value = "category", required = false) String category) {
        
        List<SystemProfile> systems;
        if (category != null && !category.trim().isEmpty()) {
            systems = systemProfileService.getSystemsByCategory(category);
        } else {
            systems = systemProfileService.getAllSystems();
        }
        return ResponseEntity.ok(ApiResponse.success("Fetched systems successfully", systems));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SystemProfile>> getSystemById(@PathVariable("id") Long id) {
        SystemProfile system = systemProfileService.getSystemById(id);
        return ResponseEntity.ok(ApiResponse.success("Fetched system details", system));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSystem(@PathVariable("id") Long id) {
        systemProfileService.deleteSystem(id);
        return ResponseEntity.ok(ApiResponse.success("System profile deleted successfully"));
    }
}
