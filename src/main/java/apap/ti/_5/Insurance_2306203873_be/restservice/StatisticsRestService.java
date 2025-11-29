package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.restdto.response.statistics.OrderedPlanStatisticsResponseDTO;

public interface StatisticsRestService {
    OrderedPlanStatisticsResponseDTO getOrderedPlanStatistics(int months, String service, String userId, String role);
}


