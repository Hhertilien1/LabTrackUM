package com.um.labtrack.controller;

import com.um.labtrack.dto.SetupAdminRequest;
import com.um.labtrack.dto.UserDTO;
import com.um.labtrack.entity.User;
import com.um.labtrack.service.SetupService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for initial setup operations.
 * Provides endpoints for first-run admin bootstrap.
 * These endpoints are only accessible when no users exist in the system.
 */
@RestController
@RequestMapping("/api/setup")
public class SetupController {

    private final SetupService setupService;

    @Autowired
    public SetupController(SetupService setupService) {
        this.setupService = setupService;
    }

    /**
     * Check if initial setup is required.
     *
     * @return ResponseEntity with setup required status
     */
    @GetMapping("/required")
    public ResponseEntity<Map<String, Boolean>> isSetupRequired() {
        Map<String, Boolean> response = new HashMap<>();
        response.put("required", setupService.isSetupRequired());
        return ResponseEntity.ok(response);
    }

    /**
     * Create initial admin user.
     * This endpoint is only accessible when setup is required.
     *
     * @param request Setup admin request with user details
     * @return ResponseEntity with created admin user or error
     */
    @PostMapping("/admin")
    public ResponseEntity<?> createInitialAdmin(@Valid @RequestBody SetupAdminRequest request) {
        try {
            // Validate password confirmation
            if (!request.getPassword().equals(request.getConfirmPassword())) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Passwords do not match");
                return ResponseEntity.badRequest().body(error);
            }

            User admin = setupService.createInitialAdmin(
                request.getUsername(),
                request.getPassword(),
                request.getFullName(),
                request.getEmail()
            );

            // Convert to DTO (exclude password)
            UserDTO userDTO = new UserDTO(
                admin.getId(),
                admin.getUsername(),
                admin.getFullName(),
                admin.getEmail(),
                admin.getRole(),
                admin.getActive(),
                admin.getIsTA(),
                admin.getCreatedAt() != null ? admin.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Admin user created successfully");
            response.put("user", userDTO);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalStateException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
