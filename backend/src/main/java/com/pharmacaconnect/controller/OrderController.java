package com.pharmacaconnect.controller;

import com.pharmacaconnect.dto.CreateOrderRequest;
import com.pharmacaconnect.dto.OrderStatusRequest;
import com.pharmacaconnect.exception.UnauthorizedException;
import com.pharmacaconnect.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Order Requests")
public class OrderController {
    private static final String SESSION_USER_ID = "USER_ID";
    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    @PostMapping
    @Operation(summary = "Submit a pharmacy order request", description = "Creates a pending request without payment, delivery, or stock reservation.")
    public ResponseEntity<Map<String, Object>> place(
        @Valid @RequestBody CreateOrderRequest request,
        HttpSession session
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
            "success", true,
            "message", "Order request sent to the wholesaler",
            "data", orders.place(requireUserId(session), request)
        ));
    }

    @GetMapping("/mine")
    @Operation(summary = "List requests for the signed-in pharmacy owner or wholesaler")
    public ResponseEntity<Map<String, Object>> mine(HttpSession session) {
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Orders retrieved successfully",
            "data", orders.mine(requireUserId(session))
        ));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Accept or reject an incoming request as its wholesaler")
    public ResponseEntity<Map<String, Object>> decide(
        @PathVariable Long id,
        @Valid @RequestBody OrderStatusRequest request,
        HttpSession session
    ) {
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Order response saved",
            "data", orders.decide(requireUserId(session), id, request.status())
        ));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel an owned pending request as the pharmacy owner")
    public ResponseEntity<Map<String, Object>> cancel(
        @PathVariable Long id,
        HttpSession session
    ) {
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Order cancelled",
            "data", orders.cancel(requireUserId(session), id)
        ));
    }

    private Long requireUserId(HttpSession session) {
        Object userId = session.getAttribute(SESSION_USER_ID);
        if (!(userId instanceof Long id)) {
            throw new UnauthorizedException("Authentication required");
        }
        return id;
    }
}
