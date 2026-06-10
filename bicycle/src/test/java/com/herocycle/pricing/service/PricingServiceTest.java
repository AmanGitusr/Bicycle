package com.herocycle.pricing.service;

import com.herocycle.pricing.dto.PricingRequest;
import com.herocycle.pricing.entity.Part;
import com.herocycle.pricing.exception.InvalidRequestException;
import com.herocycle.pricing.exception.PartNotFoundException;
import com.herocycle.pricing.repository.PartRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PricingServiceTest {

    @Mock
    private PartRepository repository;

    @InjectMocks
    private PricingService pricingService;

    @Test
    void calculatesTotalForSelectedParts() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Part(1L, "Frame", "Frame", 1800.0)));
        when(repository.findById(2L)).thenReturn(Optional.of(new Part(2L, "Tyre", "Tyre", 250.0)));

        PricingRequest request = new PricingRequest();
        request.setPartIds(List.of(1L, 2L));

        var response = pricingService.calculatePrice(request);

        assertEquals(2050.0, response.getTotalPrice());
        assertEquals(2, response.getBreakdown().size());
    }

    @Test
    void rejectsEmptySelection() {
        PricingRequest request = new PricingRequest();
        request.setPartIds(List.of());

        assertThrows(InvalidRequestException.class, () -> pricingService.calculatePrice(request));
    }

    @Test
    void throwsWhenPartIsMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        PricingRequest request = new PricingRequest();
        request.setPartIds(List.of(99L));

        assertThrows(PartNotFoundException.class, () -> pricingService.calculatePrice(request));
    }
}
