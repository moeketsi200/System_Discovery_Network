package com.sdn.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "integration_histories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IntegrationHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "source_system_id", nullable = false)
    private SystemProfile sourceSystem;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "target_system_id", nullable = false)
    private SystemProfile targetSystem;

    @Column(nullable = false)
    private String status; // "SUCCESS", "FAILURE", "DISCONNECTED"

    @Column(name = "response_time_ms")
    private Long responseTimeMs;

    @Lob
    @Column(name = "error_log", length = 2000)
    private String errorLog;

    @Column(name = "checked_at", nullable = false)
    private LocalDateTime checkedAt;

    @PrePersist
    protected void onCreate() {
        checkedAt = LocalDateTime.now();
    }
}
