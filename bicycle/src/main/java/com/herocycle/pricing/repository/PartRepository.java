package com.herocycle.pricing.repository;

import com.herocycle.pricing.entity.Part;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartRepository extends JpaRepository<Part, Long> {
}