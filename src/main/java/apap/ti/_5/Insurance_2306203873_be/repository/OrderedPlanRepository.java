package apap.ti._5.Insurance_2306203873_be.repository;

import apap.ti._5.Insurance_2306203873_be.model.OrderedPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import java.time.LocalDate;


@Repository
public interface OrderedPlanRepository extends JpaRepository<OrderedPlan, String> {
    Optional<OrderedPlan> findById(String id);
    long count();
    long countByPolicyId(String policyId);
    List<OrderedPlan> findByPolicyId(String policyId);
    List<OrderedPlan> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    List<OrderedPlan> findByInsurancePlan_Id(String insurancePlanId);
    List<OrderedPlan> findByInsurancePlan_IdAndExpiredDateAfter(String insurancePlanId, LocalDate date);
    List<OrderedPlan> findByInsurancePlan_ProviderId(String providerId);
}

