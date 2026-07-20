package com.sdn.repository;

import com.sdn.entity.CompatibilityScore;
import com.sdn.entity.SystemProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CompatibilityRepository extends JpaRepository<CompatibilityScore, Long> {
    Optional<CompatibilityScore> findBySourceSystemAndTargetSystem(SystemProfile sourceSystem, SystemProfile targetSystem);
    List<CompatibilityScore> findBySourceSystem(SystemProfile sourceSystem);
    List<CompatibilityScore> findBySourceSystemOrTargetSystem(SystemProfile source, SystemProfile target);
    List<CompatibilityScore> findTop5BySourceSystemOrderByOverallScoreDesc(SystemProfile sourceSystem);
}
