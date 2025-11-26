package apap.ti._5.Insurance_2306203873_be.restservice.topup;

import apap.ti._5.Insurance_2306203873_be.model.topup.PaymentMethod;
import apap.ti._5.Insurance_2306203873_be.repository.topup.PaymentMethodRepository;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.CreatePaymentMethodRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.topup.PaymentMethodResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.UpdatePaymentMethodStatusRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.DeletePaymentMethodRequestDTO;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PaymentMethodRestServiceImpl implements PaymentMethodRestService {

    private final PaymentMethodRepository paymentMethodRepository;

    public PaymentMethodRestServiceImpl(PaymentMethodRepository paymentMethodRepository) {
        this.paymentMethodRepository = paymentMethodRepository;
    }

    @Override
    public PaymentMethodResponseDTO createPaymentMethod(CreatePaymentMethodRequestDTO requestDTO) {
        if (paymentMethodRepository.existsByMethodNameIgnoreCaseAndProviderIgnoreCaseAndDeletedAtIsNull(
                requestDTO.getMethodName().trim(), requestDTO.getProvider().trim())) {
            throw new IllegalArgumentException("Payment method already exists for the provider");
        }

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .methodName(requestDTO.getMethodName().trim())
                .provider(requestDTO.getProvider().trim())
                .status("ACTIVE")
                .build();

        PaymentMethod saved = paymentMethodRepository.save(paymentMethod);

        return PaymentMethodResponseDTO.builder()
                .id(saved.getId())
                .methodName(saved.getMethodName())
                .provider(saved.getProvider())
                .status(saved.getStatus())
                .createdAt(saved.getCreatedAt())
                .updatedAt(saved.getUpdatedAt())
                .deletedAt(saved.getDeletedAt())
                .build();
    }

    @Override
    public PaymentMethodResponseDTO updatePaymentMethodStatus(UpdatePaymentMethodStatusRequestDTO requestDTO) {
        PaymentMethod paymentMethod = paymentMethodRepository.findByIdAndDeletedAtIsNull(requestDTO.getPaymentMethodId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment method not found"));

        String normalizedStatus = requestDTO.getStatus().trim().toUpperCase();
        if (!normalizedStatus.equals("ACTIVE") && !normalizedStatus.equals("INACTIVE")) {
            throw new IllegalArgumentException("Status must be ACTIVE or INACTIVE");
        }

        if (normalizedStatus.equals(paymentMethod.getStatus())) {
            return PaymentMethodResponseDTO.builder()
                    .id(paymentMethod.getId())
                    .methodName(paymentMethod.getMethodName())
                    .provider(paymentMethod.getProvider())
                    .status(paymentMethod.getStatus())
                    .createdAt(paymentMethod.getCreatedAt())
                    .updatedAt(paymentMethod.getUpdatedAt())
                .deletedAt(paymentMethod.getDeletedAt())
                    .build();
        }

        paymentMethod.setStatus(normalizedStatus);
        PaymentMethod updated = paymentMethodRepository.save(paymentMethod);

        return PaymentMethodResponseDTO.builder()
                .id(updated.getId())
                .methodName(updated.getMethodName())
                .provider(updated.getProvider())
                .status(updated.getStatus())
                .createdAt(updated.getCreatedAt())
                .updatedAt(updated.getUpdatedAt())
                .deletedAt(updated.getDeletedAt())
                .build();
    }

    @Override
    public PaymentMethodResponseDTO deletePaymentMethod(DeletePaymentMethodRequestDTO requestDTO) {
        PaymentMethod paymentMethod = paymentMethodRepository.findByIdAndDeletedAtIsNull(requestDTO.getPaymentMethodId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment method not found"));

        paymentMethod.setStatus("INACTIVE");
        paymentMethod.setDeletedAt(LocalDateTime.now());
        PaymentMethod deleted = paymentMethodRepository.save(paymentMethod);

        return PaymentMethodResponseDTO.builder()
                .id(deleted.getId())
                .methodName(deleted.getMethodName())
                .provider(deleted.getProvider())
                .status(deleted.getStatus())
                .createdAt(deleted.getCreatedAt())
                .updatedAt(deleted.getUpdatedAt())
                .deletedAt(deleted.getDeletedAt())
                .build();
    }

    @Override
    public List<PaymentMethodResponseDTO> getAllPaymentMethods() {
        return paymentMethodRepository.findAllByDeletedAtIsNullOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentMethodResponseDTO> getAllPaymentMethods(String status) {
        if (status == null || status.isBlank()) {
            return getAllPaymentMethods();
        }

        String normalizedStatus = status.trim().toUpperCase();
        if (!normalizedStatus.equals("ACTIVE") && !normalizedStatus.equals("INACTIVE")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status filter");
        }

        return paymentMethodRepository
                .findAllByDeletedAtIsNullAndStatusIgnoreCaseOrderByCreatedAtDesc(normalizedStatus)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private PaymentMethodResponseDTO mapToResponse(PaymentMethod method) {
        return PaymentMethodResponseDTO.builder()
                .id(method.getId())
                .methodName(method.getMethodName())
                .provider(method.getProvider())
                .status(method.getStatus())
                .createdAt(method.getCreatedAt())
                .updatedAt(method.getUpdatedAt())
                .deletedAt(method.getDeletedAt())
                .build();
    }
}

