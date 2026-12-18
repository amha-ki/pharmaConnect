package com.pharmacaconnect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pharmacaconnect.dto.CreateOrderRequest;
import com.pharmacaconnect.entity.AccountStatus;
import com.pharmacaconnect.entity.MedicineEntity;
import com.pharmacaconnect.entity.MedicineListingEntity;
import com.pharmacaconnect.entity.OrderStatus;
import com.pharmacaconnect.entity.PharmacyEntity;
import com.pharmacaconnect.entity.PharmacyOrderEntity;
import com.pharmacaconnect.entity.UserEntity;
import com.pharmacaconnect.entity.UserRole;
import com.pharmacaconnect.entity.VerificationStatus;
import com.pharmacaconnect.entity.WholesalerEntity;
import com.pharmacaconnect.exception.ForbiddenException;
import com.pharmacaconnect.repository.MedicineListingRepository;
import com.pharmacaconnect.repository.PharmacyOrderRepository;
import com.pharmacaconnect.repository.PharmacyRepository;
import com.pharmacaconnect.repository.UserRepository;
import com.pharmacaconnect.repository.WholesalerRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock private UserRepository users;
    @Mock private PharmacyRepository pharmacies;
    @Mock private WholesalerRepository wholesalers;
    @Mock private MedicineListingRepository listings;
    @Mock private PharmacyOrderRepository orders;
    @InjectMocks private OrderService service;

    @Test
    void placingRequestSnapshotsListingAndKeepsContactsPrivateUntilAcceptance() {
        UserEntity pharmacyOwner = user(1L, UserRole.PHARMACY_OWNER, AccountStatus.ACTIVE, "buyer@example.com");
        PharmacyEntity pharmacy = new PharmacyEntity();
        pharmacy.setUser(pharmacyOwner);
        pharmacy.setPharmacyName("Green Pharmacy");

        UserEntity wholesalerUser = user(2L, UserRole.WHOLESALER, AccountStatus.ACTIVE, "seller@example.com");
        WholesalerEntity wholesaler = new WholesalerEntity();
        wholesaler.setUser(wholesalerUser);
        wholesaler.setCompanyName("Reliable Wholesale");
        wholesaler.setVerificationStatus(VerificationStatus.APPROVED);

        MedicineEntity medicine = new MedicineEntity();
        medicine.setGenericName("Paracetamol");
        medicine.setBrandName("Relief");
        medicine.setStrength("500 mg");
        MedicineListingEntity listing = new MedicineListingEntity();
        listing.setWholesaler(wholesaler);
        listing.setMedicine(medicine);
        listing.setQuantity(new BigDecimal("20.00"));
        listing.setUnit("boxes");
        listing.setPrice(new BigDecimal("125.50"));
        listing.setCurrency("ETB");
        listing.setExpiryDate(LocalDate.now().plusMonths(6));
        listing.setStatus(com.pharmacaconnect.entity.ListingStatus.ACTIVE);

        when(users.findById(1L)).thenReturn(Optional.of(pharmacyOwner));
        when(pharmacies.findByUserId(1L)).thenReturn(Optional.of(pharmacy));
        when(listings.findById(10L)).thenReturn(Optional.of(listing));
        when(orders.save(any(PharmacyOrderEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.place(1L, new CreateOrderRequest(10L, new BigDecimal("3.00"), "Call first"));

        assertEquals(OrderStatus.PENDING, response.status());
        assertEquals("Paracetamol", response.genericName());
        assertEquals(new BigDecimal("125.50"), response.unitPrice());
        assertEquals("Call first", response.notes());
        assertNull(response.pharmacyEmail());
        assertNull(response.wholesalerEmail());
        assertEquals(new BigDecimal("20.00"), listing.getQuantity(), "An order request must not decrement advertised quantity");
        verify(orders).save(any(PharmacyOrderEntity.class));
    }

    @Test
    void requestCannotExceedAdvertisedQuantity() {
        UserEntity pharmacyOwner = user(1L, UserRole.PHARMACY_OWNER, AccountStatus.ACTIVE, "buyer@example.com");
        MedicineListingEntity listing = activeListing();
        listing.setQuantity(new BigDecimal("2.00"));
        when(users.findById(1L)).thenReturn(Optional.of(pharmacyOwner));
        when(pharmacies.findByUserId(1L)).thenReturn(Optional.of(new PharmacyEntity()));
        when(listings.findById(10L)).thenReturn(Optional.of(listing));

        assertThrows(IllegalArgumentException.class,
            () -> service.place(1L, new CreateOrderRequest(10L, new BigDecimal("3.00"), null)));
        verify(orders, never()).save(any(PharmacyOrderEntity.class));
    }

    @Test
    void wholesalerCannotRespondToAnotherSuppliersOrder() {
        UserEntity requester = user(2L, UserRole.WHOLESALER, AccountStatus.ACTIVE, "requester@example.com");
        WholesalerEntity requesterProfile = new WholesalerEntity();
        requesterProfile.setUser(requester);
        requesterProfile.setVerificationStatus(VerificationStatus.APPROVED);

        UserEntity owner = user(3L, UserRole.WHOLESALER, AccountStatus.ACTIVE, "owner@example.com");
        WholesalerEntity ownerProfile = new WholesalerEntity();
        ownerProfile.setUser(owner);
        MedicineListingEntity listing = new MedicineListingEntity();
        listing.setWholesaler(ownerProfile);
        PharmacyOrderEntity order = new PharmacyOrderEntity();
        order.setListing(listing);
        order.setStatus(OrderStatus.PENDING);

        when(users.findById(2L)).thenReturn(Optional.of(requester));
        when(wholesalers.findByUserId(2L)).thenReturn(Optional.of(requesterProfile));
        when(orders.findById(30L)).thenReturn(Optional.of(order));

        assertThrows(ForbiddenException.class, () -> service.decide(2L, 30L, OrderStatus.ACCEPTED));
        verify(orders, never()).save(any(PharmacyOrderEntity.class));
    }

    @Test
    void acceptedRequestCannotBeCancelledAgain() {
        UserEntity pharmacyOwner = user(1L, UserRole.PHARMACY_OWNER, AccountStatus.ACTIVE, "buyer@example.com");
        PharmacyEntity pharmacy = new PharmacyEntity();
        pharmacy.setUser(pharmacyOwner);
        PharmacyOrderEntity order = new PharmacyOrderEntity();
        order.setPharmacy(pharmacy);
        order.setStatus(OrderStatus.ACCEPTED);
        when(users.findById(1L)).thenReturn(Optional.of(pharmacyOwner));
        when(orders.findById(30L)).thenReturn(Optional.of(order));

        assertThrows(IllegalStateException.class, () -> service.cancel(1L, 30L));
        verify(orders, never()).save(any(PharmacyOrderEntity.class));
    }

    private MedicineListingEntity activeListing() {
        UserEntity wholesalerUser = user(2L, UserRole.WHOLESALER, AccountStatus.ACTIVE, "seller@example.com");
        WholesalerEntity wholesaler = new WholesalerEntity();
        wholesaler.setUser(wholesalerUser);
        wholesaler.setVerificationStatus(VerificationStatus.APPROVED);
        MedicineListingEntity listing = new MedicineListingEntity();
        listing.setWholesaler(wholesaler);
        listing.setMedicine(new MedicineEntity());
        listing.setQuantity(new BigDecimal("10.00"));
        listing.setExpiryDate(LocalDate.now().plusMonths(6));
        listing.setStatus(com.pharmacaconnect.entity.ListingStatus.ACTIVE);
        return listing;
    }

    private UserEntity user(Long id, UserRole role, AccountStatus status, String email) {
        UserEntity user = new UserEntity();
        user.setId(id);
        user.setRole(role);
        user.setStatus(status);
        user.setEmail(email);
        user.setFullName("Test User");
        return user;
    }
}
