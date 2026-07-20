package com.sdn.algorithm;

import com.sdn.entity.Capability;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ApiAnalyzerTest {

    private ApiAnalyzer analyzer;

    @BeforeEach
    public void setUp() {
        analyzer = new ApiAnalyzer();
    }

    @Test
    public void testExactRouteAndMethod() {
        Capability c1 = Capability.builder().requestMethod("GET").endpointPath("/api/v1/users").build();
        Capability c2 = Capability.builder().requestMethod("GET").endpointPath("/api/v1/users").build();
        assertEquals(100.0, analyzer.match(c1, c2), 0.01);
    }

    @Test
    public void testParameterizedPaths() {
        Capability c1 = Capability.builder().requestMethod("GET").endpointPath("/api/v1/users/123").build();
        Capability c2 = Capability.builder().requestMethod("GET").endpointPath("/api/v1/users/{id}").build();
        // Method: 1.0 * 40 = 40. Path: 0.9 * 60 = 54. Total = 94.
        assertEquals(94.0, analyzer.match(c1, c2), 0.01);
    }
}
