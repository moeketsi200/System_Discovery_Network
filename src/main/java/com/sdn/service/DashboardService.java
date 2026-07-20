package com.sdn.service;

import com.sdn.dto.DashboardStats;
import com.sdn.entity.CompatibilityScore;
import com.sdn.entity.SystemProfile;
import com.sdn.repository.CompatibilityRepository;
import com.sdn.repository.IntegrationRequestRepository;
import com.sdn.repository.SystemRepository;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final SystemRepository systemRepository;
    private final CompatibilityRepository compatibilityRepository;
    private final IntegrationRequestRepository integrationRequestRepository;

    public DashboardService(SystemRepository systemRepository,
                            CompatibilityRepository compatibilityRepository,
                            IntegrationRequestRepository integrationRequestRepository) {
        this.systemRepository = systemRepository;
        this.compatibilityRepository = compatibilityRepository;
        this.integrationRequestRepository = integrationRequestRepository;
    }

    public DashboardStats getDashboardStats() {
        long totalSystems = systemRepository.count();
        long totalCapabilities = systemRepository.countCapabilities();

        // System status breakdown
        Map<String, Long> statusBreakdown = systemRepository.findAll().stream()
                .collect(Collectors.groupingBy(SystemProfile::getStatus, Collectors.counting()));

        // Ensure default values are populated in the status breakdown map
        statusBreakdown.putIfAbsent("ACTIVE", 0L);
        statusBreakdown.putIfAbsent("INACTIVE", 0L);
        statusBreakdown.putIfAbsent("ERROR", 0L);

        // Average compatibility score
        double avgCompScore = compatibilityRepository.findAll().stream()
                .mapToDouble(CompatibilityScore::getOverallScore)
                .average()
                .orElse(0.0);

        // Round to 2 decimal places
        avgCompScore = Math.round(avgCompScore * 100.0) / 100.0;

        // Integration Requests count & breakdown
        long totalRequests = integrationRequestRepository.count();
        Map<String, Long> reqStatusBreakdown = integrationRequestRepository.findAll().stream()
                .collect(Collectors.groupingBy(req -> req.getStatus().toUpperCase(), Collectors.counting()));

        reqStatusBreakdown.putIfAbsent("PENDING", 0L);
        reqStatusBreakdown.putIfAbsent("APPROVED", 0L);
        reqStatusBreakdown.putIfAbsent("REJECTED", 0L);

        return DashboardStats.builder()
                .totalSystems(totalSystems)
                .totalCapabilities(totalCapabilities)
                .statusBreakdown(statusBreakdown)
                .averageCompatibilityScore(avgCompScore)
                .totalIntegrationRequests(totalRequests)
                .requestStatusBreakdown(reqStatusBreakdown)
                .build();
    }
}
