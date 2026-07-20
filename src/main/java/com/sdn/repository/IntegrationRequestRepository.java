package com.sdn.repository;

import com.sdn.entity.IntegrationRequest;
import com.sdn.entity.SystemProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface IntegrationRequestRepository extends JpaRepository<IntegrationRequest, Long> {
    List<IntegrationRequest> findBySourceSystemOrTargetSystem(SystemProfile source, SystemProfile target);
    List<IntegrationRequest> findByTargetSystemAndStatus(SystemProfile target, String status);
    Optional<IntegrationRequest> findBySourceSystemAndTargetSystem(SystemProfile source, SystemProfile target);
}
