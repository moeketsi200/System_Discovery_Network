package com.sdn.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "discovery_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiscoveryLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "query_system_id")
    private SystemProfile querySystem; // Nullable if an external admin search is performed

    @Column(name = "target_category")
    private String targetCategory;

    @Column(name = "query_details", length = 1000)
    private String queryDetails;

    @Column(name = "systems_found_count")
    private Integer systemsFoundCount;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @PrePersist
    protected void onCreate() {
        timestamp = LocalDateTime.now();
    }
}
