package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.response.statistics.OrderedPlanStatisticsResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.StatisticsRestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsRestController {

    @Autowired
    private StatisticsRestService statisticsRestService;

    @GetMapping("/ordered-plans")
    public ResponseEntity<OrderedPlanStatisticsResponseDTO> getOrderedPlanStats(
            @RequestParam(name = "months", defaultValue = "3") int months,
            @RequestParam(name = "service", defaultValue = "ALL") String service
    ) {
        return ResponseEntity.ok(statisticsRestService.getOrderedPlanStatistics(months, service));
    }
}


