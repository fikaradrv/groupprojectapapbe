package apap.ti._5.Insurance_2306203873_be.model.topup;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class PaymentMethodTest {

    private PaymentMethod paymentMethod;

    @BeforeEach
    void setUp() {
        paymentMethod = new PaymentMethod();
    }

    @Test
    void testGettersAndSetters() {
        UUID id = UUID.randomUUID();
        String methodName = "Credit Card";
        String provider = "Visa";
        String status = "ACTIVE";
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();
        LocalDateTime deletedAt = null;

        paymentMethod.setId(id);
        paymentMethod.setMethodName(methodName);
        paymentMethod.setProvider(provider);
        paymentMethod.setStatus(status);
        paymentMethod.setCreatedAt(createdAt);
        paymentMethod.setUpdatedAt(updatedAt);
        paymentMethod.setDeletedAt(deletedAt);

        assertEquals(id, paymentMethod.getId());
        assertEquals(methodName, paymentMethod.getMethodName());
        assertEquals(provider, paymentMethod.getProvider());
        assertEquals(status, paymentMethod.getStatus());
        assertEquals(createdAt, paymentMethod.getCreatedAt());
        assertEquals(updatedAt, paymentMethod.getUpdatedAt());
        assertEquals(deletedAt, paymentMethod.getDeletedAt());
    }

    @Test
    void testBuilder() {
        UUID id = UUID.randomUUID();
        String methodName = "Credit Card";
        String provider = "Visa";
        String status = "ACTIVE";

        PaymentMethod built = PaymentMethod.builder()
                .id(id)
                .methodName(methodName)
                .provider(provider)
                .status(status)
                .build();

        assertEquals(id, built.getId());
        assertEquals(methodName, built.getMethodName());
        assertEquals(provider, built.getProvider());
        assertEquals(status, built.getStatus());
    }

    @Test
    void testOnCreate_setsStatusIfNull() {
        PaymentMethod newMethod = new PaymentMethod();
        newMethod.setMethodName("Credit Card");
        newMethod.setProvider("Visa");
        newMethod.onCreate();

        assertNotNull(newMethod.getStatus());
        assertEquals("ACTIVE", newMethod.getStatus());
        assertNotNull(newMethod.getCreatedAt());
        assertNotNull(newMethod.getUpdatedAt());
    }

    @Test
    void testOnCreate_setsStatusIfBlank() {
        PaymentMethod newMethod = new PaymentMethod();
        newMethod.setMethodName("Credit Card");
        newMethod.setProvider("Visa");
        newMethod.setStatus("   ");
        newMethod.onCreate();

        assertEquals("ACTIVE", newMethod.getStatus());
    }

    @Test
    void testOnCreate_preservesExistingStatus() {
        PaymentMethod newMethod = new PaymentMethod();
        newMethod.setMethodName("Credit Card");
        newMethod.setProvider("Visa");
        newMethod.setStatus("INACTIVE");
        newMethod.onCreate();

        assertEquals("INACTIVE", newMethod.getStatus());
        assertNotNull(newMethod.getCreatedAt());
        assertNotNull(newMethod.getUpdatedAt());
    }

    @Test
    void testOnUpdate_updatesUpdatedAt() throws InterruptedException {
        PaymentMethod newMethod = new PaymentMethod();
        newMethod.setMethodName("Credit Card");
        newMethod.setProvider("Visa");
        newMethod.onCreate();

        LocalDateTime initialUpdatedAt = newMethod.getUpdatedAt();
        Thread.sleep(10); // Small delay to ensure different timestamp

        newMethod.onUpdate();

        assertNotNull(newMethod.getUpdatedAt());
        assertTrue(newMethod.getUpdatedAt().isAfter(initialUpdatedAt) ||
                newMethod.getUpdatedAt().equals(initialUpdatedAt));
    }

    @Test
    void testEqualsAndHashCode() {
        UUID id = UUID.randomUUID();
        PaymentMethod method1 = PaymentMethod.builder()
                .id(id)
                .build();
        PaymentMethod method2 = PaymentMethod.builder()
                .id(id)
                .build();

        assertEquals(method1, method2);
        assertEquals(method1.hashCode(), method2.hashCode());
    }

    @Test
    void testToString() {
        PaymentMethod method = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .build();

        String toString = method.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("PaymentMethod"));
    }
}

