package apap.ti._5.Insurance_2306203873_be.repository;

import apap.ti._5.Insurance_2306203873_be.model.InsurancePlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InsurancePlanRepository extends JpaRepository<InsurancePlan, String> {
    List<InsurancePlan> findAllByDeletedAtIsNull();

    Optional<InsurancePlan> findByIdAndDeletedAtIsNull(String id);
    long count();
    long countByDeletedAtIsNull();
    List<InsurancePlan> findByIdContainingIgnoreCaseAndDeletedAtIsNull(String id);
    List<InsurancePlan> findByProviderIdAndDeletedAtIsNull(String providerId);
}
