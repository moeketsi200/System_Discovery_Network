package com.sdn.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecommendationResponse {
    private Long sourceSystemId;
    private String sourceSystemName;
    private Long targetSystemId;
    private String targetSystemName;
    private Double compatibilityScore;
    private String integrationStatus; // READY_FOR_DIRECT_INTEGRATION, ADAPTER_REQUIRED, etc.
    private String rationale;
    private List<String> actionItems;
}
