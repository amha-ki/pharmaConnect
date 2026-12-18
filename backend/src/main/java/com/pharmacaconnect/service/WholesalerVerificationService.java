package com.pharmacaconnect.service;

import com.pharmacaconnect.dto.PendingWholesalerResponse;
import com.pharmacaconnect.dto.VerificationDecisionRequest;
import com.pharmacaconnect.entity.AccountStatus;
import com.pharmacaconnect.entity.UserEntity;
import com.pharmacaconnect.entity.UserRole;
import com.pharmacaconnect.entity.VerificationStatus;
import com.pharmacaconnect.entity.WholesalerEntity;
import com.pharmacaconnect.entity.WholesalerVerificationEventEntity;
import com.pharmacaconnect.exception.ForbiddenException;
import com.pharmacaconnect.exception.NotFoundException;
import com.pharmacaconnect.repository.UserRepository;
import com.pharmacaconnect.repository.WholesalerRepository;
import com.pharmacaconnect.repository.WholesalerVerificationEventRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WholesalerVerificationService {
    private final UserRepository users;
    private final WholesalerRepository wholesalers;
    private final WholesalerVerificationEventRepository events;

    public WholesalerVerificationService(
        UserRepository users,
        WholesalerRepository wholesalers,
        WholesalerVerificationEventRepository events
    ) {
        this.users = users;
        this.wholesalers = wholesalers;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public List<PendingWholesalerResponse> pendingApplications(Long administratorId) {
        requireAdministrator(administratorId);
        return wholesalers.findByVerificationStatusOrderByIdAsc(VerificationStatus.PENDING)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<PendingWholesalerResponse> allWholesalers(Long administratorId) {
        requireAdministrator(administratorId);
        return wholesalers.findAllByOrderByIdAsc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public PendingWholesalerResponse decide(
        Long administratorId,
        Long wholesalerId,
        VerificationDecisionRequest request
    ) {
        UserEntity administrator = requireAdministrator(administratorId);
        if (request.status() == VerificationStatus.PENDING) {
            throw new IllegalArgumentException("Verification decision must be APPROVED, REJECTED, or SUSPENDED");
        }
        if (request.status() != VerificationStatus.APPROVED
            && (request.notes() == null || request.notes().isBlank())) {
            throw new IllegalArgumentException("A reason is required when rejecting or suspending an account");
        }

        WholesalerEntity wholesaler = wholesalers.findById(wholesalerId)
            .orElseThrow(() -> new NotFoundException("Wholesaler application not found"));
        VerificationStatus previousStatus = wholesaler.getVerificationStatus();
        wholesaler.setVerificationStatus(request.status());
        wholesaler.setVerificationNotes(request.notes());

        UserEntity account = wholesaler.getUser();
        account.setStatus(accountStatus(request.status()));
        users.save(account);
        wholesalers.save(wholesaler);

        WholesalerVerificationEventEntity event = new WholesalerVerificationEventEntity();
        event.setWholesaler(wholesaler);
        event.setAdministrator(administrator);
        event.setPreviousStatus(previousStatus.name());
        event.setNewStatus(request.status().name());
        event.setNotes(request.notes());
        events.save(event);

        return toResponse(wholesaler);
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

    private AccountStatus accountStatus(VerificationStatus verificationStatus) {
        return switch (verificationStatus) {
            case APPROVED -> AccountStatus.ACTIVE;
            case REJECTED -> AccountStatus.REJECTED;
            case SUSPENDED -> AccountStatus.SUSPENDED;
            case PENDING -> throw new IllegalArgumentException("Cannot set account status to pending");
        };
    }

    private PendingWholesalerResponse toResponse(WholesalerEntity wholesaler) {
        UserEntity user = wholesaler.getUser();
        return new PendingWholesalerResponse(
            wholesaler.getId(),
            wholesaler.getCompanyName(),
            wholesaler.getAddress(),
            wholesaler.getLicenseNumber(),
            user.getFullName(),
            user.getEmail(),
            user.getPhone(),
            user.getCreatedAt(),
            wholesaler.getVerificationStatus()
        );
    }
}
