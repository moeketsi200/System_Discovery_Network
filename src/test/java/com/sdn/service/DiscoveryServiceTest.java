package com.sdn.service;

import com.sdn.dto.DiscoveryResponse;
import com.sdn.entity.Capability;
import com.sdn.entity.CompatibilityScore;
import com.sdn.entity.SystemProfile;
import com.sdn.entity.User;
import com.sdn.repository.DiscoveryRepository;
import com.sdn.repository.SystemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class DiscoveryServiceTest {

    private DiscoveryService discoveryService;

    @Mock
    private SystemRepository systemRepository;

    @Mock
    private DiscoveryRepository discoveryRepository;

    @Mock
    private CompatibilityService compatibilityService;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        discoveryService = new DiscoveryService(
                systemRepository,
                discoveryRepository,
                compatibilityService,
                messagingTemplate
        );
    }

    @Test
    public void testDiscoverWithoutQuerySystem() {
        User owner = User.builder().username("testowner").build();
        SystemProfile candidate = SystemProfile.builder()
                .id(2L)
                .name("NotificationService")
                .category("Communication")
                .version("1.0.0")
                .endpointUrl("http://localhost:8082")
                .status("ACTIVE")
                .owner(owner)
                .build();

        when(systemRepository.findByCategory("Communication")).thenReturn(Collections.singletonList(candidate));

        List<DiscoveryResponse> responses = discoveryService.discover(null, "Communication");

        assertEquals(1, responses.size());
        DiscoveryResponse resp = responses.getFirst();
        assertEquals("NotificationService", resp.getName());
        assertNull(resp.getCompatibilityScore()); // No query system, so compatibility is null

        verify(discoveryRepository, times(1)).save(any());
    }
}
