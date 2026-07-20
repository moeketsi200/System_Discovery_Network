package com.sdn.algorithm;

import com.sdn.dto.RecommendationResponse;
import com.sdn.entity.CompatibilityScore;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class RecommendationEngine {

    public RecommendationResponse generate(CompatibilityScore score) {
        if (score == null) {
            return null;
        }

        double val = score.getOverallScore();
        String status;
        String rationale;
        List<String> actionItems = new ArrayList<>();

        if (val >= 85.0) {
            status = "READY_FOR_DIRECT_INTEGRATION";
            rationale = "The systems display excellent compatibility across communication protocols, API schema layouts, and security settings.";
            actionItems.add("Configure network access rules to enable connectivity between " + 
                    score.getSourceSystem().getName() + " and " + score.getTargetSystem().getName() + ".");
            actionItems.add("Perform a smoke test using the provided endpoints.");
        } else if (val >= 60.0) {
            status = "ADAPTER_REQUIRED";
            rationale = "The systems are highly compatible but display slight deviations in protocol, path layout, or security models.";
            
            if (score.getSecurityScore() < 80.0) {
                actionItems.add("Establish a security credential bridge (e.g. mapping API Key to OAuth2 tokens).");
            }
            if (score.getSchemaScore() < 80.0) {
                actionItems.add("Implement lightweight data payload mapping/translation (e.g. JSON transformer).");
            }
            if (score.getApiScore() < 80.0) {
                actionItems.add("Map route endpoints (e.g. redirecting GET request paths or method verbs).");
            }
        } else if (val >= 40.0) {
            status = "MANUAL_REFACTORING_REQUIRED";
            rationale = "Significant architectural mismatches exist. Direct integration will require structural modifications or a heavy middleware/ESB layer.";
            
            if (score.getCapabilityScore() < 60.0) {
                actionItems.add("Standardize communication protocols. One system requires HTTPS/JSON, while the other uses SOAP/XML or binary.");
            }
            actionItems.add("Design a custom microservice adapter to manage custom routing, protocol parsing, and schema mapping.");
        } else {
            status = "INCOMPATIBLE";
            rationale = "The systems are fundamentally incompatible in their current designs. Integration is not advised without major redesigns.";
            actionItems.add("Redefine system capabilities to support standard RESTful protocols and JSON schemas.");
        }

        return RecommendationResponse.builder()
                .sourceSystemId(score.getSourceSystem().getId())
                .sourceSystemName(score.getSourceSystem().getName())
                .targetSystemId(score.getTargetSystem().getId())
                .targetSystemName(score.getTargetSystem().getName())
                .compatibilityScore(val)
                .integrationStatus(status)
                .rationale(rationale)
                .actionItems(actionItems)
                .build();
    }
}
