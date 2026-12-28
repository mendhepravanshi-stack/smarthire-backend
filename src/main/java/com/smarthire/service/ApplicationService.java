
package com.smarthire.service;

import com.smarthire.entity.Application;
import com.smarthire.repository.ApplicationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;

    public ApplicationService(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    public Application applyForJob(Long userId, Long jobId) {

        Application application = new Application();

        application.setUserId(userId);
        application.setJobId(jobId);

        return applicationRepository.save(application);
    }

    public List<Application> getUserApplications(Long userId) {
        return applicationRepository.findByUserId(userId);
    }
}
