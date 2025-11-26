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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class TopUpTransactionRestServiceImpl implements TopUpTransactionRestService {

    private final TopUpTransactionRepository topUpTransactionRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final ProfileServiceClient profileServiceClient;

    public TopUpTransactionRestServiceImpl(TopUpTransactionRepository topUpTransactionRepository,
                                           PaymentMethodRepository paymentMethodRepository,
                                           ProfileServiceClient profileServiceClient) {
        this.topUpTransactionRepository = topUpTransactionRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.profileServiceClient = profileServiceClient;
    }

    @Override
    public TopUpTransactionResponseDTO createTopUpTransaction(CreateTopUpTransactionRequestDTO requestDTO) {
        if (requestDTO.getAmount() == null || requestDTO.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        PaymentMethod paymentMethod = paymentMethodRepository.findByIdAndDeletedAtIsNull(requestDTO.getPaymentMethodId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment method not found"));

        if (!"ACTIVE".equalsIgnoreCase(paymentMethod.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment method is not active");
        }

        TopUpTransaction transaction = TopUpTransaction.builder()
                .endUserId(requestDTO.getEndUserId())
                .amount(requestDTO.getAmount())
                .paymentMethodId(paymentMethod.getId())
                .status("PENDING")
                .build();

        TopUpTransaction saved = topUpTransactionRepository.save(transaction);

        return buildResponse(saved);
    }

    @Override
    public TopUpTransactionResponseDTO updateTopUpStatus(UpdateTopUpStatusRequestDTO requestDTO, String authorizationHeader) {
        TopUpTransaction transaction = topUpTransactionRepository.findByIdAndDeletedAtIsNull(requestDTO.getTransactionId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Top-up transaction not found"));

        if (!"PENDING".equalsIgnoreCase(transaction.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only pending transactions can be updated");
        }

        String targetStatus = requestDTO.getStatus().trim().toUpperCase();

        if ("SUCCESS".equals(targetStatus)) {
            if (authorizationHeader == null || authorizationHeader.isBlank()) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing authorization header");
            }

            ProfileServiceClient.ProfileDetailResponse profileDetail =
                    profileServiceClient.fetchEndUserDetail(transaction.getEndUserId(), authorizationHeader);

            Long currentSaldo = profileDetail.getSaldo() != null ? profileDetail.getSaldo() : 0L;
            Long updatedSaldo = currentSaldo + transaction.getAmount();

            profileServiceClient.updateSaldo(transaction.getEndUserId(), updatedSaldo, authorizationHeader);
        }

        transaction.setStatus(targetStatus);
        TopUpTransaction updated = topUpTransactionRepository.save(transaction);

        return buildResponse(updated);
    }

    @Override
    public TopUpTransactionResponseDTO deleteTopUpTransaction(DeleteTopUpTransactionRequestDTO requestDTO) {
        TopUpTransaction transaction = topUpTransactionRepository.findByIdAndDeletedAtIsNull(requestDTO.getTransactionId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Top-up transaction not found"));

        transaction.setDeletedAt(LocalDateTime.now());
        TopUpTransaction deleted = topUpTransactionRepository.save(transaction);

        return buildResponse(deleted);
    }

    @Override
    public TopUpTransactionResponseDTO getTopUpTransactionById(UUID transactionId) {
        TopUpTransaction transaction = topUpTransactionRepository.findByIdAndDeletedAtIsNull(transactionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Top-up transaction not found"));

        return buildResponse(transaction);
    }

    @Override
    public List<TopUpTransactionResponseDTO> getAllTopUpTransactions(String status) {
        String normalizedStatus = normalizeStatus(status);

        List<TopUpTransaction> transactions = normalizedStatus == null
                ? topUpTransactionRepository.findAllByDeletedAtIsNull()
                : topUpTransactionRepository.findAllByDeletedAtIsNullAndStatusIgnoreCase(normalizedStatus);

        return transactions.stream()
                .map(this::buildResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<TopUpTransactionResponseDTO> getTopUpTransactionsByCustomer(UUID customerId, String status) {
        String normalizedStatus = normalizeStatus(status);

        List<TopUpTransaction> transactions = normalizedStatus == null
                ? topUpTransactionRepository.findAllByEndUserIdAndDeletedAtIsNull(customerId)
                : topUpTransactionRepository.findAllByEndUserIdAndDeletedAtIsNullAndStatusIgnoreCase(customerId, normalizedStatus);

        return transactions.stream()
                .map(this::buildResponse)
                .collect(Collectors.toList());
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        String upper = status.trim().toUpperCase(Locale.ROOT);
        if (!upper.equals("PENDING") && !upper.equals("SUCCESS") && !upper.equals("FAILED")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status filter");
        }
        return upper;
    }

    private TopUpTransactionResponseDTO buildResponse(TopUpTransaction transaction) {
        PaymentMethod paymentMethod = paymentMethodRepository.findById(transaction.getPaymentMethodId())
                .orElse(null);

        String methodName = paymentMethod != null ? paymentMethod.getMethodName() : null;
        String provider = paymentMethod != null ? paymentMethod.getProvider() : null;

        return TopUpTransactionResponseDTO.builder()
                .id(transaction.getId())
                .endUserId(transaction.getEndUserId())
                .amount(transaction.getAmount())
                .paymentMethodId(transaction.getPaymentMethodId())
                .paymentMethodName(methodName)
                .paymentMethodProvider(provider)
                .date(transaction.getDate())
                .status(transaction.getStatus())
                .createdAt(transaction.getCreatedAt())
                .updatedAt(transaction.getUpdatedAt())
                .deletedAt(transaction.getDeletedAt())
                .build();
    }
}

