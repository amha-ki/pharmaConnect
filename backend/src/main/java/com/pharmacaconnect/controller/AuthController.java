package com.pharmacaconnect.controller;

import com.pharmacaconnect.dto.LoginRequest;
import com.pharmacaconnect.dto.RegisterRequest;
import com.pharmacaconnect.dto.UserResponse;
import com.pharmacaconnect.entity.UserEntity;
import com.pharmacaconnect.repository.UserRepository;
import com.pharmacaconnect.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class AuthController {
    private static final String SESSION_USER_ID = "USER_ID";

    private final AuthService authService;
    private final UserRepository users;

    public AuthController(AuthService authService, UserRepository users) {
        this.authService = authService;
        this.users = users;
    }

    @PostMapping("/auth/register")
    public ResponseEntity<Map<String, Object>> register(
        @Valid @RequestBody RegisterRequest request,
        HttpServletRequest servletRequest,
        HttpSession session
    ) {
        UserEntity user = authService.register(request);
        servletRequest.changeSessionId();
        session.setAttribute(SESSION_USER_ID, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
            "success", true,
            "message", "Account registered successfully",
            "data", authService.toResponse(user)
        ));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<Map<String, Object>> login(
        @Valid @RequestBody LoginRequest request,
        HttpServletRequest servletRequest,
        HttpSession session
    ) {
        UserEntity user = authService.login(request);
        servletRequest.changeSessionId();
        session.setAttribute(SESSION_USER_ID, user.getId());
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Login successful",
            "data", authService.toResponse(user)
        ));
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Logout successful",
            "data", Map.of()
        ));
    }

    @GetMapping("/users/me")
    public ResponseEntity<?> me(HttpSession session) {
        Object userId = session.getAttribute(SESSION_USER_ID);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "success", false,
                "message", "Authentication required"
            ));
        }

        return users.findById((Long) userId)
            .map(user -> ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Current user retrieved",
                "data", (Object) authService.toResponse(user)
            )))
            .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "success", false,
                "message", "Session user no longer exists"
            )));
    }
}
