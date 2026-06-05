package com.example.b3.controller;

import com.example.b3.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RefreshTokenService refreshTokenService;

    // Simulate current user ID extraction from context
    private Long getCurrentUserId() {
        return 1L; // Dummy user id for demonstration
    }

    /**
     * Modified /api/auth/logout to accept deviceId and remove specific session only
     */
    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @RequestHeader(value = "Device-Id", required = false) String deviceId) {

        Long userId = getCurrentUserId();
        if (deviceId == null || deviceId.isBlank()) {
            return ResponseEntity.badRequest().body("Device-Id header is missing");
        }

        refreshTokenService.deleteByUserIdAndDeviceId(userId, deviceId);
        return ResponseEntity.ok("Successfully logged out from the current device.");
    }

    /**
     * New endpoint: /api/auth/logoutAllDevices
     */
    @PostMapping("/logoutAllDevices")
    public ResponseEntity<String> logoutAllDevices() {
        Long userId = getCurrentUserId();

        refreshTokenService.deleteAllByUserId(userId);
        return ResponseEntity.ok("Successfully logged out from all devices.");
    }
}

