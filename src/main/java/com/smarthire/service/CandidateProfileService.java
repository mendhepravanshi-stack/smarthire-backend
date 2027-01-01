package com.smarthire.service;

import com.smarthire.entity.CandidateProfile;
import com.smarthire.repository.CandidateProfileRepository;
import org.springframework.stereotype.Service;

@Service
public class CandidateProfileService {

    private final CandidateProfileRepository profileRepository;

    public CandidateProfileService(
            CandidateProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public CandidateProfile saveProfile(CandidateProfile profile) {
        return profileRepository.findByUserId(profile.getUserId())
                .map(existingProfile -> {
                    existingProfile.setFullName(profile.getFullName());
                    existingProfile.setEmail(profile.getEmail());
                    existingProfile.setPhone(profile.getPhone());
                    existingProfile.setSkills(profile.getSkills());
                    existingProfile.setEducation(profile.getEducation());
                    existingProfile.setResumeFileName(profile.getResumeFileName());

                    return profileRepository.save(existingProfile);
                })
                .orElseGet(() -> profileRepository.save(profile));
    }

    public CandidateProfile getProfile(Long userId) {
        return profileRepository.findByUserId(userId).orElse(null);
    }
}