package com.pharmacaconnect.repository;

import com.pharmacaconnect.entity.MedicineEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicineRepository extends JpaRepository<MedicineEntity, Long> {
    List<MedicineEntity> findByGenericNameIgnoreCase(String genericName);
}
