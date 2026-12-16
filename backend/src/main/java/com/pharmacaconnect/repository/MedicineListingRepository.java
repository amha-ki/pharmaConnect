package com.pharmacaconnect.repository;

import com.pharmacaconnect.entity.MedicineListingEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MedicineListingRepository
    extends JpaRepository<MedicineListingEntity, Long>, JpaSpecificationExecutor<MedicineListingEntity> {
    List<MedicineListingEntity> findByWholesalerIdOrderByUpdatedAtDesc(Long wholesalerId);
}
