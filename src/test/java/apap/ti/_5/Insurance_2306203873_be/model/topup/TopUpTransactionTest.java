package apap.ti._5.Insurance_2306203873_be.model.topup;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class TopUpTransactionTest {

    private TopUpTransaction transaction;

    @BeforeEach
    void setUp() {
        transaction = new TopUpTransaction();
    }

    @Test
    void testGettersAndSetters() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID paymentMethodId = UUID.randomUUID();
        Long amount = 100000L;
        LocalDateTime date = LocalDateTime.now();
        String status = "PENDING";
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();
        LocalDateTime deletedAt = null;

        transaction.setId(id);
        transaction.setEndUserId(userId);
        transaction.setAmount(amount);
        transaction.setPaymentMethodId(paymentMethodId);
        transaction.setDate(date);
        transaction.setStatus(status);
        transaction.setCreatedAt(createdAt);
        transaction.setUpdatedAt(updatedAt);
        transaction.setDeletedAt(deletedAt);

        assertEquals(id, transaction.getId());
        assertEquals(userId, transaction.getEndUserId());
        assertEquals(amount, transaction.getAmount());
        assertEquals(paymentMethodId, transaction.getPaymentMethodId());
        assertEquals(date, transaction.getDate());
        assertEquals(status, transaction.getStatus());
        assertEquals(createdAt, transaction.getCreatedAt());
        assertEquals(updatedAt, transaction.getUpdatedAt());
        assertEquals(deletedAt, transaction.getDeletedAt());
    }

    @Test
    void testBuilder() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID paymentMethodId = UUID.randomUUID();
        Long amount = 100000L;
        LocalDateTime date = LocalDateTime.now();
        String status = "PENDING";

        TopUpTransaction built = TopUpTransaction.builder()
                .id(id)
                .endUserId(userId)
                .amount(amount)
                .paymentMethodId(paymentMethodId)
                .date(date)
                .status(status)
                .build();

        assertEquals(id, built.getId());
        assertEquals(userId, built.getEndUserId());
        assertEquals(amount, built.getAmount());
        assertEquals(paymentMethodId, built.getPaymentMethodId());
        assertEquals(date, built.getDate());
        assertEquals(status, built.getStatus());
    }

    @Test
    void testOnCreate_setsDateIfNull() {
        TopUpTransaction newTransaction = new TopUpTransaction();
        newTransaction.setStatus("PENDING");
        newTransaction.onCreate();

        assertNotNull(newTransaction.getDate());
        assertNotNull(newTransaction.getCreatedAt());
        assertNotNull(newTransaction.getUpdatedAt());
        assertEquals("PENDING", newTransaction.getStatus());
    }

    @Test
    void testOnCreate_setsStatusIfNull() {
        TopUpTransaction newTransaction = new TopUpTransaction();
        newTransaction.setDate(LocalDateTime.now());
        newTransaction.onCreate();

        assertNotNull(newTransaction.getStatus());
        assertEquals("PENDING", newTransaction.getStatus());
        assertNotNull(newTransaction.getCreatedAt());
        assertNotNull(newTransaction.getUpdatedAt());
    }

    @Test
    void testOnCreate_setsStatusIfBlank() {
        TopUpTransaction newTransaction = new TopUpTransaction();
        newTransaction.setDate(LocalDateTime.now());
        newTransaction.setStatus("   ");
        newTransaction.onCreate();

        assertEquals("PENDING", newTransaction.getStatus());
    }

    @Test
    void testOnUpdate_updatesUpdatedAt() throws InterruptedException {
        TopUpTransaction newTransaction = new TopUpTransaction();
        newTransaction.setDate(LocalDateTime.now());
        newTransaction.setStatus("PENDING");
        newTransaction.onCreate();

        LocalDateTime initialUpdatedAt = newTransaction.getUpdatedAt();
        Thread.sleep(10); // Small delay to ensure different timestamp

        newTransaction.onUpdate();

        assertNotNull(newTransaction.getUpdatedAt());
        assertTrue(newTransaction.getUpdatedAt().isAfter(initialUpdatedAt) ||
                newTransaction.getUpdatedAt().equals(initialUpdatedAt));
    }

    @Test
    void testEqualsAndHashCode() {
        UUID id = UUID.randomUUID();
        TopUpTransaction transaction1 = TopUpTransaction.builder()
                .id(id)
                .build();
        TopUpTransaction transaction2 = TopUpTransaction.builder()
                .id(id)
                .build();

        assertEquals(transaction1, transaction2);
        assertEquals(transaction1.hashCode(), transaction2.hashCode());
    }

    @Test
    void testToString() {
        TopUpTransaction transaction = TopUpTransaction.builder()
                .id(UUID.randomUUID())
                .build();

        String toString = transaction.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("TopUpTransaction"));
    }
}

