package com.sdn.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "compatibility_scores", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"source_system_id", "target_system_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompatibilityScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "source_system_id", nullable = false)
    private SystemProfile sourceSystem;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "target_system_id", nullable = false)
    private SystemProfile targetSystem;

    @Column(name = "overall_score", nullable = false)
    private Double overallScore; // 0.0 to 100.0

    @Column(name = "capability_score", nullable = false)
    private Double capabilityScore;

    @Column(name = "api_score", nullable = false)
    private Double apiScore;

    @Column(name = "security_score", nullable = false)
    private Double securityScore;

    @Column(name = "schema_score", nullable = false)
    private Double schemaScore;

    @Lob
    @Column(name = "compatibility_details", length = 4000)
    private String compatibilityDetails; // JSON string explaining details

    @Column(name = "calculated_at", nullable = false)
    private LocalDateTime calculatedAt;

    @PrePersist
    protected void onCreate() {
        calculatedAt = LocalDateTime.now();
    }
}
