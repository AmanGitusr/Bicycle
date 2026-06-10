package com.herocycle.pricing.service;

import com.herocycle.pricing.dto.PriceBreakdown;
import com.herocycle.pricing.dto.PricingRequest;
import com.herocycle.pricing.dto.PricingResponse;
import com.herocycle.pricing.entity.Part;
import com.herocycle.pricing.exception.InvalidRequestException;
import com.herocycle.pricing.exception.PartNotFoundException;
import com.herocycle.pricing.repository.PartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PricingService {

    private final PartRepository repository;

    public PricingResponse calculatePrice(PricingRequest request){

        if (request == null || request.getPartIds() == null || request.getPartIds().isEmpty()) {
            throw new InvalidRequestException("Select at least one part before calculating the price.");
        }

        double total = 0;

        List<PriceBreakdown> breakdownList = new ArrayList<>();
        Set<Long> uniqueIds = new LinkedHashSet<>(request.getPartIds());

        for(Long id : uniqueIds){

            Part part = repository.findById(id)
                    .orElseThrow(() -> new PartNotFoundException(id));

            total += part.getPrice();

            breakdownList.add(
                    new PriceBreakdown(
                            part.getId(),
                            part.getName(),
                            part.getCategory(),
                            part.getPrice()
                    )
            );
        }

        PricingResponse response = new PricingResponse();
        response.setBreakdown(breakdownList);
        response.setTotalPrice(total);

        return response;
    }
}
