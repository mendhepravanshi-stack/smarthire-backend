
package com.smarthire.controller;

import com.smarthire.entity.CandidateProfile;
import com.smarthire.service.CandidateProfileService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import jakarta.servlet.http.HttpSession;
import java.util.Map;

@RestController
@RequestMapping("/api/profiles")
public class CandidateProfileController {

    private final CandidateProfileService profileService;

    public CandidateProfileController(
            CandidateProfileService profileService) {
        this.profileService = profileService;
    }

    @PostMapping("/{userId}")
    public ResponseEntity<?> saveProfile(
            @PathVariable Long userId,
            @RequestBody CandidateProfile profile,
            HttpSession session) {

        Long loggedInUserId = (Long) session.getAttribute("userId");
        String role = (String) session.getAttribute("role");

        if (loggedInUserId == null ||
                !loggedInUserId.equals(userId) ||
                !"candidate".equalsIgnoreCase(role)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied!"));
        }

        profile.setUserId(loggedInUserId);

        return ResponseEntity.ok(profileService.saveProfile(profile));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> getProfile(
            @PathVariable Long userId,
            HttpSession session) {

        Long loggedInUserId = (Long) session.getAttribute("userId");
        String role = (String) session.getAttribute("role");

        if (loggedInUserId == null ||
                !loggedInUserId.equals(userId) ||
                !"candidate".equalsIgnoreCase(role)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied!"));
        }

        CandidateProfile profile = profileService.getProfile(userId);

        if (profile == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(profile);
    }
}
