package com.pharmacaconnect.repository;

import com.pharmacaconnect.entity.PharmacyEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PharmacyRepository extends JpaRepository<PharmacyEntity, Long> {
    Optional<PharmacyEntity> findByUserId(Long userId);
}
