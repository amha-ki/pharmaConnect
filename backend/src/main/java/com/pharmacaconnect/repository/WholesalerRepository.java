package com.pharmacaconnect.repository;

import com.pharmacaconnect.entity.WholesalerEntity;
import com.pharmacaconnect.entity.VerificationStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WholesalerRepository extends JpaRepository<WholesalerEntity, Long> {
    Optional<WholesalerEntity> findByUserId(Long userId);
    List<WholesalerEntity> findByVerificationStatusOrderByIdAsc(VerificationStatus status);
    List<WholesalerEntity> findAllByOrderByIdAsc();
}
