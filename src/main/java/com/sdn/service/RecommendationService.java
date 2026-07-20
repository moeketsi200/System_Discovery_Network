package com.sdn.service;

import com.sdn.algorithm.RecommendationEngine;
import com.sdn.dto.RecommendationResponse;
import com.sdn.entity.CompatibilityScore;
import com.sdn.entity.SystemProfile;
import com.sdn.repository.SystemRepository;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final CompatibilityService compatibilityService;
    private final SystemRepository systemRepository;
    private final RecommendationEngine recommendationEngine;

    public RecommendationService(CompatibilityService compatibilityService,
                                 SystemRepository systemRepository,
                                 RecommendationEngine recommendationEngine) {
        this.compatibilityService = compatibilityService;
        this.systemRepository = systemRepository;
        this.recommendationEngine = recommendationEngine;
    }

    public RecommendationResponse getRecommendation(Long sourceId, Long targetId) {
        CompatibilityScore score = compatibilityService.calculateCompatibility(sourceId, targetId);
        return recommendationEngine.generate(score);
    }

    public List<RecommendationResponse> getRecommendationsForSystem(Long sourceId) {
        SystemProfile source = systemRepository.findById(sourceId)
                .orElseThrow(() -> new IllegalArgumentException("System not found with ID: " + sourceId));

        List<SystemProfile> otherSystems = systemRepository.findAll().stream()
                .filter(s -> !s.getId().equals(sourceId))
                .collect(Collectors.toList());

        List<RecommendationResponse> recommendations = new ArrayList<>();

        for (SystemProfile target : otherSystems) {
            CompatibilityScore score = compatibilityService.getOrCreateCompatibilityScore(source, target);
            if (score.getOverallScore() >= 50.0) { // Only recommend if compatibility is at least 50%
                recommendations.add(recommendationEngine.generate(score));
            }
        }

        // Sort by compatibility score descending
        recommendations.sort((r1, r2) -> Double.compare(r2.getCompatibilityScore(), r1.getCompatibilityScore()));
        return recommendations;
    }
}
