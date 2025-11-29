package apap.ti._5.Insurance_2306203873_be.repository;

import apap.ti._5.Insurance_2306203873_be.model.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface PolicyRepository extends JpaRepository<Policy, String> {
    List<Policy> findAll();
    long count();
    List<Policy> findByIdContainingIgnoreCase(String id);
    List<Policy> findByUserId(String userId);
}
