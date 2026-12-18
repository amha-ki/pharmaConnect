package com.pharmacaconnect.service;

import com.pharmacaconnect.dto.CreateListingRequest;
import com.pharmacaconnect.dto.ListingResponse;
import com.pharmacaconnect.dto.UpdateListingRequest;
import com.pharmacaconnect.entity.AccountStatus;
import com.pharmacaconnect.entity.ListingStatus;
import com.pharmacaconnect.entity.MedicineEntity;
import com.pharmacaconnect.entity.MedicineListingEntity;
import com.pharmacaconnect.entity.UserEntity;
import com.pharmacaconnect.entity.UserRole;
import com.pharmacaconnect.entity.VerificationStatus;
import com.pharmacaconnect.entity.WholesalerEntity;
import com.pharmacaconnect.exception.ForbiddenException;
import com.pharmacaconnect.exception.NotFoundException;
import com.pharmacaconnect.repository.MedicineListingRepository;
import com.pharmacaconnect.repository.MedicineRepository;
import com.pharmacaconnect.repository.PharmacyOrderRepository;
import com.pharmacaconnect.repository.UserRepository;
import com.pharmacaconnect.repository.WholesalerRepository;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListingService {
    private final UserRepository users;
    private final WholesalerRepository wholesalers;
    private final MedicineRepository medicines;
    private final PharmacyOrderRepository orders;
    private final MedicineListingRepository listings;

    public ListingService(
        UserRepository users,
        WholesalerRepository wholesalers,
        MedicineRepository medicines,
        PharmacyOrderRepository orders,
        MedicineListingRepository listings
    ) {
        this.users = users;
        this.wholesalers = wholesalers;
        this.medicines = medicines;
        this.orders = orders;
        this.listings = listings;
    }

    @Transactional
    public ListingResponse create(Long userId, CreateListingRequest request) {
        WholesalerEntity wholesaler = requireApprovedWholesaler(userId);
        validateListingValues(request.quantity(), request.currency(), request.expiryDate());

        MedicineEntity medicine = findOrCreateMedicine(request);
        MedicineListingEntity listing = new MedicineListingEntity();
        listing.setWholesaler(wholesaler);
        listing.setMedicine(medicine);
        listing.setQuantity(request.quantity());
        listing.setUnit(request.unit().trim());
        listing.setPrice(request.price());
        listing.setCurrency(request.currency().trim().toUpperCase());
        listing.setExpiryDate(request.expiryDate());
        listing.setDescription(request.description());
        listing.setStatus(ListingStatus.ACTIVE);
        listings.save(listing);
        return toResponse(listing);
    }

    @Transactional
    public ListingResponse update(Long userId, Long listingId, UpdateListingRequest request) {
        WholesalerEntity wholesaler = requireApprovedWholesaler(userId);
        MedicineListingEntity listing = requireOwnedListing(wholesaler, listingId);
        validateListingValues(request.quantity(), request.currency(), request.expiryDate());

        listing.setMedicine(findOrCreateMedicine(
            request.genericName(), request.brandName(), request.strength(),
            request.dosageForm(), request.manufacturer()
        ));
        listing.setQuantity(request.quantity());
        listing.setUnit(request.unit().trim());
        listing.setPrice(request.price());
        listing.setCurrency(request.currency().trim().toUpperCase());
        listing.setExpiryDate(request.expiryDate());
        listing.setDescription(request.description());
        listing.setStatus(request.status());
        return toResponse(listings.save(listing));
    }

    @Transactional
    public ListingResponse changeStatus(Long userId, Long listingId, ListingStatus status) {
        WholesalerEntity wholesaler = requireApprovedWholesaler(userId);
        MedicineListingEntity listing = requireOwnedListing(wholesaler, listingId);
        listing.setStatus(status);
        return toResponse(listings.save(listing));
    }

    @Transactional
    public void delete(Long userId, Long listingId) {
        WholesalerEntity wholesaler = requireApprovedWholesaler(userId);
        MedicineListingEntity listing = requireOwnedListing(wholesaler, listingId);
        if (orders.existsByListing_Id(listingId)) {
            listing.setStatus(ListingStatus.REMOVED);
            listings.save(listing);
        } else {
            listings.delete(listing);
        }
    }

    @Transactional(readOnly = true)
    public List<ListingResponse> ownListings(Long userId) {
        WholesalerEntity wholesaler = requireApprovedWholesaler(userId);
        return listings.findByWholesalerIdOrderByUpdatedAtDesc(wholesaler.getId())
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public Page<ListingResponse> browse(
        String search,
        String genericName,
        String brandName,
        String strength,
        String dosageForm,
        String location,
        Pageable pageable
    ) {
        Specification<MedicineListingEntity> specification = Specification
            .where(statusActive())
            .and(expiryNotPast())
            .and(wholesalerApprovedAndActive());

        if (hasText(search)) {
            specification = specification.and(searchMedicine(search));
        }
        if (hasText(genericName)) {
            specification = specification.and(genericNameContains(genericName));
        }
        if (hasText(brandName)) {
            specification = specification.and(brandNameContains(brandName));
        }
        if (hasText(strength)) {
            specification = specification.and(strengthEquals(strength));
        }
        if (hasText(dosageForm)) {
            specification = specification.and(dosageFormEquals(dosageForm));
        }
        if (hasText(location)) {
            specification = specification.and(locationContains(location));
        }

        return listings.findAll(specification, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ListingResponse detail(Long listingId) {
        MedicineListingEntity listing = listings.findById(listingId)
            .orElseThrow(() -> new NotFoundException("Listing not found"));
        if (listing.getStatus() != ListingStatus.ACTIVE
            || listing.getExpiryDate().isBefore(LocalDate.now())
            || listing.getWholesaler().getVerificationStatus() != VerificationStatus.APPROVED
            || listing.getWholesaler().getUser().getStatus() != AccountStatus.ACTIVE) {
            throw new NotFoundException("Listing is not currently available");
        }
        return toResponse(listing);
    }

    private Specification<MedicineListingEntity> statusActive() {
        return (root, query, builder) ->
            builder.equal(root.get("status"), ListingStatus.ACTIVE);
    }

    private Specification<MedicineListingEntity> expiryNotPast() {
        return (root, query, builder) ->
            builder.greaterThanOrEqualTo(root.get("expiryDate"), LocalDate.now());
    }

    private Specification<MedicineListingEntity> wholesalerApprovedAndActive() {
        return (root, query, builder) -> builder.and(
            builder.equal(root.get("wholesaler").get("verificationStatus"), VerificationStatus.APPROVED),
            builder.equal(root.get("wholesaler").get("user").get("status"), AccountStatus.ACTIVE)
        );
    }

    private Specification<MedicineListingEntity> searchMedicine(String value) {
        String pattern = "%" + value.trim().toLowerCase() + "%";
        return (root, query, builder) -> builder.or(
            builder.like(builder.lower(root.get("medicine").get("genericName")), pattern),
            builder.like(builder.lower(root.get("medicine").get("brandName")), pattern)
        );
    }

    private Specification<MedicineListingEntity> genericNameContains(String value) {
        String pattern = "%" + value.trim().toLowerCase() + "%";
        return (root, query, builder) ->
            builder.like(builder.lower(root.get("medicine").get("genericName")), pattern);
    }

    private Specification<MedicineListingEntity> brandNameContains(String value) {
        String pattern = "%" + value.trim().toLowerCase() + "%";
        return (root, query, builder) ->
            builder.like(builder.lower(root.get("medicine").get("brandName")), pattern);
    }

    private Specification<MedicineListingEntity> strengthEquals(String value) {
        return (root, query, builder) ->
            builder.equal(builder.lower(root.get("medicine").get("strength")), value.trim().toLowerCase());
    }

    private Specification<MedicineListingEntity> dosageFormEquals(String value) {
        return (root, query, builder) ->
            builder.equal(builder.lower(root.get("medicine").get("dosageForm")), value.trim().toLowerCase());
    }

    private Specification<MedicineListingEntity> locationContains(String value) {
        String pattern = "%" + value.trim().toLowerCase() + "%";
        return (root, query, builder) ->
            builder.like(builder.lower(root.get("wholesaler").get("address")), pattern);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private WholesalerEntity requireApprovedWholesaler(Long userId) {
        UserEntity user = users.findById(userId)
            .orElseThrow(() -> new NotFoundException("User not found"));
        if (user.getRole() != UserRole.WHOLESALER) {
            throw new ForbiddenException("Wholesaler role is required");
        }
        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new ForbiddenException("Wholesaler account is not active");
        }

        WholesalerEntity wholesaler = wholesalers.findByUserId(userId)
            .orElseThrow(() -> new ForbiddenException("Wholesaler profile not found"));
        if (wholesaler.getVerificationStatus() != VerificationStatus.APPROVED) {
            throw new ForbiddenException("Wholesaler account is awaiting approval");
        }
        return wholesaler;
    }

    private MedicineListingEntity requireOwnedListing(
        WholesalerEntity wholesaler,
        Long listingId
    ) {
        MedicineListingEntity listing = listings.findById(listingId)
            .orElseThrow(() -> new NotFoundException("Listing not found"));
        if (!Objects.equals(listing.getWholesaler().getId(), wholesaler.getId())) {
            throw new ForbiddenException("You may only manage your own listings");
        }
        return listing;
    }

    private MedicineEntity findOrCreateMedicine(CreateListingRequest request) {
        return findOrCreateMedicine(request.genericName(), request.brandName(), request.strength(), request.dosageForm(), request.manufacturer());
    }

    private MedicineEntity findOrCreateMedicine(
        String suppliedGenericName,
        String suppliedBrandName,
        String suppliedStrength,
        String suppliedDosageForm,
        String suppliedManufacturer
    ) {
        String genericName = suppliedGenericName.trim();
        String brandName = normalize(suppliedBrandName);
        String strength = normalize(suppliedStrength);
        String dosageForm = normalize(suppliedDosageForm);

        for (MedicineEntity candidate : medicines.findByGenericNameIgnoreCase(genericName)) {
            if (equalsIgnoreCase(candidate.getBrandName(), brandName)
                && equalsIgnoreCase(candidate.getStrength(), strength)
                && equalsIgnoreCase(candidate.getDosageForm(), dosageForm)) {
                return candidate;
            }
        }

        MedicineEntity medicine = new MedicineEntity();
        medicine.setGenericName(genericName);
        medicine.setBrandName(brandName);
        medicine.setStrength(strength);
        medicine.setDosageForm(dosageForm);
        medicine.setManufacturer(normalize(suppliedManufacturer));
        return medicines.save(medicine);
    }

    private void validateListingValues(BigDecimal quantity, String currency, LocalDate expiryDate) {
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        if (currency == null || !currency.trim().matches("[A-Za-z]{3}")) {
            throw new IllegalArgumentException("Currency must contain a three-letter code");
        }
        if (expiryDate == null || !expiryDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Expiry date must be in the future");
        }
    }

    private ListingResponse toResponse(MedicineListingEntity listing) {
        MedicineEntity medicine = listing.getMedicine();
        WholesalerEntity wholesaler = listing.getWholesaler();
        return new ListingResponse(
            listing.getId(),
            wholesaler.getId(),
            wholesaler.getCompanyName(),
            medicine.getGenericName(),
            medicine.getBrandName(),
            medicine.getStrength(),
            medicine.getDosageForm(),
            medicine.getManufacturer(),
            listing.getQuantity(),
            listing.getUnit(),
            listing.getPrice(),
            listing.getCurrency(),
            listing.getExpiryDate(),
            listing.getDescription(),
            listing.getStatus(),
            listing.getUpdatedAt()
        );
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private boolean equalsIgnoreCase(String first, String second) {
        if (first == null || second == null) {
            return first == second;
        }
        return first.equalsIgnoreCase(second);
    }
}
