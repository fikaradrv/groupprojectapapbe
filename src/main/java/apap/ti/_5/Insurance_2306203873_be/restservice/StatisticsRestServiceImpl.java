package apap.ti._5.Insurance_2306203873_be.restservice;

import apap.ti._5.Insurance_2306203873_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import apap.ti._5.Insurance_2306203873_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306203873_be.restdto.response.statistics.OrderedPlanStatisticsResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.statistics.OrderedPlanStatsPointDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsRestServiceImpl implements StatisticsRestService {

    @Autowired
    private OrderedPlanRepository orderedPlanRepository;

    @Override
    public OrderedPlanStatisticsResponseDTO getOrderedPlanStatistics(int months, String service, String userId, String role) {
        if (months != 3 && months != 6 && months != 12) {
            months = 3;
        }

        LocalDate today = LocalDate.now();
        // Fix: Untuk N bulan, kita perlu dari awal bulan N bulan yang lalu
        // Contoh: jika months=3 dan sekarang November, kita perlu dari 1 September
        // months=3 berarti: September, Oktober, November (3 bulan)
        // Jadi startDate = today.minusMonths(2) = September
        LocalDate startDate = today.minusMonths(months - 1).withDayOfMonth(1);
        LocalDateTime startDateTime = startDate.atStartOfDay();
        // End date: akhir bulan ini (hari terakhir bulan sekarang)
        LocalDateTime endDateTime = today.withDayOfMonth(today.lengthOfMonth()).atTime(23,59,59);
        
        // Debug: Log untuk memastikan range tanggal benar
        // System.out.println("Statistics query: startDateTime=" + startDateTime + ", endDateTime=" + endDateTime);

        // RBAC: Filter OrderedPlans berdasarkan role
        List<OrderedPlan> inRange;
        if ("SUPERADMIN".equals(role)) {
            // Superadmin bisa melihat semua OrderedPlans
            inRange = orderedPlanRepository.findByCreatedAtBetween(startDateTime, endDateTime);
        } else if ("INSURANCE_PROVIDER".equals(role)) {
            // Insurance Provider hanya bisa melihat OrderedPlans yang memiliki InsurancePlan dengan providerId yang sama
            List<OrderedPlan> allOrderedPlans = orderedPlanRepository.findByCreatedAtBetween(startDateTime, endDateTime);
            inRange = allOrderedPlans.stream()
                    .filter(op -> op.getInsurancePlan() != null 
                            && op.getInsurancePlan().getProviderId() != null
                            && op.getInsurancePlan().getProviderId().equals(userId))
                    .collect(Collectors.toList());
        } else {
            // Role tidak dikenal, return empty list
            inRange = new ArrayList<>();
        }
        
        // Debug: Log untuk memastikan data terambil
        // System.out.println("Statistics: Total OrderedPlans in range: " + inRange.size());

        // Filter by service if not ALL
        List<OrderedPlan> filtered = inRange;
        if (service != null && !service.equalsIgnoreCase("ALL")) {
            ServiceEnum parsed = null;
            try {
                parsed = ServiceEnum.valueOf(service.toUpperCase());
            } catch (Exception ignored) { }

            final ServiceEnum targetEnum = parsed;
            if (targetEnum != null) {
                filtered = inRange.stream()
                        .filter(op -> op.getInsurancePlan() != null
                                && op.getInsurancePlan().getApplicableService() != null
                                && op.getInsurancePlan().getApplicableService().contains(targetEnum))
                        .collect(Collectors.toList());
            }
        }

        // Prepare YearMonth buckets
        Map<YearMonth, Long> counts = new LinkedHashMap<>();
        YearMonth cursor = YearMonth.from(startDate);
        YearMonth last = YearMonth.from(today);
        while (!cursor.isAfter(last)) {
            counts.put(cursor, 0L);
            cursor = cursor.plusMonths(1);
        }

        // Count ordered plans per month
        for (OrderedPlan op : filtered) {
            if (op.getCreatedAt() != null) {
                YearMonth ym = YearMonth.from(op.getCreatedAt());
                if (counts.containsKey(ym)) {
                    counts.put(ym, counts.get(ym) + 1);
                }
            }
        }

        List<OrderedPlanStatsPointDTO> points = counts.entrySet().stream()
                .map(e -> OrderedPlanStatsPointDTO.builder()
                        .label(e.getKey().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH))
                        .year(e.getKey().getYear())
                        .month(e.getKey().getMonthValue())
                        .count(e.getValue())
                        .build())
                .collect(Collectors.toList());

        return OrderedPlanStatisticsResponseDTO.builder()
                .periodMonths(months)
                .service(service == null ? "ALL" : service.toUpperCase())
                .points(points)
                .build();
    }
}


