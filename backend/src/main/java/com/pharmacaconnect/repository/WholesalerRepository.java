package com.pharmacaconnect.repository;

import com.pharmacaconnect.entity.WholesalerEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WholesalerRepository extends JpaRepository<WholesalerEntity, Long> {
    Optional<WholesalerEntity> findByUserId(Long userId);
}
