package com.pharmacaconnect.controller;

import com.pharmacaconnect.dto.CreateListingRequest;
import com.pharmacaconnect.dto.ListingStatusRequest;
import com.pharmacaconnect.dto.UpdateListingRequest;
import com.pharmacaconnect.exception.UnauthorizedException;
import com.pharmacaconnect.service.ListingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/v1/listings")
@Tag(name = "Medicine Listings")
public class ListingController {
    private static final String SESSION_USER_ID = "USER_ID";
    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    @GetMapping
    @Operation(summary = "Search and browse active listings", description = "Supports medicine filters, location, sorting, and 1-based pagination. Page size is capped at 100.")
    public ResponseEntity<Map<String, Object>> browse(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) String genericName,
        @RequestParam(required = false) String brandName,
        @RequestParam(required = false) String strength,
        @RequestParam(required = false) String dosageForm,
        @RequestParam(required = false) String location,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "updatedAt,desc") String sort
    ) {
        int safePage = Math.max(page - 1, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Sort sorting = parseSort(sort);
        Page<?> results = listingService.browse(
            search,
            genericName,
            brandName,
            strength,
            dosageForm,
            location,
            PageRequest.of(safePage, safeSize, sorting)
        );

        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Listings retrieved successfully",
            "data", results.getContent(),
            "meta", Map.of(
                "page", safePage + 1,
                "size", safeSize,
                "totalElements", results.getTotalElements(),
                "totalPages", results.getTotalPages()
            )
        ));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get listing details")
    public ResponseEntity<Map<String, Object>> detail(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Listing retrieved successfully",
            "data", listingService.detail(id)
        ));
    }

    @PostMapping
    @Operation(summary = "Create a listing as an approved wholesaler")
    public ResponseEntity<Map<String, Object>> create(
        @Valid @RequestBody CreateListingRequest request,
        HttpSession session
    ) {
        Long userId = requireUserId(session);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
            "success", true,
            "message", "Listing created successfully",
            "data", listingService.create(userId, request)
        ));
    }

    @GetMapping("/mine")
    @Operation(summary = "List the signed-in wholesaler's listings")
    public ResponseEntity<Map<String, Object>> mine(HttpSession session) {
        Long userId = requireUserId(session);
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Own listings retrieved",
            "data", listingService.ownListings(userId)
        ));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an owned listing")
    public ResponseEntity<Map<String, Object>> update(
        @PathVariable Long id,
        @Valid @RequestBody UpdateListingRequest request,
        HttpSession session
    ) {
        Long userId = requireUserId(session);
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Listing updated successfully",
            "data", listingService.update(userId, id, request)
        ));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Change an owned listing's availability")
    public ResponseEntity<Map<String, Object>> changeStatus(
        @PathVariable Long id,
        @Valid @RequestBody ListingStatusRequest request,
        HttpSession session
    ) {
        Long userId = requireUserId(session);
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Listing status updated",
            "data", listingService.changeStatus(userId, id, request.status())
        ));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove an owned listing")
    public ResponseEntity<Map<String, Object>> delete(
        @PathVariable Long id,
        HttpSession session
    ) {
        Long userId = requireUserId(session);
        listingService.delete(userId, id);
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Listing removed successfully",
            "data", Map.of()
        ));
    }

    private Long requireUserId(HttpSession session) {
        Object userId = session.getAttribute(SESSION_USER_ID);
        if (userId == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return (Long) userId;
    }

    private Sort parseSort(String value) {
        if (value == null || value.isBlank()) {
            return Sort.by(Sort.Direction.DESC, "updatedAt");
        }
        String[] parts = value.split(",", 2);
        String property = switch (parts[0].trim()) {
            case "price", "quantity", "expiryDate", "updatedAt" -> parts[0].trim();
            default -> "updatedAt";
        };
        Sort.Direction direction = parts.length > 1
            && "asc".equalsIgnoreCase(parts[1].trim())
            ? Sort.Direction.ASC
            : Sort.Direction.DESC;
        return Sort.by(direction, property);
    }
}
