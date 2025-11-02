package apap.ti._5.Insurance_2306203873_be.restcontroller;

import apap.ti._5.Insurance_2306203873_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.CreateInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.UpdateInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.request.insuranceplan.DeleteInsurancePlanRequestDTO;
import apap.ti._5.Insurance_2306203873_be.restdto.response.insuranceplan.InsurancePlanResponseDTO;
import apap.ti._5.Insurance_2306203873_be.restservice.InsurancePlanRestService;
import apap.ti._5.Insurance_2306203873_be.restservice.OrderedPlanRestService;
import apap.ti._5.Insurance_2306203873_be.model.ServiceEnum;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import apap.ti._5.Insurance_2306203873_be.restdto.response.orderedplan.OrderedPlanResponseDTO;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/orderedplans")
public class OrderedPlanRestController {
    @Autowired
    private OrderedPlanRestService orderedPlanRestService;

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<OrderedPlanResponseDTO>> getOrderedPlanById(@PathVariable String id) {
        BaseResponseDTO<OrderedPlanResponseDTO> response = new BaseResponseDTO<>();
        OrderedPlanResponseDTO orderedPlanResponse = orderedPlanRestService.getOrderedPlanById(id);
        if(orderedPlanResponse == null) {
            response.setStatus(HttpStatus.NOT_FOUND.value());
            response.setMessage("Ordered plan not found");
            response.setTimestamp(new Date());
            response.setData(null);
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Ordered plan fetched successfully");
        response.setTimestamp(new Date());
        response.setData(orderedPlanResponse);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
