package apap.ti._5.Insurance_2306203873_be.restservice.topup;

import apap.ti._5.Insurance_2306203873_be.model.topup.PaymentMethod;
import apap.ti._5.Insurance_2306203873_be.model.topup.TopUpTransaction;
import apap.ti._5.Insurance_2306203873_be.repository.topup.PaymentMethodRepository;
import apap.ti._5.Insurance_2306203873_be.repository.topup.TopUpTransactionRepository;
import apap.ti._5.Insurance_2306203873_be.restclient.ProfileServiceClient;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.CreateTopUpTransactionRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.DeleteTopUpTransactionRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.UpdateTopUpStatusRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.topup.TopUpTransactionResponseDTO;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class TopUpTransactionRestServiceImplTest {

    @Mock
    private TopUpTransactionRepository topUpTransactionRepository;

    @Mock
    private PaymentMethodRepository paymentMethodRepository;

    @Mock
    private ProfileServiceClient profileServiceClient;

    @InjectMocks
    private TopUpTransactionRestServiceImpl service;

    // ========== CREATE TOP-UP TRANSACTION ==========

    @Test
    void createTopUpTransaction_whenValid_returnsResponseDTO() {
        UUID userId = UUID.randomUUID();
        UUID paymentMethodId = UUID.randomUUID();

        CreateTopUpTransactionRequestDTO requestDTO = new CreateTopUpTransactionRequestDTO();
        requestDTO.setEndUserId(userId);
        requestDTO.setPaymentMethodId(paymentMethodId);
        requestDTO.setAmount(100000L);

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .id(paymentMethodId)
                .methodName("Credit Card")
                .status("ACTIVE")
                .build();

        TopUpTransaction savedTransaction = TopUpTransaction.builder()
                .id(UUID.randomUUID())
                .endUserId(userId)
                .amount(100000L)
                .paymentMethodId(paymentMethodId)
                .status("PENDING")
                .build();

        when(paymentMethodRepository.findByIdAndDeletedAtIsNull(paymentMethodId))
                .thenReturn(Optional.of(paymentMethod));
        when(topUpTransactionRepository.save(any(TopUpTransaction.class)))
                .thenReturn(savedTransaction);
        when(paymentMethodRepository.findById(paymentMethodId))
                .thenReturn(Optional.of(paymentMethod));

        TopUpTransactionResponseDTO result = service.createTopUpTransaction(requestDTO);

        assertNotNull(result);
        assertEquals(savedTransaction.getId(), result.getId());
        assertEquals(100000L, result.getAmount());
        verify(topUpTransactionRepository, times(1)).save(any(TopUpTransaction.class));
    }

    @Test
    void createTopUpTransaction_withNullAmount_throwsIllegalArgumentException() {
        CreateTopUpTransactionRequestDTO requestDTO = new CreateTopUpTransactionRequestDTO();
        requestDTO.setEndUserId(UUID.randomUUID());
        requestDTO.setPaymentMethodId(UUID.randomUUID());
        requestDTO.setAmount(null);

        assertThrows(IllegalArgumentException.class, () -> {
            service.createTopUpTransaction(requestDTO);
        });
    }

    @Test
    void createTopUpTransaction_withZeroAmount_throwsIllegalArgumentException() {
        CreateTopUpTransactionRequestDTO requestDTO = new CreateTopUpTransactionRequestDTO();
        requestDTO.setEndUserId(UUID.randomUUID());
        requestDTO.setPaymentMethodId(UUID.randomUUID());
        requestDTO.setAmount(0L);

        assertThrows(IllegalArgumentException.class, () -> {
            service.createTopUpTransaction(requestDTO);
        });
    }

    @Test
    void createTopUpTransaction_withNegativeAmount_throwsIllegalArgumentException() {
        CreateTopUpTransactionRequestDTO requestDTO = new CreateTopUpTransactionRequestDTO();
        requestDTO.setEndUserId(UUID.randomUUID());
        requestDTO.setPaymentMethodId(UUID.randomUUID());
        requestDTO.setAmount(-100L);

        assertThrows(IllegalArgumentException.class, () -> {
            service.createTopUpTransaction(requestDTO);
        });
    }

    @Test
    void createTopUpTransaction_withPaymentMethodNotFound_throwsResponseStatusException() {
        UUID paymentMethodId = UUID.randomUUID();
        CreateTopUpTransactionRequestDTO requestDTO = new CreateTopUpTransactionRequestDTO();
        requestDTO.setEndUserId(UUID.randomUUID());
        requestDTO.setPaymentMethodId(paymentMethodId);
        requestDTO.setAmount(100000L);

        when(paymentMethodRepository.findByIdAndDeletedAtIsNull(paymentMethodId))
                .thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> {
            service.createTopUpTransaction(requestDTO);
        });
    }

    @Test
    void createTopUpTransaction_withInactivePaymentMethod_throwsResponseStatusException() {
        UUID paymentMethodId = UUID.randomUUID();
        CreateTopUpTransactionRequestDTO requestDTO = new CreateTopUpTransactionRequestDTO();
        requestDTO.setEndUserId(UUID.randomUUID());
        requestDTO.setPaymentMethodId(paymentMethodId);
        requestDTO.setAmount(100000L);

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .id(paymentMethodId)
                .status("INACTIVE")
                .build();

        when(paymentMethodRepository.findByIdAndDeletedAtIsNull(paymentMethodId))
                .thenReturn(Optional.of(paymentMethod));

        assertThrows(ResponseStatusException.class, () -> {
            service.createTopUpTransaction(requestDTO);
        });
    }

    // ========== UPDATE TOP-UP STATUS ==========

    @Test
    void updateTopUpStatus_whenSuccess_updatesStatusAndSaldo() {
        UUID transactionId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        UpdateTopUpStatusRequestDTO requestDTO = new UpdateTopUpStatusRequestDTO();
        requestDTO.setTransactionId(transactionId);
        requestDTO.setStatus("SUCCESS");

        TopUpTransaction transaction = TopUpTransaction.builder()
                .id(transactionId)
                .endUserId(userId)
                .amount(100000L)
                .status("PENDING")
                .build();

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .methodName("Credit Card")
                .build();

        ProfileServiceClient.ProfileDetailResponse profileResponse = new ProfileServiceClient.ProfileDetailResponse();
        profileResponse.setId(userId);
        profileResponse.setSaldo(50000L);

        when(topUpTransactionRepository.findByIdAndDeletedAtIsNull(transactionId))
                .thenReturn(Optional.of(transaction));
        when(profileServiceClient.fetchEndUserDetail(userId, "Bearer token"))
                .thenReturn(profileResponse);
        doNothing().when(profileServiceClient).updateSaldo(eq(userId), eq(150000L), eq("Bearer token"));
        when(topUpTransactionRepository.save(any(TopUpTransaction.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(paymentMethodRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(paymentMethod));

        TopUpTransactionResponseDTO result = service.updateTopUpStatus(requestDTO, "Bearer token");

        assertNotNull(result);
        assertEquals("SUCCESS", result.getStatus());
        verify(profileServiceClient, times(1)).updateSaldo(eq(userId), eq(150000L), eq("Bearer token"));
    }

    @Test
    void updateTopUpStatus_whenFailed_updatesStatusOnly() {
        UUID transactionId = UUID.randomUUID();

        UpdateTopUpStatusRequestDTO requestDTO = new UpdateTopUpStatusRequestDTO();
        requestDTO.setTransactionId(transactionId);
        requestDTO.setStatus("FAILED");

        TopUpTransaction transaction = TopUpTransaction.builder()
                .id(transactionId)
                .status("PENDING")
                .build();

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .build();

        when(topUpTransactionRepository.findByIdAndDeletedAtIsNull(transactionId))
                .thenReturn(Optional.of(transaction));
        when(topUpTransactionRepository.save(any(TopUpTransaction.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(paymentMethodRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(paymentMethod));

        TopUpTransactionResponseDTO result = service.updateTopUpStatus(requestDTO, "Bearer token");

        assertNotNull(result);
        assertEquals("FAILED", result.getStatus());
        verify(profileServiceClient, never()).updateSaldo(any(), any(), any());
    }

    @Test
    void updateTopUpStatus_withTransactionNotFound_throwsResponseStatusException() {
        UUID transactionId = UUID.randomUUID();
        UpdateTopUpStatusRequestDTO requestDTO = new UpdateTopUpStatusRequestDTO();
        requestDTO.setTransactionId(transactionId);
        requestDTO.setStatus("SUCCESS");

        when(topUpTransactionRepository.findByIdAndDeletedAtIsNull(transactionId))
                .thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> {
            service.updateTopUpStatus(requestDTO, "Bearer token");
        });
    }

    @Test
    void updateTopUpStatus_withNonPendingStatus_throwsResponseStatusException() {
        UUID transactionId = UUID.randomUUID();
        UpdateTopUpStatusRequestDTO requestDTO = new UpdateTopUpStatusRequestDTO();
        requestDTO.setTransactionId(transactionId);
        requestDTO.setStatus("SUCCESS");

        TopUpTransaction transaction = TopUpTransaction.builder()
                .id(transactionId)
                .status("SUCCESS")
                .build();

        when(topUpTransactionRepository.findByIdAndDeletedAtIsNull(transactionId))
                .thenReturn(Optional.of(transaction));

        assertThrows(ResponseStatusException.class, () -> {
            service.updateTopUpStatus(requestDTO, "Bearer token");
        });
    }

    @Test
    void updateTopUpStatus_withSuccessButNoAuthHeader_throwsResponseStatusException() {
        UUID transactionId = UUID.randomUUID();
        UpdateTopUpStatusRequestDTO requestDTO = new UpdateTopUpStatusRequestDTO();
        requestDTO.setTransactionId(transactionId);
        requestDTO.setStatus("SUCCESS");

        TopUpTransaction transaction = TopUpTransaction.builder()
                .id(transactionId)
                .status("PENDING")
                .build();

        when(topUpTransactionRepository.findByIdAndDeletedAtIsNull(transactionId))
                .thenReturn(Optional.of(transaction));

        assertThrows(ResponseStatusException.class, () -> {
            service.updateTopUpStatus(requestDTO, null);
        });
    }

    @Test
    void updateTopUpStatus_withSuccessButBlankAuthHeader_throwsResponseStatusException() {
        UUID transactionId = UUID.randomUUID();
        UpdateTopUpStatusRequestDTO requestDTO = new UpdateTopUpStatusRequestDTO();
        requestDTO.setTransactionId(transactionId);
        requestDTO.setStatus("SUCCESS");

        TopUpTransaction transaction = TopUpTransaction.builder()
                .id(transactionId)
                .status("PENDING")
                .build();

        when(topUpTransactionRepository.findByIdAndDeletedAtIsNull(transactionId))
                .thenReturn(Optional.of(transaction));

        assertThrows(ResponseStatusException.class, () -> {
            service.updateTopUpStatus(requestDTO, "   ");
        });
    }

    @Test
    void updateTopUpStatus_withSuccessAndNullSaldo_setsSaldoToZero() {
        UUID transactionId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        UpdateTopUpStatusRequestDTO requestDTO = new UpdateTopUpStatusRequestDTO();
        requestDTO.setTransactionId(transactionId);
        requestDTO.setStatus("SUCCESS");

        TopUpTransaction transaction = TopUpTransaction.builder()
                .id(transactionId)
                .endUserId(userId)
                .amount(100000L)
                .status("PENDING")
                .build();

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .build();

        ProfileServiceClient.ProfileDetailResponse profileResponse = new ProfileServiceClient.ProfileDetailResponse();
        profileResponse.setId(userId);
        profileResponse.setSaldo(null);

        when(topUpTransactionRepository.findByIdAndDeletedAtIsNull(transactionId))
                .thenReturn(Optional.of(transaction));
        when(profileServiceClient.fetchEndUserDetail(userId, "Bearer token"))
                .thenReturn(profileResponse);
        doNothing().when(profileServiceClient).updateSaldo(eq(userId), eq(100000L), eq("Bearer token"));
        when(topUpTransactionRepository.save(any(TopUpTransaction.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(paymentMethodRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(paymentMethod));

        TopUpTransactionResponseDTO result = service.updateTopUpStatus(requestDTO, "Bearer token");

        assertNotNull(result);
        verify(profileServiceClient, times(1)).updateSaldo(eq(userId), eq(100000L), eq("Bearer token"));
    }

    // ========== DELETE TOP-UP TRANSACTION ==========

    @Test
    void deleteTopUpTransaction_whenFound_returnsResponseDTO() {
        UUID transactionId = UUID.randomUUID();
        DeleteTopUpTransactionRequestDTO requestDTO = new DeleteTopUpTransactionRequestDTO();
        requestDTO.setTransactionId(transactionId);

        TopUpTransaction transaction = TopUpTransaction.builder()
                .id(transactionId)
                .status("PENDING")
                .build();

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .build();

        when(topUpTransactionRepository.findByIdAndDeletedAtIsNull(transactionId))
                .thenReturn(Optional.of(transaction));
        when(topUpTransactionRepository.save(any(TopUpTransaction.class)))
                .thenAnswer(inv -> {
                    TopUpTransaction t = inv.getArgument(0);
                    t.setDeletedAt(LocalDateTime.now());
                    return t;
                });
        when(paymentMethodRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(paymentMethod));

        TopUpTransactionResponseDTO result = service.deleteTopUpTransaction(requestDTO);

        assertNotNull(result);
        assertEquals(transactionId, result.getId());
        verify(topUpTransactionRepository, times(1)).save(any(TopUpTransaction.class));
    }

    @Test
    void deleteTopUpTransaction_withTransactionNotFound_throwsResponseStatusException() {
        UUID transactionId = UUID.randomUUID();
        DeleteTopUpTransactionRequestDTO requestDTO = new DeleteTopUpTransactionRequestDTO();
        requestDTO.setTransactionId(transactionId);

        when(topUpTransactionRepository.findByIdAndDeletedAtIsNull(transactionId))
                .thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> {
            service.deleteTopUpTransaction(requestDTO);
        });
    }

    // ========== GET TOP-UP TRANSACTION BY ID ==========

    @Test
    void getTopUpTransactionById_whenFound_returnsResponseDTO() {
        UUID transactionId = UUID.randomUUID();
        TopUpTransaction transaction = TopUpTransaction.builder()
                .id(transactionId)
                .amount(100000L)
                .build();

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .methodName("Credit Card")
                .provider("Visa")
                .build();

        when(topUpTransactionRepository.findByIdAndDeletedAtIsNull(transactionId))
                .thenReturn(Optional.of(transaction));
        when(paymentMethodRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(paymentMethod));

        TopUpTransactionResponseDTO result = service.getTopUpTransactionById(transactionId);

        assertNotNull(result);
        assertEquals(transactionId, result.getId());
    }

    @Test
    void getTopUpTransactionById_withTransactionNotFound_throwsResponseStatusException() {
        UUID transactionId = UUID.randomUUID();

        when(topUpTransactionRepository.findByIdAndDeletedAtIsNull(transactionId))
                .thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> {
            service.getTopUpTransactionById(transactionId);
        });
    }

    @Test
    void getTopUpTransactionById_withPaymentMethodNotFound_returnsResponseWithNullPaymentMethod() {
        UUID transactionId = UUID.randomUUID();
        TopUpTransaction transaction = TopUpTransaction.builder()
                .id(transactionId)
                .amount(100000L)
                .paymentMethodId(UUID.randomUUID())
                .build();

        when(topUpTransactionRepository.findByIdAndDeletedAtIsNull(transactionId))
                .thenReturn(Optional.of(transaction));
        when(paymentMethodRepository.findById(any(UUID.class)))
                .thenReturn(Optional.empty());

        TopUpTransactionResponseDTO result = service.getTopUpTransactionById(transactionId);

        assertNotNull(result);
        assertNull(result.getPaymentMethodName());
        assertNull(result.getPaymentMethodProvider());
    }

    // ========== GET ALL TOP-UP TRANSACTIONS ==========

    @Test
    void getAllTopUpTransactions_withoutStatus_returnsAllTransactions() {
        TopUpTransaction transaction1 = TopUpTransaction.builder()
                .id(UUID.randomUUID())
                .status("PENDING")
                .build();
        TopUpTransaction transaction2 = TopUpTransaction.builder()
                .id(UUID.randomUUID())
                .status("SUCCESS")
                .build();

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .build();

        when(topUpTransactionRepository.findAllByDeletedAtIsNull())
                .thenReturn(List.of(transaction1, transaction2));
        when(paymentMethodRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(paymentMethod));

        List<TopUpTransactionResponseDTO> result = service.getAllTopUpTransactions(null);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void getAllTopUpTransactions_withStatus_returnsFilteredTransactions() {
        TopUpTransaction transaction = TopUpTransaction.builder()
                .id(UUID.randomUUID())
                .status("PENDING")
                .build();

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .build();

        when(topUpTransactionRepository.findAllByDeletedAtIsNullAndStatusIgnoreCase("PENDING"))
                .thenReturn(List.of(transaction));
        when(paymentMethodRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(paymentMethod));

        List<TopUpTransactionResponseDTO> result = service.getAllTopUpTransactions("PENDING");

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void getAllTopUpTransactions_withBlankStatus_returnsAllTransactions() {
        TopUpTransaction transaction = TopUpTransaction.builder()
                .id(UUID.randomUUID())
                .build();

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .build();

        when(topUpTransactionRepository.findAllByDeletedAtIsNull())
                .thenReturn(List.of(transaction));
        when(paymentMethodRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(paymentMethod));

        List<TopUpTransactionResponseDTO> result = service.getAllTopUpTransactions("   ");

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void getAllTopUpTransactions_withInvalidStatus_throwsResponseStatusException() {
        assertThrows(ResponseStatusException.class, () -> {
            service.getAllTopUpTransactions("INVALID");
        });
    }

    // ========== GET TOP-UP TRANSACTIONS BY CUSTOMER ==========

    @Test
    void getTopUpTransactionsByCustomer_withoutStatus_returnsAllCustomerTransactions() {
        UUID customerId = UUID.randomUUID();
        TopUpTransaction transaction = TopUpTransaction.builder()
                .id(UUID.randomUUID())
                .endUserId(customerId)
                .build();

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .build();

        when(topUpTransactionRepository.findAllByEndUserIdAndDeletedAtIsNull(customerId))
                .thenReturn(List.of(transaction));
        when(paymentMethodRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(paymentMethod));

        List<TopUpTransactionResponseDTO> result = service.getTopUpTransactionsByCustomer(customerId, null);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void getTopUpTransactionsByCustomer_withStatus_returnsFilteredTransactions() {
        UUID customerId = UUID.randomUUID();
        TopUpTransaction transaction = TopUpTransaction.builder()
                .id(UUID.randomUUID())
                .endUserId(customerId)
                .status("SUCCESS")
                .build();

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .id(UUID.randomUUID())
                .build();

        when(topUpTransactionRepository.findAllByEndUserIdAndDeletedAtIsNullAndStatusIgnoreCase(customerId, "SUCCESS"))
                .thenReturn(List.of(transaction));
        when(paymentMethodRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(paymentMethod));

        List<TopUpTransactionResponseDTO> result = service.getTopUpTransactionsByCustomer(customerId, "SUCCESS");

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void getTopUpTransactionsByCustomer_withInvalidStatus_throwsResponseStatusException() {
        UUID customerId = UUID.randomUUID();

        assertThrows(ResponseStatusException.class, () -> {
            service.getTopUpTransactionsByCustomer(customerId, "INVALID");
        });
    }
}

