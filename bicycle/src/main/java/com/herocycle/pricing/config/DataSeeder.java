package com.herocycle.pricing.config;

import com.herocycle.pricing.entity.Part;
import com.herocycle.pricing.repository.PartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final PartRepository repository;

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        repository.saveAll(List.of(
                new Part(null, "Steel Frame", "Frame", 1800.0),
                new Part(null, "Aluminium Frame", "Frame", 3200.0),
                new Part(null, "Single Speed Gear Set", "Gear", 950.0),
                new Part(null, "7-Speed Gear Set", "Gear", 2400.0),
                new Part(null, "City Tyre", "Tyre", 250.0),
                new Part(null, "Mountain Tyre", "Tyre", 420.0),
                new Part(null, "Basic Saddle", "Accessories", 180.0),
                new Part(null, "LED Light Kit", "Accessories", 360.0)
        ));
    }
}
