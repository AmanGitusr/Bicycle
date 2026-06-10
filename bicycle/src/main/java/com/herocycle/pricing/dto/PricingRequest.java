package com.herocycle.pricing.dto;

import lombok.Data;
import java.util.List;

@Data
public class PricingRequest {

    private List<Long> partIds;
}