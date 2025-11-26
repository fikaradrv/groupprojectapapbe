package apap.ti._5.Insurance_2306203873_be.repository.topup;

import apap.ti._5.Insurance_2306203873_be.model.topup.TopUpTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TopUpTransactionRepository extends JpaRepository<TopUpTransaction, UUID> {
    Optional<TopUpTransaction> findByIdAndDeletedAtIsNull(UUID id);
    List<TopUpTransaction> findAllByDeletedAtIsNull();
    List<TopUpTransaction> findAllByDeletedAtIsNullAndStatusIgnoreCase(String status);
    List<TopUpTransaction> findAllByEndUserIdAndDeletedAtIsNull(UUID endUserId);
    List<TopUpTransaction> findAllByEndUserIdAndDeletedAtIsNullAndStatusIgnoreCase(UUID endUserId, String status);
}

