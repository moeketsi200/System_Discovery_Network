package com.sdn.service;

import com.sdn.algorithm.CompatibilityDiscoveryAlgorithm;
import com.sdn.entity.CompatibilityScore;
import com.sdn.entity.SystemProfile;
import com.sdn.repository.CompatibilityRepository;
import com.sdn.repository.SystemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CompatibilityService {

    private final CompatibilityRepository compatibilityRepository;
    private final SystemRepository systemRepository;
    private final CompatibilityDiscoveryAlgorithm algorithm;

    public CompatibilityService(CompatibilityRepository compatibilityRepository,
                                SystemRepository systemRepository,
                                CompatibilityDiscoveryAlgorithm algorithm) {
        this.compatibilityRepository = compatibilityRepository;
        this.systemRepository = systemRepository;
        this.algorithm = algorithm;
    }

    @Transactional
    public CompatibilityScore calculateCompatibility(Long sourceId, Long targetId) {
        SystemProfile source = systemRepository.findById(sourceId)
                .orElseThrow(() -> new IllegalArgumentException("Source system not found with ID: " + sourceId));
        SystemProfile target = systemRepository.findById(targetId)
                .orElseThrow(() -> new IllegalArgumentException("Target system not found with ID: " + targetId));

        if (sourceId.equals(targetId)) {
            throw new IllegalArgumentException("Cannot calculate compatibility with itself.");
        }

        // Calculate
        CompatibilityScore newScore = algorithm.calculate(source, target);

        // Check if existing score exists and update
        return compatibilityRepository.findBySourceSystemAndTargetSystem(source, target)
                .map(existing -> {
                    existing.setOverallScore(newScore.getOverallScore());
                    existing.setCapabilityScore(newScore.getCapabilityScore());
                    existing.setApiScore(newScore.getApiScore());
                    existing.setSecurityScore(newScore.getSecurityScore());
                    existing.setSchemaScore(newScore.getSchemaScore());
                    existing.setCompatibilityDetails(newScore.getCompatibilityDetails());
                    existing.setCalculatedAt(LocalDateTime.now());
                    return compatibilityRepository.save(existing);
                })
                .orElseGet(() -> compatibilityRepository.save(newScore));
    }

    @Transactional
    public CompatibilityScore getOrCreateCompatibilityScore(SystemProfile source, SystemProfile target) {
        return compatibilityRepository.findBySourceSystemAndTargetSystem(source, target)
                .orElseGet(() -> {
                    CompatibilityScore score = algorithm.calculate(source, target);
                    return compatibilityRepository.save(score);
                });
    }

    public List<CompatibilityScore> getCompatibilityScoresForSystem(Long systemId) {
        SystemProfile system = systemRepository.findById(systemId)
                .orElseThrow(() -> new IllegalArgumentException("System not found with ID: " + systemId));
        return compatibilityRepository.findBySourceSystemOrTargetSystem(system, system);
    }
}
