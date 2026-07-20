package com.sdn.controller;

import com.sdn.dto.ApiResponse;
import com.sdn.dto.CompatibilityResponse;
import com.sdn.entity.CompatibilityScore;
import com.sdn.service.CompatibilityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/compatibility")
public class CompatibilityController {

    private final CompatibilityService compatibilityService;

    public CompatibilityController(CompatibilityService compatibilityService) {
        this.compatibilityService = compatibilityService;
    }

    @PostMapping("/check")
    public ResponseEntity<ApiResponse<CompatibilityResponse>> checkCompatibility(
            @RequestParam("sourceId") Long sourceId,
            @RequestParam("targetId") Long targetId) {
        
        CompatibilityScore score = compatibilityService.calculateCompatibility(sourceId, targetId);
        CompatibilityResponse response = mapToResponse(score);
        return ResponseEntity.ok(ApiResponse.success("Compatibility check completed", response));
    }

    @GetMapping("/system/{systemId}")
    public ResponseEntity<ApiResponse<List<CompatibilityResponse>>> getScoresForSystem(@PathVariable("systemId") Long systemId) {
        List<CompatibilityScore> scores = compatibilityService.getCompatibilityScoresForSystem(systemId);
        List<CompatibilityResponse> responseList = scores.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Fetched system compatibility matrix", responseList));
    }

    private CompatibilityResponse mapToResponse(CompatibilityScore score) {
        return CompatibilityResponse.builder()
                .sourceSystemName(score.getSourceSystem().getName())
                .targetSystemName(score.getTargetSystem().getName())
                .overallScore(score.getOverallScore())
                .capabilityScore(score.getCapabilityScore())
                .apiScore(score.getApiScore())
                .securityScore(score.getSecurityScore())
                .schemaScore(score.getSchemaScore())
                .compatibilityDetails(score.getCompatibilityDetails())
                .calculatedAt(score.getCalculatedAt())
                .build();
    }
}
