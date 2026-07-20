package com.sdn.algorithm;

import com.sdn.entity.Capability;
import org.springframework.stereotype.Component;

@Component
public class ApiAnalyzer {

    public double match(Capability source, Capability target) {
        if (source == null || target == null) {
            return 0.0;
        }

        double methodScore = calculateMethodMatch(source.getRequestMethod(), target.getRequestMethod());
        double pathScore = calculatePathMatch(source.getEndpointPath(), target.getEndpointPath());

        // Weighted: method (40%), path (60%)
        return (methodScore * 40.0) + (pathScore * 60.0);
    }

    private double calculateMethodMatch(String m1, String m2) {
        if (m1 == null || m2 == null) return 0.0;
        m1 = m1.trim().toUpperCase();
        m2 = m2.trim().toUpperCase();

        if (m1.equals(m2)) return 1.0;

        // GET and HEAD are read operations
        if ((m1.equals("GET") && m2.equals("HEAD")) || (m1.equals("HEAD") && m2.equals("GET"))) {
            return 0.7;
        }

        // POST and PUT can both create/update in certain contexts, but require logic shifts
        if ((m1.equals("POST") && m2.equals("PUT")) || (m1.equals("PUT") && m2.equals("POST"))) {
            return 0.5;
        }

        return 0.0;
    }

    private double calculatePathMatch(String p1, String p2) {
        if (p1 == null || p2 == null) return 0.0;
        p1 = p1.trim().toLowerCase();
        p2 = p2.trim().toLowerCase();

        if (p1.equals(p2)) return 1.0;

        // Check if one path is a parameter variation of another (e.g. /api/users/1 vs /api/users/{id})
        String pattern1 = p1.replaceAll("\\{[^}]+\\}", "[^/]+");
        String pattern2 = p2.replaceAll("\\{[^}]+\\}", "[^/]+");
        if (p1.matches(pattern2) || p2.matches(pattern1)) {
            return 0.9;
        }

        // Fuzzy prefix check
        String[] parts1 = p1.split("/");
        String[] parts2 = p2.split("/");
        int matchingParts = 0;
        int minLength = Math.min(parts1.length, parts2.length);

        if (minLength > 0) {
            for (int i = 0; i < minLength; i++) {
                if (parts1[i].equals(parts2[i])) {
                    matchingParts++;
                } else {
                    break; // break on first deviation (standard namespace paths)
                }
            }
            return (double) matchingParts / Math.max(parts1.length, parts2.length);
        }

        return 0.0;
    }
}
