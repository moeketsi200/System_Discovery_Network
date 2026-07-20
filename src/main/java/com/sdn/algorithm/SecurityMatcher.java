package com.sdn.algorithm;

import com.sdn.entity.Capability;
import org.springframework.stereotype.Component;

@Component
public class SecurityMatcher {

    public double match(Capability source, Capability target) {
        if (source == null || target == null) {
            return 0.0;
        }

        String secSource = source.getSecurityType();
        String secTarget = target.getSecurityType();

        if (secSource == null) secSource = "NONE";
        if (secTarget == null) secTarget = "NONE";

        secSource = secSource.trim().toUpperCase();
        secTarget = secTarget.trim().toUpperCase();

        if (secSource.equals(secTarget)) {
            return 100.0;
        }

        // Token-based matching (JWT <-> OAuth2)
        if ((secSource.equals("JWT") && secTarget.equals("OAUTH2")) || 
            (secSource.equals("OAUTH2") && secTarget.equals("JWT"))) {
            return 75.0; // compatible token patterns
        }

        // API Key to Token matching
        if ((secSource.equals("API_KEY") && (secTarget.equals("JWT") || secTarget.equals("OAUTH2"))) ||
            ((secSource.equals("JWT") || secSource.equals("OAUTH2")) && secTarget.equals("API_KEY"))) {
            return 50.0; // basic headers translation needed
        }

        // One side requires authentication and other is public
        if (secSource.equals("NONE") || secTarget.equals("NONE")) {
            return 20.0; // highly incompatible: requires implementation of auth headers
        }

        return 0.0;
    }
}
