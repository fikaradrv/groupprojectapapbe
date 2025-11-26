package apap.ti._5.Insurance_2306203873_be.repository.topup;

import apap.ti._5.Insurance_2306203873_be.model.topup.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;
import java.util.UUID;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, UUID> {
    boolean existsByMethodNameIgnoreCaseAndProviderIgnoreCaseAndDeletedAtIsNull(String methodName, String provider);
    Optional<PaymentMethod> findByIdAndDeletedAtIsNull(UUID id);
    List<PaymentMethod> findAllByDeletedAtIsNullOrderByCreatedAtDesc();
    List<PaymentMethod> findAllByDeletedAtIsNullAndStatusIgnoreCaseOrderByCreatedAtDesc(String status);
}

