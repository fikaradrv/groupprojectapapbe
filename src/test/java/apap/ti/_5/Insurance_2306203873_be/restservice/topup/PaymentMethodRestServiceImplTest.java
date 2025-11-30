package apap.ti._5.Insurance_2306203873_be.restservice.topup;

import apap.ti._5.Insurance_2306203873_be.model.topup.PaymentMethod;
import apap.ti._5.Insurance_2306203873_be.repository.topup.PaymentMethodRepository;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.CreatePaymentMethodRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.DeletePaymentMethodRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.UpdatePaymentMethodStatusRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.topup.PaymentMethodResponseDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class PaymentMethodRestServiceImplTest {

    @Mock
    private PaymentMethodRepository paymentMethodRepository;

    @InjectMocks
    private PaymentMethodRestServiceImpl service;

    // ========== CREATE PAYMENT METHOD ==========

    @Test
    void createPaymentMethod_whenValid_returnsResponseDTO() {
        CreatePaymentMethodRequestDTO requestDTO = new CreatePaymentMethodRequestDTO();
        requestDTO.setMethodName("Credit Card");
        requestDTO.setProvider("Visa");

        PaymentMethod savedMethod = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .methodName("Credit Card")
                .provider("Visa")
                .status("ACTIVE")
                .build();

        when(paymentMethodRepository.existsByMethodNameIgnoreCaseAndProviderIgnoreCaseAndDeletedAtIsNull(
                "Credit Card", "Visa"))
                .thenReturn(false);
        when(paymentMethodRepository.save(any(PaymentMethod.class)))
                .thenReturn(savedMethod);

        PaymentMethodResponseDTO result = service.createPaymentMethod(requestDTO);

        assertNotNull(result);
        assertEquals("Credit Card", result.getMethodName());
        assertEquals("Visa", result.getProvider());
        assertEquals("ACTIVE", result.getStatus());
        verify(paymentMethodRepository, times(1)).save(any(PaymentMethod.class));
    }

    @Test
    void createPaymentMethod_withExistingMethod_throwsIllegalArgumentException() {
        CreatePaymentMethodRequestDTO requestDTO = new CreatePaymentMethodRequestDTO();
        requestDTO.setMethodName("Credit Card");
        requestDTO.setProvider("Visa");

        when(paymentMethodRepository.existsByMethodNameIgnoreCaseAndProviderIgnoreCaseAndDeletedAtIsNull(
                "Credit Card", "Visa"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> {
            service.createPaymentMethod(requestDTO);
        });
    }

    @Test
    void createPaymentMethod_withWhitespace_trimmedCorrectly() {
        CreatePaymentMethodRequestDTO requestDTO = new CreatePaymentMethodRequestDTO();
        requestDTO.setMethodName("  Credit Card  ");
        requestDTO.setProvider("  Visa  ");

        PaymentMethod savedMethod = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .methodName("Credit Card")
                .provider("Visa")
                .status("ACTIVE")
                .build();

        when(paymentMethodRepository.existsByMethodNameIgnoreCaseAndProviderIgnoreCaseAndDeletedAtIsNull(
                "Credit Card", "Visa"))
                .thenReturn(false);
        when(paymentMethodRepository.save(any(PaymentMethod.class)))
                .thenReturn(savedMethod);

        PaymentMethodResponseDTO result = service.createPaymentMethod(requestDTO);

        assertNotNull(result);
        verify(paymentMethodRepository, times(1)).existsByMethodNameIgnoreCaseAndProviderIgnoreCaseAndDeletedAtIsNull(
                "Credit Card", "Visa");
    }

    // ========== UPDATE PAYMENT METHOD STATUS ==========

    @Test
    void updatePaymentMethodStatus_whenValid_returnsUpdatedResponseDTO() {
        UUID methodId = UUID.randomUUID();
        UpdatePaymentMethodStatusRequestDTO requestDTO = new UpdatePaymentMethodStatusRequestDTO();
        requestDTO.setPaymentMethodId(methodId);
        requestDTO.setStatus("INACTIVE");

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .id(methodId)
                .methodName("Credit Card")
                .provider("Visa")
                .status("ACTIVE")
                .build();

        PaymentMethod updatedMethod = PaymentMethod.builder()
                .id(methodId)
                .methodName("Credit Card")
                .provider("Visa")
                .status("INACTIVE")
                .build();

        when(paymentMethodRepository.findByIdAndDeletedAtIsNull(methodId))
                .thenReturn(Optional.of(paymentMethod));
        when(paymentMethodRepository.save(any(PaymentMethod.class)))
                .thenReturn(updatedMethod);

        PaymentMethodResponseDTO result = service.updatePaymentMethodStatus(requestDTO);

        assertNotNull(result);
        assertEquals("INACTIVE", result.getStatus());
        verify(paymentMethodRepository, times(1)).save(any(PaymentMethod.class));
    }

    @Test
    void updatePaymentMethodStatus_withSameStatus_returnsResponseWithoutSaving() {
        UUID methodId = UUID.randomUUID();
        UpdatePaymentMethodStatusRequestDTO requestDTO = new UpdatePaymentMethodStatusRequestDTO();
        requestDTO.setPaymentMethodId(methodId);
        requestDTO.setStatus("ACTIVE");

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .id(methodId)
                .methodName("Credit Card")
                .provider("Visa")
                .status("ACTIVE")
                .build();

        when(paymentMethodRepository.findByIdAndDeletedAtIsNull(methodId))
                .thenReturn(Optional.of(paymentMethod));

        PaymentMethodResponseDTO result = service.updatePaymentMethodStatus(requestDTO);

        assertNotNull(result);
        assertEquals("ACTIVE", result.getStatus());
        verify(paymentMethodRepository, never()).save(any(PaymentMethod.class));
    }

    @Test
    void updatePaymentMethodStatus_withMethodNotFound_throwsResponseStatusException() {
        UUID methodId = UUID.randomUUID();
        UpdatePaymentMethodStatusRequestDTO requestDTO = new UpdatePaymentMethodStatusRequestDTO();
        requestDTO.setPaymentMethodId(methodId);
        requestDTO.setStatus("INACTIVE");

        when(paymentMethodRepository.findByIdAndDeletedAtIsNull(methodId))
                .thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> {
            service.updatePaymentMethodStatus(requestDTO);
        });
    }

    @Test
    void updatePaymentMethodStatus_withInvalidStatus_throwsIllegalArgumentException() {
        UUID methodId = UUID.randomUUID();
        UpdatePaymentMethodStatusRequestDTO requestDTO = new UpdatePaymentMethodStatusRequestDTO();
        requestDTO.setPaymentMethodId(methodId);
        requestDTO.setStatus("INVALID");

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .id(methodId)
                .status("ACTIVE")
                .build();

        when(paymentMethodRepository.findByIdAndDeletedAtIsNull(methodId))
                .thenReturn(Optional.of(paymentMethod));

        assertThrows(IllegalArgumentException.class, () -> {
            service.updatePaymentMethodStatus(requestDTO);
        });
    }

    @Test
    void updatePaymentMethodStatus_withWhitespace_trimmedCorrectly() {
        UUID methodId = UUID.randomUUID();
        UpdatePaymentMethodStatusRequestDTO requestDTO = new UpdatePaymentMethodStatusRequestDTO();
        requestDTO.setPaymentMethodId(methodId);
        requestDTO.setStatus("  INACTIVE  ");

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .id(methodId)
                .status("ACTIVE")
                .build();

        PaymentMethod updatedMethod = PaymentMethod.builder()
                .id(methodId)
                .status("INACTIVE")
                .build();

        when(paymentMethodRepository.findByIdAndDeletedAtIsNull(methodId))
                .thenReturn(Optional.of(paymentMethod));
        when(paymentMethodRepository.save(any(PaymentMethod.class)))
                .thenReturn(updatedMethod);

        PaymentMethodResponseDTO result = service.updatePaymentMethodStatus(requestDTO);

        assertNotNull(result);
        assertEquals("INACTIVE", result.getStatus());
    }

    // ========== DELETE PAYMENT METHOD ==========

    @Test
    void deletePaymentMethod_whenFound_returnsResponseDTO() {
        UUID methodId = UUID.randomUUID();
        DeletePaymentMethodRequestDTO requestDTO = new DeletePaymentMethodRequestDTO();
        requestDTO.setPaymentMethodId(methodId);

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .id(methodId)
                .methodName("Credit Card")
                .provider("Visa")
                .status("ACTIVE")
                .build();

        when(paymentMethodRepository.findByIdAndDeletedAtIsNull(methodId))
                .thenReturn(Optional.of(paymentMethod));
        when(paymentMethodRepository.save(any(PaymentMethod.class)))
                .thenAnswer(inv -> {
                    PaymentMethod pm = inv.getArgument(0);
                    pm.setStatus("INACTIVE");
                    pm.setDeletedAt(LocalDateTime.now());
                    return pm;
                });

        PaymentMethodResponseDTO result = service.deletePaymentMethod(requestDTO);

        assertNotNull(result);
        assertEquals(methodId, result.getId());
        assertEquals("INACTIVE", result.getStatus());
        assertNotNull(result.getDeletedAt());
        verify(paymentMethodRepository, times(1)).save(any(PaymentMethod.class));
    }

    @Test
    void deletePaymentMethod_withMethodNotFound_throwsResponseStatusException() {
        UUID methodId = UUID.randomUUID();
        DeletePaymentMethodRequestDTO requestDTO = new DeletePaymentMethodRequestDTO();
        requestDTO.setPaymentMethodId(methodId);

        when(paymentMethodRepository.findByIdAndDeletedAtIsNull(methodId))
                .thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> {
            service.deletePaymentMethod(requestDTO);
        });
    }

    // ========== GET ALL PAYMENT METHODS ==========

    @Test
    void getAllPaymentMethods_whenCalled_returnsList() {
        PaymentMethod method1 = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .methodName("Credit Card")
                .status("ACTIVE")
                .build();
        PaymentMethod method2 = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .methodName("Bank Transfer")
                .status("ACTIVE")
                .build();

        when(paymentMethodRepository.findAllByDeletedAtIsNullOrderByCreatedAtDesc())
                .thenReturn(List.of(method1, method2));

        List<PaymentMethodResponseDTO> result = service.getAllPaymentMethods();

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void getAllPaymentMethods_withNullStatus_returnsAllMethods() {
        PaymentMethod method = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .build();

        when(paymentMethodRepository.findAllByDeletedAtIsNullOrderByCreatedAtDesc())
                .thenReturn(List.of(method));

        List<PaymentMethodResponseDTO> result = service.getAllPaymentMethods(null);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void getAllPaymentMethods_withBlankStatus_returnsAllMethods() {
        PaymentMethod method = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .build();

        when(paymentMethodRepository.findAllByDeletedAtIsNullOrderByCreatedAtDesc())
                .thenReturn(List.of(method));

        List<PaymentMethodResponseDTO> result = service.getAllPaymentMethods("   ");

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void getAllPaymentMethods_withActiveStatus_returnsActiveMethods() {
        PaymentMethod method = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .status("ACTIVE")
                .build();

        when(paymentMethodRepository.findAllByDeletedAtIsNullAndStatusIgnoreCaseOrderByCreatedAtDesc("ACTIVE"))
                .thenReturn(List.of(method));

        List<PaymentMethodResponseDTO> result = service.getAllPaymentMethods("ACTIVE");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("ACTIVE", result.get(0).getStatus());
    }

    @Test
    void getAllPaymentMethods_withInactiveStatus_returnsInactiveMethods() {
        PaymentMethod method = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .status("INACTIVE")
                .build();

        when(paymentMethodRepository.findAllByDeletedAtIsNullAndStatusIgnoreCaseOrderByCreatedAtDesc("INACTIVE"))
                .thenReturn(List.of(method));

        List<PaymentMethodResponseDTO> result = service.getAllPaymentMethods("INACTIVE");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("INACTIVE", result.get(0).getStatus());
    }

    @Test
    void getAllPaymentMethods_withInvalidStatus_throwsResponseStatusException() {
        assertThrows(ResponseStatusException.class, () -> {
            service.getAllPaymentMethods("INVALID");
        });
    }

    @Test
    void getAllPaymentMethods_withCaseInsensitiveStatus_worksCorrectly() {
        PaymentMethod method = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .status("ACTIVE")
                .build();

        when(paymentMethodRepository.findAllByDeletedAtIsNullAndStatusIgnoreCaseOrderByCreatedAtDesc("ACTIVE"))
                .thenReturn(List.of(method));

        List<PaymentMethodResponseDTO> result = service.getAllPaymentMethods("active");

        assertNotNull(result);
        assertEquals(1, result.size());
    }
}

