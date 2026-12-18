package com.pharmacaconnect.repository;

import com.pharmacaconnect.entity.PharmacyOrderEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PharmacyOrderRepository extends JpaRepository<PharmacyOrderEntity, Long> {
    boolean existsByListing_Id(Long listingId);
    List<PharmacyOrderEntity> findByPharmacy_User_IdOrderByCreatedAtDesc(Long userId);
    List<PharmacyOrderEntity> findByListing_Wholesaler_User_IdOrderByCreatedAtDesc(Long userId);
}
