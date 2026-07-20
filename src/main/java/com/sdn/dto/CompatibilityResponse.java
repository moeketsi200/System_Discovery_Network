package com.sdn.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompatibilityResponse {
    private String sourceSystemName;
    private String targetSystemName;
    private Double overallScore;
    private Double capabilityScore;
    private Double apiScore;
    private Double securityScore;
    private Double schemaScore;
    private String compatibilityDetails;
    private LocalDateTime calculatedAt;
}
