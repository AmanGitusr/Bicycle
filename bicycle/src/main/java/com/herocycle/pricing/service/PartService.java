package com.herocycle.pricing.service;

import com.herocycle.pricing.dto.PartRequest;
import com.herocycle.pricing.entity.Part;
import com.herocycle.pricing.exception.InvalidRequestException;
import com.herocycle.pricing.exception.PartNotFoundException;
import com.herocycle.pricing.repository.PartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PartService {

    private final PartRepository repository;

    public Part savePart(PartRequest request){
        validateRequest(request);
        Part part = new Part();
        part.setName(request.getName().trim());
        part.setCategory(request.getCategory().trim());
        part.setPrice(request.getPrice());
        return repository.save(part);
    }

    public List<Part> getAllParts(){
        return repository.findAll();
    }

    public Part getPart(Long id){
        return repository.findById(id)
                .orElseThrow(() -> new PartNotFoundException(id));
    }

    public Part updatePart(Long id, PartRequest request){
        validateRequest(request);

        Part existing = getPart(id);

        existing.setName(request.getName().trim());
        existing.setCategory(request.getCategory().trim());
        existing.setPrice(request.getPrice());

        return repository.save(existing);
    }

    public void deletePart(Long id){
        getPart(id);
        repository.deleteById(id);
    }

    private void validateRequest(PartRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Part details are required.");
        }
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new InvalidRequestException("Part name cannot be empty.");
        }
        if (request.getCategory() == null || request.getCategory().trim().isEmpty()) {
            throw new InvalidRequestException("Part category cannot be empty.");
        }
        if (request.getPrice() == null) {
            throw new InvalidRequestException("Part price is required.");
        }
        if (request.getPrice() < 0) {
            throw new InvalidRequestException("Part price cannot be negative.");
        }
    }
}
