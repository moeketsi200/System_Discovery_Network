package com.sdn.algorithm;

import com.sdn.entity.Capability;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SecurityMatcherTest {

    private SecurityMatcher matcher;

    @BeforeEach
    public void setUp() {
        matcher = new SecurityMatcher();
    }

    @Test
    public void testSameSecurity() {
        Capability c1 = Capability.builder().securityType("JWT").build();
        Capability c2 = Capability.builder().securityType("JWT").build();
        assertEquals(100.0, matcher.match(c1, c2));
    }

    @Test
    public void testTokenExchangeSecurity() {
        Capability c1 = Capability.builder().securityType("JWT").build();
        Capability c2 = Capability.builder().securityType("OAUTH2").build();
        assertEquals(75.0, matcher.match(c1, c2));
    }

    @Test
    public void testSecurityGap() {
        Capability c1 = Capability.builder().securityType("NONE").build();
        Capability c2 = Capability.builder().securityType("JWT").build();
        assertEquals(20.0, matcher.match(c1, c2));
    }
}
