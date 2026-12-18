package com.pharmacaconnect.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pharmacaconnect.dto.CreateListingRequest;
import com.pharmacaconnect.entity.AccountStatus;
import com.pharmacaconnect.entity.ListingStatus;
import com.pharmacaconnect.entity.MedicineListingEntity;
import com.pharmacaconnect.entity.UserEntity;
import com.pharmacaconnect.entity.UserRole;
import com.pharmacaconnect.entity.VerificationStatus;
import com.pharmacaconnect.entity.WholesalerEntity;
import com.pharmacaconnect.exception.ForbiddenException;
import com.pharmacaconnect.repository.MedicineListingRepository;
import com.pharmacaconnect.repository.MedicineRepository;
import com.pharmacaconnect.repository.PharmacyOrderRepository;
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
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ListingServiceTest {
    @Mock
    private UserRepository users;
    @Mock
    private WholesalerRepository wholesalers;
    @Mock
    private MedicineRepository medicines;
    @Mock
    private PharmacyOrderRepository orders;
    @Mock
    private MedicineListingRepository listings;
    @InjectMocks
    private ListingService service;

    @Test
    void pendingWholesalerCannotCreateListing() {
        UserEntity account = new UserEntity();
        account.setId(1L);
        account.setRole(UserRole.WHOLESALER);
        account.setStatus(AccountStatus.PENDING);

        when(users.findById(1L)).thenReturn(Optional.of(account));

        CreateListingRequest request = new CreateListingRequest(
            "Paracetamol", null, "500 mg", "Tablet", null,
            BigDecimal.TEN, "boxes", BigDecimal.ONE, "ETB",
            LocalDate.now().plusMonths(6), null
        );

        assertThrows(ForbiddenException.class, () -> service.create(1L, request));
        verify(medicines, never()).findByGenericNameIgnoreCase("Paracetamol");
        verify(listings, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void wholesalerCannotChangeAnotherWholesalersListing() {
        UserEntity account = new UserEntity();
        account.setId(1L);
        account.setRole(UserRole.WHOLESALER);
        account.setStatus(AccountStatus.ACTIVE);

        WholesalerEntity requester = new WholesalerEntity();
        ReflectionTestUtils.setField(requester, "id", 10L);
        requester.setUser(account);
        requester.setVerificationStatus(VerificationStatus.APPROVED);

        WholesalerEntity otherOwner = new WholesalerEntity();
        ReflectionTestUtils.setField(otherOwner, "id", 11L);
        MedicineListingEntity listing = new MedicineListingEntity();
        listing.setWholesaler(otherOwner);
        listing.setStatus(ListingStatus.ACTIVE);

        when(users.findById(1L)).thenReturn(Optional.of(account));
        when(wholesalers.findByUserId(1L)).thenReturn(Optional.of(requester));
        when(listings.findById(20L)).thenReturn(Optional.of(listing));

        assertThrows(
            ForbiddenException.class,
            () -> service.changeStatus(1L, 20L, ListingStatus.UNAVAILABLE)
        );
        verify(listings, never()).save(listing);
    }
}
