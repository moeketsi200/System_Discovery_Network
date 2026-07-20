package com.sdn.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiscoveryResponse {
    private Long systemId;
    private String name;
    private String description;
    private String category;
    private String version;
    private String endpointUrl;
    private String status;
    private Double compatibilityScore;
    private String ownerName;
}
