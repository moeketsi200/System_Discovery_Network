package com.sdn.algorithm;

import com.sdn.entity.Capability;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CapabilityMatcherTest {

    private CapabilityMatcher matcher;

    @BeforeEach
    public void setUp() {
        matcher = new CapabilityMatcher();
    }

    @Test
    public void testExactMatch() {
        Capability source = Capability.builder()
                .protocol("HTTPS")
                .type("REST")
                .dataFormat("JSON")
                .build();

        Capability target = Capability.builder()
                .protocol("HTTPS")
                .type("REST")
                .dataFormat("JSON")
                .build();

        double score = matcher.match(source, target);
        assertEquals(100.0, score, 0.01);
    }

    @Test
    public void testSecureToUnsecureMatch() {
        Capability source = Capability.builder()
                .protocol("HTTPS")
                .type("REST")
                .dataFormat("JSON")
                .build();

        Capability target = Capability.builder()
                .protocol("HTTP")
                .type("REST")
                .dataFormat("JSON")
                .build();

        // Protocol mismatch slightly lowers score: 0.8 * 40 + 1.0 * 30 + 1.0 * 30 = 32 + 30 + 30 = 92
        double score = matcher.match(source, target);
        assertEquals(92.0, score, 0.01);
    }

    @Test
    public void testFormatMismatch() {
        Capability source = Capability.builder()
                .protocol("HTTP")
                .type("REST")
                .dataFormat("JSON")
                .build();

        Capability target = Capability.builder()
                .protocol("HTTP")
                .type("REST")
                .dataFormat("XML")
                .build();

        // Format is XML (0.6): 1.0 * 40 + 1.0 * 30 + 0.6 * 30 = 40 + 30 + 18 = 88
        double score = matcher.match(source, target);
        assertEquals(88.0, score, 0.01);
    }
}
