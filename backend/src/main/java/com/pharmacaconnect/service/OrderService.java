package com.pharmacaconnect.service;

import com.pharmacaconnect.dto.CreateOrderRequest;
import com.pharmacaconnect.dto.OrderResponse;
import com.pharmacaconnect.entity.AccountStatus;
import com.pharmacaconnect.entity.ListingStatus;
import com.pharmacaconnect.entity.OrderStatus;
import com.pharmacaconnect.entity.PharmacyOrderEntity;
import com.pharmacaconnect.entity.UserEntity;
import com.pharmacaconnect.entity.UserRole;
import com.pharmacaconnect.entity.VerificationStatus;
import com.pharmacaconnect.exception.ForbiddenException;
import com.pharmacaconnect.exception.NotFoundException;
import com.pharmacaconnect.repository.MedicineListingRepository;
import com.pharmacaconnect.repository.PharmacyOrderRepository;
import com.pharmacaconnect.repository.PharmacyRepository;
import com.pharmacaconnect.repository.UserRepository;
import com.pharmacaconnect.repository.WholesalerRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final UserRepository users;
    private final PharmacyRepository pharmacies;
    private final WholesalerRepository wholesalers;
    private final MedicineListingRepository listings;
    private final PharmacyOrderRepository orders;

    public OrderService(
        UserRepository users,
        PharmacyRepository pharmacies,
        WholesalerRepository wholesalers,
        MedicineListingRepository listings,
        PharmacyOrderRepository orders
    ) {
        this.users = users;
        this.pharmacies = pharmacies;
        this.wholesalers = wholesalers;
        this.listings = listings;
        this.orders = orders;
    }

    @Transactional
    public OrderResponse place(Long userId, CreateOrderRequest request) {
        UserEntity user = requireActiveRole(userId, UserRole.PHARMACY_OWNER);
        var pharmacy = pharmacies.findByUserId(user.getId())
            .orElseThrow(() -> new NotFoundException("Pharmacy profile not found"));
        var listing = listings.findById(request.listingId())
            .orElseThrow(() -> new NotFoundException("Listing not found"));
        if (listing.getStatus() != ListingStatus.ACTIVE
            || listing.getExpiryDate().isBefore(LocalDate.now())
            || listing.getWholesaler().getVerificationStatus() != VerificationStatus.APPROVED
            || listing.getWholesaler().getUser().getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("This listing is no longer available for order requests");
        }
        if (request.quantity().compareTo(listing.getQuantity()) > 0) {
            throw new IllegalArgumentException("Requested quantity exceeds the quantity currently shown on the listing");
        }

        PharmacyOrderEntity order = new PharmacyOrderEntity();
        order.setPharmacy(pharmacy);
        order.setListing(listing);
        order.setGenericName(listing.getMedicine().getGenericName());
        order.setBrandName(listing.getMedicine().getBrandName());
        order.setStrength(listing.getMedicine().getStrength());
        order.setQuantity(request.quantity());
        order.setUnit(listing.getUnit());
        order.setUnitPrice(listing.getPrice());
        order.setCurrency(listing.getCurrency());
        order.setNotes(normalize(request.notes()));
        order.setStatus(OrderStatus.PENDING);
        return toResponse(orders.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> mine(Long userId) {
        UserEntity user = users.findById(userId)
            .orElseThrow(() -> new NotFoundException("User not found"));
        if (user.getStatus() != AccountStatus.ACTIVE
            && !(user.getRole() == UserRole.WHOLESALER && user.getStatus() == AccountStatus.PENDING)) {
            throw new ForbiddenException("Account is not active");
        }
        return switch (user.getRole()) {
            case PHARMACY_OWNER -> orders.findByPharmacy_User_IdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).toList();
            case WHOLESALER -> orders.findByListing_Wholesaler_User_IdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).toList();
            default -> throw new ForbiddenException("This role does not have order access");
        };
    }

    @Transactional
    public OrderResponse decide(Long userId, Long orderId, OrderStatus status) {
        requireApprovedWholesaler(userId);
        if (status != OrderStatus.ACCEPTED && status != OrderStatus.REJECTED) {
            throw new IllegalArgumentException("Wholesalers can accept or reject a pending order");
        }
        PharmacyOrderEntity order = orders.findById(orderId)
            .orElseThrow(() -> new NotFoundException("Order not found"));
        if (!Objects.equals(order.getListing().getWholesaler().getUser().getId(), userId)) {
            throw new ForbiddenException("You may only respond to orders for your listings");
        }
        requirePending(order);
        order.setStatus(status);
        return toResponse(orders.save(order));
    }

    @Transactional
    public OrderResponse cancel(Long userId, Long orderId) {
        requireActiveRole(userId, UserRole.PHARMACY_OWNER);
        PharmacyOrderEntity order = orders.findById(orderId)
            .orElseThrow(() -> new NotFoundException("Order not found"));
        if (!Objects.equals(order.getPharmacy().getUser().getId(), userId)) {
            throw new ForbiddenException("You may only cancel your own orders");
        }
        requirePending(order);
        order.setStatus(OrderStatus.CANCELLED);
        return toResponse(orders.save(order));
    }

    private UserEntity requireActiveRole(Long userId, UserRole role) {
        UserEntity user = users.findById(userId)
            .orElseThrow(() -> new NotFoundException("User not found"));
        if (user.getRole() != role || user.getStatus() != AccountStatus.ACTIVE) {
            throw new ForbiddenException("An active " + role.name().toLowerCase().replace('_', ' ') + " account is required");
        }
        return user;
    }

    private void requireApprovedWholesaler(Long userId) {
        UserEntity user = requireActiveRole(userId, UserRole.WHOLESALER);
        var wholesaler = wholesalers.findByUserId(user.getId())
            .orElseThrow(() -> new ForbiddenException("Wholesaler profile not found"));
        if (wholesaler.getVerificationStatus() != VerificationStatus.APPROVED) {
            throw new ForbiddenException("An approved wholesaler account is required");
        }
    }

    private void requirePending(PharmacyOrderEntity order) {
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("Only pending orders can be changed");
        }
    }

    private OrderResponse toResponse(PharmacyOrderEntity order) {
        var pharmacy = order.getPharmacy();
        var pharmacyUser = pharmacy.getUser();
        var wholesaler = order.getListing().getWholesaler();
        var wholesalerUser = wholesaler.getUser();
        boolean accepted = order.getStatus() == OrderStatus.ACCEPTED;
        return new OrderResponse(
            order.getId(), order.getListing().getId(), order.getGenericName(),
            order.getBrandName(), order.getStrength(), order.getQuantity(),
            order.getUnit(), order.getUnitPrice(), order.getCurrency(),
            order.getStatus(), pharmacy.getPharmacyName(), pharmacyUser.getFullName(),
            accepted ? pharmacyUser.getEmail() : null,
            accepted ? pharmacyUser.getPhone() : null,
            wholesaler.getCompanyName(),
            accepted ? wholesalerUser.getEmail() : null,
            accepted ? wholesalerUser.getPhone() : null,
            order.getNotes(),
            order.getCreatedAt(), order.getUpdatedAt()
        );
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
