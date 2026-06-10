package com.herocycle.pricing.dto;

import lombok.Data;

@Data
public class PartRequest {

    private String name;

    private String category;

    private Double price;
}
