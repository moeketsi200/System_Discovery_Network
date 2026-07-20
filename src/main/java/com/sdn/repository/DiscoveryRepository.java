package com.sdn.repository;

import com.sdn.entity.DiscoveryLog;
import com.sdn.entity.SystemProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DiscoveryRepository extends JpaRepository<DiscoveryLog, Long> {
    List<DiscoveryLog> findAllByOrderByTimestampDesc();
    List<DiscoveryLog> findByQuerySystem(SystemProfile querySystem);
}
