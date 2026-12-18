package com.pharmacaconnect.controller;

import com.pharmacaconnect.dto.AdminUserStatusRequest;
import com.pharmacaconnect.exception.UnauthorizedException;
import com.pharmacaconnect.service.AdminUserManagementService;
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
@RequestMapping("/api/v1/admin/users")
@Tag(name = "Administration - Users")
public class AdminUserController {
    private static final String SESSION_USER_ID = "USER_ID";
    private final AdminUserManagementService userManagementService;

    public AdminUserController(AdminUserManagementService userManagementService) {
        this.userManagementService = userManagementService;
    }

    @GetMapping
    @Operation(summary = "List pharmacy-owner and wholesaler accounts", description = "Administrator-only. Administrator accounts are excluded.")
    public ResponseEntity<Map<String, Object>> users(HttpSession session) {
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "User accounts retrieved",
            "data", userManagementService.listUsers(requireUserId(session))
        ));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Block or restore a non-administrator account", description = "Blocking requires a reason. Restored wholesalers return to the state allowed by their verification status.")
    public ResponseEntity<Map<String, Object>> updateStatus(
        @PathVariable Long id,
        @Valid @RequestBody AdminUserStatusRequest request,
        HttpSession session
    ) {
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "User account status updated",
            "data", userManagementService.updateStatus(requireUserId(session), id, request)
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
