package com.sdn.repository;

import com.sdn.entity.SystemProfile;
import com.sdn.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

@Repository
public interface SystemRepository extends JpaRepository<SystemProfile, Long> {
    Optional<SystemProfile> findByName(String name);
    List<SystemProfile> findByCategory(String category);
    List<SystemProfile> findByOwner(User owner);
    boolean existsByName(String name);

    @Query("SELECT COUNT(c) FROM Capability c")
    long countCapabilities();
}
