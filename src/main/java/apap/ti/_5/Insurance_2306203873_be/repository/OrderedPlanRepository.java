package apap.ti._5.Insurance_2306203873_be.repository;

import apap.ti._5.Insurance_2306203873_be.model.OrderedPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderedPlanRepository extends JpaRepository<OrderedPlan, String> {
    long count();
    long countByPolicyId(String policyId);
}

