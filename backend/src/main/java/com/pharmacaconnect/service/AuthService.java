package com.pharmacaconnect.service;

import com.pharmacaconnect.dto.LoginRequest;
import com.pharmacaconnect.dto.RegisterRequest;
import com.pharmacaconnect.dto.UserResponse;
import com.pharmacaconnect.dto.UpdateProfileRequest;
import com.pharmacaconnect.entity.AccountStatus;
import com.pharmacaconnect.entity.PharmacyEntity;
import com.pharmacaconnect.entity.UserEntity;
import com.pharmacaconnect.entity.UserRole;
import com.pharmacaconnect.entity.VerificationStatus;
import com.pharmacaconnect.entity.WholesalerEntity;
import com.pharmacaconnect.repository.PharmacyRepository;
import com.pharmacaconnect.repository.UserRepository;
import com.pharmacaconnect.repository.WholesalerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final WholesalerRepository wholesalers;
    private final PharmacyRepository pharmacies;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
        UserRepository users,
        WholesalerRepository wholesalers,
        PharmacyRepository pharmacies,
        PasswordEncoder passwordEncoder
    ) {
        this.users = users;
        this.wholesalers = wholesalers;
        this.pharmacies = pharmacies;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserEntity register(RegisterRequest request) {
        if (request.role() == UserRole.ADMINISTRATOR) {
            throw new IllegalArgumentException("Administrator accounts cannot self-register");
        }
        if (users.existsByEmailIgnoreCase(request.email().trim())) {
            throw new IllegalStateException("An account with this email already exists");
        }

        UserEntity user = new UserEntity();
        user.setFullName(request.fullName().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPhone(request.phone());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setStatus(request.role() == UserRole.WHOLESALER
            ? AccountStatus.PENDING
            : AccountStatus.ACTIVE);
        users.save(user);

        if (request.role() == UserRole.WHOLESALER) {
            if (request.businessName() == null || request.businessName().isBlank()) {
                throw new IllegalArgumentException("Company name is required for wholesalers");
            }
            WholesalerEntity wholesaler = new WholesalerEntity();
            wholesaler.setUser(user);
            wholesaler.setCompanyName(request.businessName().trim());
            wholesaler.setAddress(request.address());
            wholesaler.setLicenseNumber(request.licenseNumber());
            wholesaler.setVerificationStatus(VerificationStatus.PENDING);
            wholesalers.save(wholesaler);
        } else {
            PharmacyEntity pharmacy = new PharmacyEntity();
            pharmacy.setUser(user);
            pharmacy.setPharmacyName(
                request.businessName() == null || request.businessName().isBlank()
                    ? request.fullName().trim()
                    : request.businessName().trim()
            );
            pharmacy.setAddress(request.address());
            pharmacy.setLicenseNumber(request.licenseNumber());
            pharmacies.save(pharmacy);
        }

        return user;
    }

    public UserEntity login(LoginRequest request) {
        UserEntity user = users.findByEmailIgnoreCase(request.email().trim())
            .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        if (user.getStatus() == AccountStatus.SUSPENDED
            || user.getStatus() == AccountStatus.REJECTED) {
            throw new IllegalArgumentException("This account cannot log in");
        }
        return user;
    }

    public UserResponse toResponse(UserEntity user) {
        return new UserResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getPhone(),
            user.getRole(),
            user.getStatus()
        );
    }

    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        UserEntity user = users.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User account no longer exists"));
        user.setFullName(request.fullName().trim());
        user.setPhone(request.phone() == null || request.phone().isBlank() ? null : request.phone().trim());
        return toResponse(users.save(user));
    }
}
