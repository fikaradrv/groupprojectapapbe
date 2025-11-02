package apap.ti._5.Insurance_2306203873_be.repository;

import apap.ti._5.Insurance_2306203873_be.model.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, String> {
    List<Claim> findAll();
    Optional<Claim> findById(String id);
    long count();
    long countByOrderedPlan_Id(String orderedPlanId);
    boolean existsByOrderedPlan_IdAndStatus(String orderedPlanId, String status);
    List<Claim> findByStatus(String status);
    List<Claim> findByOrderedPlan_InsurancePlan_Id(String insurancePlanId);
    List<Claim> findByStatusAndOrderedPlan_InsurancePlan_Id(String status, String insurancePlanId);
    long countByOrderedPlan_IdAndStatus(String orderedPlanId, String status);
}

