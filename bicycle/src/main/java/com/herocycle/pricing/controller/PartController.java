package com.herocycle.pricing.controller;

import com.herocycle.pricing.dto.PartRequest;
import com.herocycle.pricing.entity.Part;
import com.herocycle.pricing.service.PartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parts")
@RequiredArgsConstructor
@CrossOrigin("*")
public class PartController {

    private final PartService service;

    @PostMapping
    public Part save(@RequestBody PartRequest request){
        return service.savePart(request);
    }

    @GetMapping
    public List<Part> getAll(){
        return service.getAllParts();
    }

    @GetMapping("/{id}")
    public Part getOne(@PathVariable Long id){
        return service.getPart(id);
    }

    @PutMapping("/{id}")
    public Part update(@PathVariable Long id,
                       @RequestBody PartRequest request){
        return service.updatePart(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){

        service.deletePart(id);

        return ResponseEntity.noContent().build();
    }
}
