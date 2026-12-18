package com.pharmacaconnect.service;

import com.pharmacaconnect.dto.AdminUserResponse;
import com.pharmacaconnect.dto.AdminUserStatusRequest;
import com.pharmacaconnect.entity.AccountStatus;
import com.pharmacaconnect.entity.UserEntity;
import com.pharmacaconnect.entity.UserRole;
import com.pharmacaconnect.entity.VerificationStatus;
import com.pharmacaconnect.exception.ForbiddenException;
import com.pharmacaconnect.exception.NotFoundException;
import com.pharmacaconnect.repository.UserRepository;
import com.pharmacaconnect.repository.WholesalerRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminUserManagementService {
    private final UserRepository users;
    private final WholesalerRepository wholesalers;

    public AdminUserManagementService(UserRepository users, WholesalerRepository wholesalers) {
        this.users = users;
        this.wholesalers = wholesalers;
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponse> listUsers(Long administratorId) {
        requireAdministrator(administratorId);
        return users.findAllByOrderByCreatedAtDesc().stream()
            .filter(user -> user.getRole() != UserRole.ADMINISTRATOR)
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public AdminUserResponse updateStatus(Long administratorId, Long userId, AdminUserStatusRequest request) {
        requireAdministrator(administratorId);
        UserEntity user = users.findById(userId)
            .orElseThrow(() -> new NotFoundException("User account not found"));
        if (user.getRole() == UserRole.ADMINISTRATOR) {
            throw new ForbiddenException("Administrator accounts cannot be blocked here");
        }

        if (request.blocked()) {
            if (request.reason() == null || request.reason().isBlank()) {
                throw new IllegalArgumentException("A reason is required when blocking an account");
            }
            user.setStatus(AccountStatus.SUSPENDED);
        } else if (user.getRole() == UserRole.WHOLESALER) {
            var wholesaler = wholesalers.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Wholesaler profile not found"));
            user.setStatus(switch (wholesaler.getVerificationStatus()) {
                case APPROVED -> AccountStatus.ACTIVE;
                case PENDING -> AccountStatus.PENDING;
                case REJECTED, SUSPENDED -> throw new IllegalArgumentException(
                    "This wholesaler must be approved before access can be restored"
                );
            });
        } else {
            user.setStatus(AccountStatus.ACTIVE);
        }

        return toResponse(users.save(user));
    }

    private UserEntity requireAdministrator(Long administratorId) {
        UserEntity administrator = users.findById(administratorId)
            .orElseThrow(() -> new NotFoundException("Administrator account not found"));
        if (administrator.getRole() != UserRole.ADMINISTRATOR
            || administrator.getStatus() != AccountStatus.ACTIVE) {
            throw new ForbiddenException("An active administrator account is required");
        }
        return administrator;
    }

    private AdminUserResponse toResponse(UserEntity user) {
        return new AdminUserResponse(
            user.getId(), user.getFullName(), user.getEmail(), user.getPhone(),
            user.getRole(), user.getStatus(), user.getCreatedAt()
        );
    }
}
