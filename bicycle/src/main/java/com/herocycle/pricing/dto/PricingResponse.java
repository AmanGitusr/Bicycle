package com.herocycle.pricing.dto;

import lombok.Data;

import java.util.List;

@Data
public class PricingResponse {

    private List<PriceBreakdown> breakdown;
    private Double totalPrice;
}