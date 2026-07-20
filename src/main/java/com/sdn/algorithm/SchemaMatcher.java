package com.sdn.algorithm;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sdn.entity.Capability;
import org.springframework.stereotype.Component;
import java.util.Collections;
import java.util.Map;

@Component
public class SchemaMatcher {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public double match(Capability source, Capability target) {
        if (source == null || target == null) {
            return 0.0;
        }

        String s1 = source.getSchemaDefinition();
        String s2 = target.getSchemaDefinition();

        if ((s1 == null || s1.trim().isEmpty()) && (s2 == null || s2.trim().isEmpty())) {
            return 100.0;
        }

        if (s1 == null || s1.trim().isEmpty() || s2 == null || s2.trim().isEmpty()) {
            return 30.0; // one has schema, one doesn't
        }

        try {
            Map<String, Object> schema1 = objectMapper.readValue(s1, new TypeReference<>() {});
            Map<String, Object> schema2 = objectMapper.readValue(s2, new TypeReference<>() {});

            double inputMatch = compareSubSchema(schema1.get("input"), schema2.get("input"));
            double outputMatch = compareSubSchema(schema1.get("output"), schema2.get("output"));

            return (inputMatch + outputMatch) / 2.0;
        } catch (Exception e) {
            // If JSON parsing fails, check exact string match
            if (s1.trim().equalsIgnoreCase(s2.trim())) {
                return 100.0;
            }
            return 10.0;
        }
    }

    @SuppressWarnings("unchecked")
    private double compareSubSchema(Object sub1, Object sub2) {
        if (sub1 == null && sub2 == null) return 100.0;
        if (sub1 == null || sub2 == null) return 40.0; // partial mismatch

        if (!(sub1 instanceof Map) || !(sub2 instanceof Map)) {
            // Primitive comparison
            return sub1.toString().equalsIgnoreCase(sub2.toString()) ? 100.0 : 20.0;
        }

        Map<String, Object> map1 = (Map<String, Object>) sub1;
        Map<String, Object> map2 = (Map<String, Object>) sub2;

        if (map1.isEmpty() && map2.isEmpty()) return 100.0;
        if (map1.isEmpty() || map2.isEmpty()) return 30.0;

        int totalKeys = map1.size() + map2.size();
        int matchingKeys = 0;
        int matchingTypes = 0;

        for (Map.Entry<String, Object> entry : map1.entrySet()) {
            String key = entry.getKey();
            if (map2.containsKey(key)) {
                matchingKeys++;
                Object val1 = entry.getValue();
                Object val2 = map2.get(key);
                if (val1 != null && val2 != null && val1.toString().equalsIgnoreCase(val2.toString())) {
                    matchingTypes++;
                }
            }
        }

        double keyScore = ((double) matchingKeys * 2.0) / totalKeys; // 0.0 to 1.0
        double typeScore = matchingKeys > 0 ? (double) matchingTypes / matchingKeys : 0.0; // 0.0 to 1.0

        // 70% key presence, 30% type alignment
        return ((keyScore * 0.7) + (typeScore * 0.3)) * 100.0;
    }
}
