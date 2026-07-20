package com.sdn.service;

import com.sdn.entity.IntegrationHistory;
import com.sdn.entity.SystemProfile;
import com.sdn.repository.HistoryRepository;
import com.sdn.repository.SystemRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MonitoringService {

    private final SystemRepository systemRepository;
    private final HistoryRepository historyRepository;
    private final NotificationService notificationService;
    private final SimpMessagingTemplate messagingTemplate;
    private final HttpClient httpClient;

    public MonitoringService(SystemRepository systemRepository,
                             HistoryRepository historyRepository,
                             NotificationService notificationService,
                             SimpMessagingTemplate messagingTemplate) {
        this.systemRepository = systemRepository;
        this.historyRepository = historyRepository;
        this.notificationService = notificationService;
        this.messagingTemplate = messagingTemplate;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
    }

    // Run health check every 60 seconds (delay start by 5s)
    @Scheduled(initialDelay = 5000, fixedRate = 60000)
    @Transactional
    public void scheduledHealthCheck() {
        List<SystemProfile> systems = systemRepository.findAll();
        for (SystemProfile system : systems) {
            checkSystemHealth(system);
        }
    }

    @Transactional
    public SystemProfile triggerManualCheck(Long id) {
        SystemProfile system = systemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("System not found with ID: " + id));
        checkSystemHealth(system);
        return system;
    }

    private void checkSystemHealth(SystemProfile system) {
        String originalStatus = system.getStatus();
        String targetUrl = system.getEndpointUrl();
        long start = System.currentTimeMillis();
        String currentStatus;
        String errorMsg = null;
        long duration = 0;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(targetUrl))
                    .timeout(Duration.ofSeconds(2))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            duration = System.currentTimeMillis() - start;

            if (response.statusCode() >= 200 && response.statusCode() < 400) {
                currentStatus = "ACTIVE";
            } else {
                currentStatus = "ERROR";
                errorMsg = "HTTP Status Code: " + response.statusCode();
            }
        } catch (Exception e) {
            duration = System.currentTimeMillis() - start;
            currentStatus = "ERROR";
            errorMsg = "Connection failed: " + e.getMessage();
        }

        // Update system profile status
        system.setStatus(currentStatus);
        systemRepository.save(system);

        // Record history
        IntegrationHistory history = IntegrationHistory.builder()
                .sourceSystem(system)
                .targetSystem(system) // self monitoring check representation
                .status(currentStatus.equals("ACTIVE") ? "SUCCESS" : "FAILURE")
                .responseTimeMs(duration)
                .errorLog(errorMsg)
                .build();
        historyRepository.save(history);

        // Notify and alert on state transition
        if (!currentStatus.equals(originalStatus)) {
            String alertMessage = "System '" + system.getName() + "' status transitioned from " + originalStatus + " to " + currentStatus + ".";
            notificationService.createNotification(alertMessage, "SYSTEM_STATUS_CHANGE");
        }

        // Broadcast health status via WebSocket to /topic/monitoring
        try {
            messagingTemplate.convertAndSend("/topic/monitoring", system);
        } catch (Exception e) {
            // Ignore socket broadcasting failures in test environments
        }
    }

    public List<IntegrationHistory> getMonitoringHistory() {
        return historyRepository.findAllByOrderByCheckedAtDesc();
    }
}
