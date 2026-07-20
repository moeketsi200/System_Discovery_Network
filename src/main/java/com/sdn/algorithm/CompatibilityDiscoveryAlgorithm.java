package com.sdn.algorithm;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sdn.entity.Capability;
import com.sdn.entity.CompatibilityScore;
import com.sdn.entity.SystemProfile;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class CompatibilityDiscoveryAlgorithm {

    private final CapabilityMatcher capabilityMatcher;
    private final SecurityMatcher securityMatcher;
    private final SchemaMatcher schemaMatcher;
    private final ApiAnalyzer apiAnalyzer;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CompatibilityDiscoveryAlgorithm(CapabilityMatcher capabilityMatcher,
                                           SecurityMatcher securityMatcher,
                                           SchemaMatcher schemaMatcher,
                                           ApiAnalyzer apiAnalyzer) {
        this.capabilityMatcher = capabilityMatcher;
        this.securityMatcher = securityMatcher;
        this.schemaMatcher = schemaMatcher;
        this.apiAnalyzer = apiAnalyzer;
    }

    public CompatibilityScore calculate(SystemProfile source, SystemProfile target) {
        CompatibilityScore.CompatibilityScoreBuilder builder = CompatibilityScore.builder()
                .sourceSystem(source)
                .targetSystem(target)
                .calculatedAt(LocalDateTime.now());

        List<Capability> srcCaps = source.getCapabilities();
        List<Capability> tgtCaps = target.getCapabilities();

        if (srcCaps == null || srcCaps.isEmpty() || tgtCaps == null || tgtCaps.isEmpty()) {
            return builder
                    .overallScore(0.0)
                    .capabilityScore(0.0)
                    .apiScore(0.0)
                    .securityScore(0.0)
                    .schemaScore(0.0)
                    .compatibilityDetails("{\"error\":\"One or both systems do not have any registered capabilities.\"}")
                    .build();
        }

        double totalOverall = 0.0;
        double totalCapScore = 0.0;
        double totalApiScore = 0.0;
        double totalSecurityScore = 0.0;
        double totalSchemaScore = 0.0;

        ObjectNode detailsJson = objectMapper.createObjectNode();
        ArrayNode matchesArray = objectMapper.createArrayNode();

        // For each capability in the source system, find the best matching capability in the target system
        for (Capability srcCap : srcCaps) {
            double bestCapOverall = -1.0;
            double bestCapSub = 0.0;
            double bestApiSub = 0.0;
            double bestSecSub = 0.0;
            double bestSchSub = 0.0;
            Capability bestMatchTarget = null;

            for (Capability tgtCap : tgtCaps) {
                double capSub = capabilityMatcher.match(srcCap, tgtCap);
                double apiSub = apiAnalyzer.match(srcCap, tgtCap);
                double secSub = securityMatcher.match(srcCap, tgtCap);
                double schSub = schemaMatcher.match(srcCap, tgtCap);

                // Equal weighting (25% each) for overall capability-to-capability score
                double capOverall = (capSub + apiSub + secSub + schSub) / 4.0;

                if (capOverall > bestCapOverall) {
                    bestCapOverall = capOverall;
                    bestCapSub = capSub;
                    bestApiSub = apiSub;
                    bestSecSub = secSub;
                    bestSchSub = schSub;
                    bestMatchTarget = tgtCap;
                }
            }

            if (bestMatchTarget != null) {
                totalOverall += bestCapOverall;
                totalCapScore += bestCapSub;
                totalApiScore += bestApiSub;
                totalSecurityScore += bestSecSub;
                totalSchemaScore += bestSchSub;

                ObjectNode matchNode = objectMapper.createObjectNode();
                matchNode.put("sourceCapability", srcCap.getName());
                matchNode.put("matchedTargetCapability", bestMatchTarget.getName());
                matchNode.put("matchScore", bestCapOverall);
                
                ObjectNode subNode = objectMapper.createObjectNode();
                subNode.put("protocolAndFormatMatch", bestCapSub);
                subNode.put("apiRouteMatch", bestApiSub);
                subNode.put("securitySchemeMatch", bestSecSub);
                subNode.put("jsonSchemaMatch", bestSchSub);
                matchNode.set("breakdown", subNode);

                matchesArray.add(matchNode);
            }
        }

        int count = srcCaps.size();
        double overallAvg = totalOverall / count;
        double capAvg = totalCapScore / count;
        double apiAvg = totalApiScore / count;
        double secAvg = totalSecurityScore / count;
        double schAvg = totalSchemaScore / count;

        detailsJson.put("sourceSystem", source.getName());
        detailsJson.put("targetSystem", target.getName());
        detailsJson.put("overallAvgScore", overallAvg);
        detailsJson.set("capabilityMatches", matchesArray);

        String detailsStr = "{}";
        try {
            detailsStr = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(detailsJson);
        } catch (Exception e) {
            // fallback
        }

        return builder
                .overallScore(overallAvg)
                .capabilityScore(capAvg)
                .apiScore(apiAvg)
                .securityScore(secAvg)
                .schemaScore(schAvg)
                .compatibilityDetails(detailsStr)
                .build();
    }
}
