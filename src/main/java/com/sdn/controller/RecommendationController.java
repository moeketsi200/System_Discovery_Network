package com.sdn.controller;

import com.sdn.dto.ApiResponse;
import com.sdn.dto.RecommendationResponse;
import com.sdn.service.RecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @PostMapping("/compare")
    public ResponseEntity<ApiResponse<RecommendationResponse>> getRecommendation(
            @RequestParam("sourceId") Long sourceId,
            @RequestParam("targetId") Long targetId) {
        
        RecommendationResponse recommendation = recommendationService.getRecommendation(sourceId, targetId);
        return ResponseEntity.ok(ApiResponse.success("Generated integration recommendation details", recommendation));
    }

    @GetMapping("/system/{systemId}")
    public ResponseEntity<ApiResponse<List<RecommendationResponse>>> getRecommendationsForSystem(@PathVariable("systemId") Long systemId) {
        List<RecommendationResponse> recommendations = recommendationService.getRecommendationsForSystem(systemId);
        return ResponseEntity.ok(ApiResponse.success("Fetched system integration recommendations list", recommendations));
    }
}
