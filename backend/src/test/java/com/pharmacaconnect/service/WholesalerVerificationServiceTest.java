package com.pharmacaconnect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pharmacaconnect.dto.VerificationDecisionRequest;
import com.pharmacaconnect.entity.AccountStatus;
import com.pharmacaconnect.entity.UserEntity;
import com.pharmacaconnect.entity.UserRole;
import com.pharmacaconnect.entity.VerificationStatus;
import com.pharmacaconnect.entity.WholesalerEntity;
import com.pharmacaconnect.exception.ForbiddenException;
import com.pharmacaconnect.repository.UserRepository;
import com.pharmacaconnect.repository.WholesalerRepository;
import com.pharmacaconnect.repository.WholesalerVerificationEventRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WholesalerVerificationServiceTest {
    @Mock
    private UserRepository users;
    @Mock
    private WholesalerRepository wholesalers;
    @Mock
    private WholesalerVerificationEventRepository events;
    @InjectMocks
    private WholesalerVerificationService service;

    @Test
    void approvalActivatesWholesalerAndRecordsAuditEvent() {
        UserEntity administrator = activeAdministrator();
        when(users.findById(5L)).thenReturn(Optional.of(administrator));
        UserEntity account = new UserEntity();
        account.setId(7L);
        account.setRole(UserRole.WHOLESALER);
        account.setStatus(AccountStatus.PENDING);

        WholesalerEntity wholesaler = new WholesalerEntity();
        wholesaler.setUser(account);
        wholesaler.setCompanyName("Test Wholesale");
        wholesaler.setVerificationStatus(VerificationStatus.PENDING);
        when(wholesalers.findById(9L)).thenReturn(Optional.of(wholesaler));

        service.decide(
            5L,
            9L,
            new VerificationDecisionRequest(VerificationStatus.APPROVED, null)
        );

        assertEquals(VerificationStatus.APPROVED, wholesaler.getVerificationStatus());
        assertEquals(AccountStatus.ACTIVE, account.getStatus());
        verify(users).save(account);
        verify(wholesalers).save(wholesaler);
        verify(events).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void rejectsNonAdministratorBeforeChangingApplication() {
        UserEntity pharmacyOwner = new UserEntity();
        pharmacyOwner.setRole(UserRole.PHARMACY_OWNER);
        pharmacyOwner.setStatus(AccountStatus.ACTIVE);
        when(users.findById(8L)).thenReturn(Optional.of(pharmacyOwner));

        assertThrows(
            ForbiddenException.class,
            () -> service.pendingApplications(8L)
        );
    }

    @Test
    void rejectionRequiresARecordedReason() {
        when(users.findById(5L)).thenReturn(Optional.of(activeAdministrator()));
        assertThrows(
            IllegalArgumentException.class,
            () -> service.decide(
                5L,
                9L,
                new VerificationDecisionRequest(VerificationStatus.REJECTED, " ")
            )
        );
    }

    private UserEntity activeAdministrator() {
        UserEntity administrator = new UserEntity();
        administrator.setId(5L);
        administrator.setRole(UserRole.ADMINISTRATOR);
        administrator.setStatus(AccountStatus.ACTIVE);
        return administrator;
    }
}
