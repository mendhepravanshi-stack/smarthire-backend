

package com.smarthire.controller;

import com.smarthire.entity.Application;
import com.smarthire.service.ApplicationService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import jakarta.servlet.http.HttpSession;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping("/apply")
    public ResponseEntity<?> applyForJob(
            @RequestParam Long jobId,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        String role = (String) session.getAttribute("role");

        if (userId == null || !"candidate".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Candidate access required!"));
        }

        return ResponseEntity.ok(
                applicationService.applyForJob(userId, jobId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserApplications(
            @PathVariable Long userId,
            HttpSession session) {

        Long loggedInUserId = (Long) session.getAttribute("userId");
        String role = (String) session.getAttribute("role");

        if (loggedInUserId == null ||
                !"candidate".equalsIgnoreCase(role) ||
                !loggedInUserId.equals(userId)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied!"));
        }

        return ResponseEntity.ok(
                applicationService.getUserApplications(userId));
    }

    @GetMapping("/job/{jobId}")
    public ResponseEntity<?> getJobApplicants(
            @PathVariable Long jobId,
            HttpSession session) {

        String role = (String) session.getAttribute("role");

        if (!"recruiter".equalsIgnoreCase(role) &&
                !"admin".equalsIgnoreCase(role)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied!"));
        }

        return ResponseEntity.ok(
                applicationService.getJobApplicants(jobId));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateApplicationStatus(
            @PathVariable Long id,
            @RequestParam String status,
            HttpSession session) {

        String role = (String) session.getAttribute("role");

        if (!"recruiter".equalsIgnoreCase(role) &&
                !"admin".equalsIgnoreCase(role)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied!"));
        }

        if (!List.of("Pending", "Selected", "Rejected")
                .contains(status)) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid application status!"));
        }

        return ResponseEntity.ok(
                applicationService.updateApplicationStatus(id, status));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }
}
