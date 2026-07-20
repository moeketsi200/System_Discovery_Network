package com.sdn.service;

import com.sdn.dto.DiscoveryResponse;
import com.sdn.entity.CompatibilityScore;
import com.sdn.entity.DiscoveryLog;
import com.sdn.entity.SystemProfile;
import com.sdn.repository.DiscoveryRepository;
import com.sdn.repository.SystemRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DiscoveryService {

    private final SystemRepository systemRepository;
    private final DiscoveryRepository discoveryRepository;
    private final CompatibilityService compatibilityService;
    private final SimpMessagingTemplate messagingTemplate;

    public DiscoveryService(SystemRepository systemRepository,
                            DiscoveryRepository discoveryRepository,
                            CompatibilityService compatibilityService,
                            SimpMessagingTemplate messagingTemplate) {
        this.systemRepository = systemRepository;
        this.discoveryRepository = discoveryRepository;
        this.compatibilityService = compatibilityService;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public List<DiscoveryResponse> discover(Long querySystemId, String targetCategory) {
        SystemProfile querySystem = null;
        if (querySystemId != null) {
            querySystem = systemRepository.findById(querySystemId)
                    .orElseThrow(() -> new IllegalArgumentException("Querying system not found with ID: " + querySystemId));
        }

        // Fetch candidate systems in the target category
        List<SystemProfile> candidates = systemRepository.findByCategory(targetCategory);
        
        // Filter out the query system itself
        if (querySystem != null) {
            final Long qId = querySystemId;
            candidates = candidates.stream()
                    .filter(c -> !c.getId().equals(qId))
                    .collect(Collectors.toList());
        }

        List<DiscoveryResponse> results = new ArrayList<>();

        for (SystemProfile candidate : candidates) {
            double overallScore = 0.0;
            if (querySystem != null) {
                // Compute or retrieve compatibility score
                CompatibilityScore compScore = compatibilityService.getOrCreateCompatibilityScore(querySystem, candidate);
                overallScore = compScore.getOverallScore();
            }

            results.add(DiscoveryResponse.builder()
                    .systemId(candidate.getId())
                    .name(candidate.getName())
                    .description(candidate.getDescription())
                    .category(candidate.getCategory())
                    .version(candidate.getVersion())
                    .endpointUrl(candidate.getEndpointUrl())
                    .status(candidate.getStatus())
                    .compatibilityScore(querySystem != null ? overallScore : null)
                    .ownerName(candidate.getOwner().getUsername())
                    .build());
        }

        // Create Discovery Log
        DiscoveryLog log = DiscoveryLog.builder()
                .querySystem(querySystem)
                .targetCategory(targetCategory)
                .queryDetails("Query System ID: " + querySystemId + ", Target Category: " + targetCategory)
                .systemsFoundCount(results.size())
                .build();
        
        discoveryRepository.save(log);

        // Broadcast discovery event via Websockets
        try {
            messagingTemplate.convertAndSend("/topic/discovery", log);
        } catch (Exception e) {
            // Ignore socket broadcast errors in tests
        }

        return results;
    }

    public List<DiscoveryLog> getDiscoveryLogs() {
        return discoveryRepository.findAllByOrderByTimestampDesc();
    }
}
