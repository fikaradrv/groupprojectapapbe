package apap.ti._5.Insurance_2306203873_be.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "claim")
public class Claim {
    @Id
    private String id;

    @NotNull
    @Column(name = "status", nullable = false)
    private String status;

    @NotNull
    @Column(name = "proof", nullable = false)
    private String proof;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Column(name = "rejection_description")
    private String rejectionDescription;

    @Column(name = "rejection_timestamp")
    private LocalDateTime rejectionTimestamp;

    @Column(name = "accepted_note")
    private String acceptedNote;

    @Column(name = "accepted_timestamp")
    private LocalDateTime acceptedTimestamp;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "ordered_plan_id", referencedColumnName = "id", nullable = false)
    private OrderedPlan orderedPlan;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
