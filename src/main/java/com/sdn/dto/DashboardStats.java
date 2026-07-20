package com.sdn.dto;

import lombok.*;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStats {
    private long totalSystems;
    private long totalCapabilities;
    private Map<String, Long> statusBreakdown;
    private double averageCompatibilityScore;
    private long totalIntegrationRequests;
    private Map<String, Long> requestStatusBreakdown;
}
