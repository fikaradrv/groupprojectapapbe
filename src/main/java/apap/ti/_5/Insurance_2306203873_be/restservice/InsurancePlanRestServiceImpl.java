package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306203873_be.repository.InsurancePlanRepository;
import apap.ti._5.Insurance_2306203873_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.CreateInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.UpdateInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.DeleteInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.insuranceplan.InsurancePlanResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.time.LocalDate;


@Service
public class InsurancePlanRestServiceImpl implements InsurancePlanRestService {

    @Autowired
    private InsurancePlanRepository insurancePlanRepository;

    @Autowired
    private OrderedPlanRepository orderedPlanRepository;

    @Override
    public InsurancePlanResponseDTO createInsurancePlan(CreateInsurancePlanRequestDTO dto, String providerId) {
        // Generate ID dengan format "INS" + (count + 1)
        long count = insurancePlanRepository.count();
        String id = "INS" + (count + 1);
        
        // Buat entity dari DTO dengan ID yang sudah di-generate
        // providerId diambil dari parameter (userId yang login)
        InsurancePlan insurancePlan = InsurancePlan.builder()
                .id(id)
                .providerId(providerId)
                .planName(dto.getPlanName())
                .price(dto.getPrice())
                .coverage(dto.getCoverage())
                .coverageDetails(dto.getCoverageDetails())
                .applicableService(dto.getApplicableService())
                .expiredByDays(dto.getExpiredByDays())
                .build();

        // Save entity
        insurancePlan = insurancePlanRepository.save(insurancePlan);

        // Map entity ke Response DTO
        return mapToResponseDTO(insurancePlan);
    }

    private InsurancePlanResponseDTO mapToResponseDTO(InsurancePlan insurancePlan) {
        return InsurancePlanResponseDTO.builder()
                .id(insurancePlan.getId())
                .providerId(insurancePlan.getProviderId())
                .planName(insurancePlan.getPlanName())
                .price(insurancePlan.getPrice())
                .coverage(insurancePlan.getCoverage())
                .coverageDetails(insurancePlan.getCoverageDetails())
                .applicableService(insurancePlan.getApplicableService())
                .expiredByDays(insurancePlan.getExpiredByDays())
                .createdAt(insurancePlan.getCreatedAt())
                .updatedAt(insurancePlan.getUpdatedAt())
                .deletedAt(insurancePlan.getDeletedAt())
                .build();
    }

    @Override
    public List<InsurancePlanResponseDTO> getAllInsurancePlans() {
        List<InsurancePlan> insurancePlans = insurancePlanRepository.findAllByDeletedAtIsNull();
        return insurancePlans.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<InsurancePlanResponseDTO> getAllInsurancePlansByProviderId(String providerId) {
        List<InsurancePlan> insurancePlans = insurancePlanRepository.findByProviderIdAndDeletedAtIsNull(providerId);
        return insurancePlans.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<InsurancePlanResponseDTO> searchInsurancePlansById(String id) {
        List<InsurancePlan> insurancePlans;

        // If search term is empty or null, return all plans
        if (id == null || id.trim().isEmpty()) {
            insurancePlans = insurancePlanRepository.findAllByDeletedAtIsNull();
        } else {
            // Search by id containing (case-insensitive) and not deleted
            insurancePlans = insurancePlanRepository.findByIdContainingIgnoreCaseAndDeletedAtIsNull(id.trim());
        }

        // Convert to DTOs
        return insurancePlans.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<InsurancePlanResponseDTO> getInsurancePlansByService(apap.ti._5.Insurance_2306203873_be.model.ServiceEnum service) {
        List<InsurancePlan> insurancePlans = insurancePlanRepository.findAllByDeletedAtIsNull();
        return insurancePlans.stream()
                .filter(plan -> plan.getApplicableService() != null && plan.getApplicableService().contains(service))
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }
    @Override
    public InsurancePlanResponseDTO getInsuranceById(String id) {
        InsurancePlan insurancePlan = insurancePlanRepository.findByIdAndDeletedAtIsNull(id).orElse(null);
        if (insurancePlan == null) {
            return null;
        }
        return mapToResponseDTO(insurancePlan);
    }

    @Override
    public InsurancePlanResponseDTO updateInsurancePlan(String id, UpdateInsurancePlanRequestDTO dto) {
        // Cari entity yang akan diupdate
        InsurancePlan insurancePlan = insurancePlanRepository.findByIdAndDeletedAtIsNull(id).orElse(null);
        if (insurancePlan == null) {
            return null;
        }
        
        // Update field-field dari DTO
        insurancePlan.setPlanName(dto.getPlanName());
        insurancePlan.setPrice(dto.getPrice());
        insurancePlan.setCoverage(dto.getCoverage());
        insurancePlan.setCoverageDetails(dto.getCoverageDetails());
        insurancePlan.setExpiredByDays(dto.getExpiredByDays());
        insurancePlan.setApplicableService(dto.getApplicableService());
        
        // Save entity yang sudah diupdate
        insurancePlan = insurancePlanRepository.save(insurancePlan);
        
        // Map entity ke Response DTO
        return mapToResponseDTO(insurancePlan);
    }
    @Override
    public boolean deleteInsurancePlan(DeleteInsurancePlanRequestDTO dto) {
        InsurancePlan insurancePlan = insurancePlanRepository.findByIdAndDeletedAtIsNull(dto.getId()).orElse(null);
        if (insurancePlan == null) {
            return false;
        }
        
        // Validasi: Semua OrderedPlan terkait harus sudah expired (expiredDate < hari ini)
        LocalDate today = LocalDate.now();
        List<apap.ti._5.Insurance_2306203873_be.model.OrderedPlan> activeOrderedPlans = 
            orderedPlanRepository.findByInsurancePlan_IdAndExpiredDateAfter(insurancePlan.getId(), today);
        
        if (!activeOrderedPlans.isEmpty()) {
            throw new IllegalStateException("Cannot delete insurance plan: there are ordered plans that have not expired yet");
        }
        
        // Soft delete
        insurancePlan.setDeletedAt(LocalDateTime.now());
        insurancePlanRepository.save(insurancePlan);
        return true;
    }

    @Override
    public long getInsurancePlanCount() {
        return insurancePlanRepository.countByDeletedAtIsNull();
    }
}
