package com.herocycle.pricing.service;

import com.herocycle.pricing.dto.PartRequest;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PartServiceTest {

    @Mock
    private PartRepository repository;

    @InjectMocks
    private PartService partService;

    @Test
    void savesPartAfterValidation() {
        PartRequest request = new PartRequest();
        request.setName("Steel Frame");
        request.setCategory("Frame");
        request.setPrice(1800.0);

        when(repository.save(org.mockito.ArgumentMatchers.any(Part.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Part saved = partService.savePart(request);

        assertEquals("Steel Frame", saved.getName());
        assertEquals("Frame", saved.getCategory());
        assertEquals(1800.0, saved.getPrice());
    }

    @Test
    void updatesExistingPart() {
        Part existing = new Part(1L, "Old", "Old", 10.0);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenAnswer(invocation -> invocation.getArgument(0));

        PartRequest request = new PartRequest();
        request.setName("New Frame");
        request.setCategory("Frame");
        request.setPrice(2000.0);

        Part updated = partService.updatePart(1L, request);

        assertEquals("New Frame", updated.getName());
        assertEquals("Frame", updated.getCategory());
        assertEquals(2000.0, updated.getPrice());
    }

    @Test
    void rejectsInvalidRequest() {
        PartRequest request = new PartRequest();
        request.setName("");
        request.setCategory("Frame");
        request.setPrice(1800.0);

        assertThrows(InvalidRequestException.class, () -> partService.savePart(request));
    }

    @Test
    void deletesExistingPart() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Part(1L, "Frame", "Frame", 1800.0)));

        partService.deletePart(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void throwsWhenDeletingMissingPart() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(PartNotFoundException.class, () -> partService.deletePart(1L));
    }
}
