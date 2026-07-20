package com.sdn.algorithm;

import com.sdn.entity.Capability;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SchemaMatcherTest {

    private SchemaMatcher matcher;

    @BeforeEach
    public void setUp() {
        matcher = new SchemaMatcher();
    }

    @Test
    public void testEmptySchemas() {
        Capability c1 = Capability.builder().schemaDefinition("").build();
        Capability c2 = Capability.builder().schemaDefinition(null).build();
        assertEquals(100.0, matcher.match(c1, c2));
    }

    @Test
    public void testMatchedJsonSchema() {
        String s1 = "{\"input\":{\"amount\":\"number\",\"currency\":\"string\"},\"output\":{\"status\":\"string\"}}";
        String s2 = "{\"input\":{\"amount\":\"number\",\"currency\":\"string\"},\"output\":{\"status\":\"string\"}}";
        
        Capability c1 = Capability.builder().schemaDefinition(s1).build();
        Capability c2 = Capability.builder().schemaDefinition(s2).build();
        
        assertEquals(100.0, matcher.match(c1, c2), 0.01);
    }

    @Test
    public void testPartialMismatchJsonSchema() {
        // Source has amount (number) and currency (string)
        String s1 = "{\"input\":{\"amount\":\"number\",\"currency\":\"string\"}}";
        // Target has amount (number) and accountId (string)
        String s2 = "{\"input\":{\"amount\":\"number\",\"accountId\":\"string\"}}";
        
        Capability c1 = Capability.builder().schemaDefinition(s1).build();
        Capability c2 = Capability.builder().schemaDefinition(s2).build();
        
        double score = matcher.match(c1, c2);
        // Input matching: keyScore = 2 * 1 / (2 + 2) = 0.5. typeScore = 1.0. 
        // Input score = (0.5 * 0.7 + 1.0 * 0.3) * 100 = 65.0
        // Output matching: both null = 100.0.
        // Overall = (65 + 100) / 2 = 82.5
        assertEquals(82.5, score, 0.01);
    }
}
