package com.pharmacaconnect.controller;

import com.pharmacaconnect.dto.VerificationDecisionRequest;
import com.pharmacaconnect.exception.UnauthorizedException;
import com.pharmacaconnect.service.WholesalerVerificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/wholesalers")
@Tag(name = "Administration - Wholesaler Verification")
public class AdminVerificationController {
    private static final String SESSION_USER_ID = "USER_ID";
    private final WholesalerVerificationService verificationService;

    public AdminVerificationController(WholesalerVerificationService verificationService) {
        this.verificationService = verificationService;
    }

    @GetMapping("/pending")
    @Operation(summary = "List pending wholesaler applications")
    public ResponseEntity<Map<String, Object>> pending(HttpSession session) {
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Pending wholesaler applications retrieved",
            "data", verificationService.pendingApplications(requireUserId(session))
        ));
    }

    @GetMapping
    @Operation(summary = "List all wholesaler verification statuses")
    public ResponseEntity<Map<String, Object>> all(HttpSession session) {
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Wholesaler accounts retrieved",
            "data", verificationService.allWholesalers(requireUserId(session))
        ));
    }

    @PatchMapping("/{id}/verification")
    @Operation(summary = "Approve, reject, or suspend a wholesaler", description = "Rejection and suspension require an administrative reason and are audited.")
    public ResponseEntity<Map<String, Object>> decide(
        @PathVariable Long id,
        @Valid @RequestBody VerificationDecisionRequest request,
        HttpSession session
    ) {
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Wholesaler verification updated",
            "data", verificationService.decide(requireUserId(session), id, request)
        ));
    }

    private Long requireUserId(HttpSession session) {
        Object userId = session.getAttribute(SESSION_USER_ID);
        if (userId == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return (Long) userId;
    }
}
