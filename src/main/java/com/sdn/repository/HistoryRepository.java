package com.sdn.repository;

import com.sdn.entity.IntegrationHistory;
import com.sdn.entity.SystemProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HistoryRepository extends JpaRepository<IntegrationHistory, Long> {
    List<IntegrationHistory> findBySourceSystemOrTargetSystemOrderByCheckedAtDesc(SystemProfile source, SystemProfile target);
    List<IntegrationHistory> findAllByOrderByCheckedAtDesc();
}
