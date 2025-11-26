package apap.ti._5.Insurance_2306203873_be.restservice.topup;

import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.CreateTopUpTransactionRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.DeleteTopUpTransactionRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.topup.UpdateTopUpStatusRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.topup.TopUpTransactionResponseDTO;

import java.util.List;
import java.util.UUID;

public interface TopUpTransactionRestService {
    TopUpTransactionResponseDTO createTopUpTransaction(CreateTopUpTransactionRequestDTO requestDTO);
    TopUpTransactionResponseDTO updateTopUpStatus(UpdateTopUpStatusRequestDTO requestDTO, String authorizationHeader);
    TopUpTransactionResponseDTO deleteTopUpTransaction(DeleteTopUpTransactionRequestDTO requestDTO);
    TopUpTransactionResponseDTO getTopUpTransactionById(UUID transactionId);
    List<TopUpTransactionResponseDTO> getAllTopUpTransactions(String status);
    List<TopUpTransactionResponseDTO> getTopUpTransactionsByCustomer(UUID customerId, String status);
}

