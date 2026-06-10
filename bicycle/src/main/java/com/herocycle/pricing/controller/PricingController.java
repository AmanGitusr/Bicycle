package com.herocycle.pricing.controller;

import com.herocycle.pricing.dto.PricingRequest;
import com.herocycle.pricing.dto.PricingResponse;
import com.herocycle.pricing.service.PricingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pricing")
@RequiredArgsConstructor
@CrossOrigin("*")
public class PricingController {

    private final PricingService pricingService;

    @PostMapping("/calculate")
    public PricingResponse calculate(
            @RequestBody PricingRequest request){

        return pricingService.calculatePrice(request);
    }
}