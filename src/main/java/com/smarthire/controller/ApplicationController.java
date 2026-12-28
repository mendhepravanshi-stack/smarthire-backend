
package com.smarthire.controller;

import com.smarthire.entity.Application;
import com.smarthire.service.ApplicationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping("/apply")
    public Application applyForJob(
            @RequestParam Long userId,
            @RequestParam Long jobId) {

        return applicationService.applyForJob(userId, jobId);
    }

    @GetMapping("/user/{userId}")
    public List<Application> getUserApplications(
            @PathVariable Long userId) {

        return applicationService.getUserApplications(userId);
    }
}
