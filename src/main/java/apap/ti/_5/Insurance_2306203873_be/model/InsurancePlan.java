package apap.ti._5.Insurance_2306203873_be.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "insurance_plan")
public class InsurancePlan {
    @Id
    private String id;

    @NotNull
    @Column(name = "provider_id", nullable = false)
    private String providerId;

    @NotNull
    @Column(name = "plan_name", nullable = false)
    private String planName;

    @NotNull
    @Column(name = "price", nullable = false)
    private Integer price;

    @NotNull
    @Column(name = "coverage", nullable = false)
    private Integer coverage;

    @NotNull
    @Column(name = "coverage_details", nullable = false, columnDefinition = "TEXT")
    private String coverageDetails;

    @NotNull
    @ElementCollection(targetClass = ServiceEnum.class)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "insurance_plan_applicable_services", joinColumns = @JoinColumn(name = "insurance_plan_id"))
    @Column(name = "service")
    private List<ServiceEnum> applicableService;

    @NotNull
    @Column(name = "expired_by_days", nullable = false)
    private Integer expiredByDays;

    @OneToMany(mappedBy = "insurancePlan", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderedPlan> orderedPlans;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PrePersist
    protected void onCreate() {
        if (id == null || id.isEmpty()) {
            // ID akan di-generate di service layer sebelum save
            // karena entity tidak bisa inject repository
            // Format: "INS" + (count + 1)
        }
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
