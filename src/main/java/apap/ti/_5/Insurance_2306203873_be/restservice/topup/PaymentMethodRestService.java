package apap.ti._5.Insurance_2306203873_be.restservice.topup;

import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.CreatePaymentMethodRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.topup.PaymentMethodResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.UpdatePaymentMethodStatusRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.DeletePaymentMethodRequestDTO;

public interface PaymentMethodRestService {
    PaymentMethodResponseDTO createPaymentMethod(CreatePaymentMethodRequestDTO requestDTO);
    PaymentMethodResponseDTO updatePaymentMethodStatus(UpdatePaymentMethodStatusRequestDTO requestDTO);
    PaymentMethodResponseDTO deletePaymentMethod(DeletePaymentMethodRequestDTO requestDTO);
    java.util.List<PaymentMethodResponseDTO> getAllPaymentMethods();
}

