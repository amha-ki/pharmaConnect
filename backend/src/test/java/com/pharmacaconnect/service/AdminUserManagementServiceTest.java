package com.pharmacaconnect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pharmacaconnect.dto.AdminUserStatusRequest;
import com.pharmacaconnect.entity.AccountStatus;
import com.pharmacaconnect.entity.UserEntity;
import com.pharmacaconnect.entity.UserRole;
import com.pharmacaconnect.entity.VerificationStatus;
import com.pharmacaconnect.entity.WholesalerEntity;
import com.pharmacaconnect.exception.ForbiddenException;
import com.pharmacaconnect.repository.UserRepository;
import com.pharmacaconnect.repository.WholesalerRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdminUserManagementServiceTest {
    @Mock private UserRepository users;
    @Mock private WholesalerRepository wholesalers;
    @InjectMocks private AdminUserManagementService service;

    @Test
    void userListExcludesEveryAdministrator() {
        UserEntity admin = user(5L, UserRole.ADMINISTRATOR, AccountStatus.ACTIVE);
        UserEntity pharmacy = user(6L, UserRole.PHARMACY_OWNER, AccountStatus.ACTIVE);
        UserEntity wholesaler = user(7L, UserRole.WHOLESALER, AccountStatus.PENDING);
        when(users.findById(5L)).thenReturn(Optional.of(admin));
        when(users.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(admin, pharmacy, wholesaler));

        var result = service.listUsers(5L);

        assertEquals(2, result.size());
        assertEquals(List.of(UserRole.PHARMACY_OWNER, UserRole.WHOLESALER),
            result.stream().map(item -> item.role()).toList());
    }

    @Test
    void blockingRequiresReasonAndDoesNotSaveWithoutOne() {
        when(users.findById(5L)).thenReturn(Optional.of(user(5L, UserRole.ADMINISTRATOR, AccountStatus.ACTIVE)));
        when(users.findById(6L)).thenReturn(Optional.of(user(6L, UserRole.PHARMACY_OWNER, AccountStatus.ACTIVE)));

        assertThrows(IllegalArgumentException.class,
            () -> service.updateStatus(5L, 6L, new AdminUserStatusRequest(true, "  ")));
        verify(users, never()).save(any(UserEntity.class));
    }

    @Test
    void adminCannotBlockAdministratorEvenWhenCallingEndpointDirectly() {
        when(users.findById(5L)).thenReturn(Optional.of(user(5L, UserRole.ADMINISTRATOR, AccountStatus.ACTIVE)));
        when(users.findById(9L)).thenReturn(Optional.of(user(9L, UserRole.ADMINISTRATOR, AccountStatus.ACTIVE)));

        assertThrows(ForbiddenException.class,
            () -> service.updateStatus(5L, 9L, new AdminUserStatusRequest(true, "Reason")));
        verify(users, never()).save(any(UserEntity.class));
    }

    @Test
    void pharmacyOwnerCanBeBlockedAndRestored() {
        UserEntity pharmacy = user(6L, UserRole.PHARMACY_OWNER, AccountStatus.ACTIVE);
        when(users.findById(5L)).thenReturn(Optional.of(user(5L, UserRole.ADMINISTRATOR, AccountStatus.ACTIVE)));
        when(users.findById(6L)).thenReturn(Optional.of(pharmacy));
        when(users.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals(AccountStatus.SUSPENDED,
            service.updateStatus(5L, 6L, new AdminUserStatusRequest(true, "Repeated inaccurate listings")).status());
        assertEquals(AccountStatus.ACTIVE,
            service.updateStatus(5L, 6L, new AdminUserStatusRequest(false, null)).status());
    }

    @Test
    void restoreForWholesalerFollowsVerificationState() {
        UserEntity wholesalerUser = user(7L, UserRole.WHOLESALER, AccountStatus.SUSPENDED);
        WholesalerEntity profile = new WholesalerEntity();
        profile.setUser(wholesalerUser);
        profile.setVerificationStatus(VerificationStatus.PENDING);
        when(users.findById(5L)).thenReturn(Optional.of(user(5L, UserRole.ADMINISTRATOR, AccountStatus.ACTIVE)));
        when(users.findById(7L)).thenReturn(Optional.of(wholesalerUser));
        when(wholesalers.findByUserId(7L)).thenReturn(Optional.of(profile));
        when(users.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals(AccountStatus.PENDING,
            service.updateStatus(5L, 7L, new AdminUserStatusRequest(false, null)).status());

        profile.setVerificationStatus(VerificationStatus.REJECTED);
        wholesalerUser.setStatus(AccountStatus.SUSPENDED);
        assertThrows(IllegalArgumentException.class,
            () -> service.updateStatus(5L, 7L, new AdminUserStatusRequest(false, null)));
    }

    private UserEntity user(Long id, UserRole role, AccountStatus status) {
        UserEntity user = new UserEntity();
        user.setId(id);
        user.setFullName("Test User");
        user.setEmail("user" + id + "@example.com");
        user.setRole(role);
        user.setStatus(status);
        return user;
    }
}
