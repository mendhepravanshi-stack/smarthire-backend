
package com.smarthire.service;

import com.smarthire.entity.Job;
import com.smarthire.repository.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    public List<Job> searchJobs(String title) {
        return jobRepository.findByTitleContainingIgnoreCase(title);
    }

    public Job saveJob(Job job) {
        return jobRepository.save(job);
    }

    public long getTotalJobs() {
    return jobRepository.count();
}
}
