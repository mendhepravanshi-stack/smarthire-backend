
package com.smarthire.service;

import com.smarthire.entity.Application;
import com.smarthire.entity.Job;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            JobRepository jobRepository) {

        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
    }

    public Application applyForJob(Long userId, Long jobId) {

        if (applicationRepository.existsByUserIdAndJobId(userId, jobId)) {
            throw new RuntimeException(
                    "You have already applied for this job!");
        }

        Application application = new Application();

        application.setUserId(userId);
        application.setJobId(jobId);

        return applicationRepository.save(application);
    }

    public List<Map<String, Object>> getUserApplications(Long userId) {

        List<Application> applications =
                applicationRepository.findByUserId(userId);

        return applications.stream().map(application -> {

            Job job = jobRepository.findById(application.getJobId())
                    .orElse(null);

            Map<String, Object> details = new HashMap<>();

            details.put("applicationId", application.getId());
            details.put("jobId", application.getJobId());
            details.put("jobTitle",
                    job != null ? job.getTitle() : "Job no longer available");
            details.put("company",
                    job != null ? job.getCompany() : "N/A");
            details.put("location",
                    job != null ? job.getLocation() : "N/A");
            details.put("status", application.getStatus());
            details.put("appliedAt", application.getAppliedAt());

            return details;

        }).collect(Collectors.toList());
    }

    public List<Application> getJobApplicants(Long jobId) {
        return applicationRepository.findByJobId(jobId);
    }

    public Application updateApplicationStatus(Long id, String status) {

        Application application = applicationRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Application not found!"));

        application.setStatus(status);

        return applicationRepository.save(application);
    }
}
