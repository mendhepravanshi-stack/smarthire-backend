

package com.smarthire.controller;

import com.smarthire.entity.Job;
import com.smarthire.service.JobService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public ResponseEntity<?> getAllJobs(HttpSession session) {

        String role = (String) session.getAttribute("role");

        if (role == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first!"));
        }

        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @GetMapping("/count")
    public ResponseEntity<?> getTotalJobs(HttpSession session) {

        String role = (String) session.getAttribute("role");

        if (role == null || !role.equalsIgnoreCase("admin")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Admin access required!"));
        }

        return ResponseEntity.ok(jobService.getTotalJobs());
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchJobs(
            @RequestParam String title,
            HttpSession session) {

        String role = (String) session.getAttribute("role");

        if (role == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first!"));
        }

        return ResponseEntity.ok(jobService.searchJobs(title));
    }

    @PostMapping
    public ResponseEntity<?> saveJob(
            @RequestBody Job job,
            HttpSession session) {

        String role = (String) session.getAttribute("role");

        if (role == null || !role.equalsIgnoreCase("recruiter")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Recruiter access required!"));
        }

        return ResponseEntity.ok(jobService.saveJob(job));
    }
}
