package com.sdn.service;

import com.sdn.dto.RegisterSystemRequest;
import com.sdn.entity.Capability;
import com.sdn.entity.SystemProfile;
import com.sdn.entity.User;
import com.sdn.repository.SystemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SystemProfileService {

    private final SystemRepository systemRepository;
    private final AuthService authService;
    private final NotificationService notificationService;

    public SystemProfileService(SystemRepository systemRepository,
                                AuthService authService,
                                NotificationService notificationService) {
        this.systemRepository = systemRepository;
        this.authService = authService;
        this.notificationService = notificationService;
    }

    @Transactional
    public SystemProfile registerSystem(RegisterSystemRequest request) {
        User currentUser = authService.getCurrentUser();

        if (systemRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("A system with name '" + request.getName() + "' already exists.");
        }

        SystemProfile profile = SystemProfile.builder()
                .name(request.getName())
                .description(request.getDescription())
                .category(request.getCategory())
                .version(request.getVersion())
                .endpointUrl(request.getEndpointUrl())
                .status("ACTIVE")
                .owner(currentUser)
                .build();

        List<Capability> capabilities = request.getCapabilities().stream()
                .map(req -> Capability.builder()
                        .name(req.getName())
                        .type(req.getType())
                        .protocol(req.getProtocol())
                        .dataFormat(req.getDataFormat())
                        .endpointPath(req.getEndpointPath())
                        .requestMethod(req.getRequestMethod())
                        .schemaDefinition(req.getSchemaDefinition())
                        .securityType(req.getSecurityType())
                        .systemProfile(profile)
                        .build())
                .collect(Collectors.toList());

        profile.setCapabilities(capabilities);
        SystemProfile saved = systemRepository.save(profile);

        notificationService.createNotification(
                "System profile '" + saved.getName() + "' has been registered by " + currentUser.getUsername() + ".",
                "SYSTEM_REGISTERED"
        );

        return saved;
    }

    public List<SystemProfile> getAllSystems() {
        return systemRepository.findAll();
    }

    public SystemProfile getSystemById(Long id) {
        return systemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("System not found with ID: " + id));
    }

    public List<SystemProfile> getSystemsByCategory(String category) {
        return systemRepository.findByCategory(category);
    }

    @Transactional
    public void deleteSystem(Long id) {
        SystemProfile system = getSystemById(id);
        User currentUser = authService.getCurrentUser();

        // Only owners or admins can delete
        if (!system.getOwner().getId().equals(currentUser.getId()) && !currentUser.getRole().equals("ROLE_ADMIN")) {
            throw new SecurityException("You do not have permission to delete this system.");
        }

        systemRepository.delete(system);
        notificationService.createNotification(
                "System profile '" + system.getName() + "' has been removed.",
                "SYSTEM_STATUS_CHANGE"
        );
    }
}
