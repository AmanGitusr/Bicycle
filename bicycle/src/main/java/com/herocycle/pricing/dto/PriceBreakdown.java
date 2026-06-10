package com.herocycle.pricing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PriceBreakdown {

    private Long partId;

    private String partName;

    private String category;

    private Double price;
}
