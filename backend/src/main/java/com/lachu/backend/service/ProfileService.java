package com.lachu.backend.service;

import com.lachu.backend.dto.ProfileDTO;
import com.lachu.backend.entity.Profile;
import com.lachu.backend.exception.EmailAlreadyExistsException;
import com.lachu.backend.repository.ProfileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ProfileService {

    private final ProfileRepository profileRepository;

    private final EmailService emailService;

    private final String url;

    public ProfileService(ProfileRepository profileRepository,
                          EmailService emailService,
                          @Value("${app.activation.url}") String url) {
        this.profileRepository = profileRepository;
        this.emailService = emailService;
        this.url = url;
    }

    public ProfileDTO register(ProfileDTO profileDTO) {
        if (profileRepository.existsByEmail(profileDTO.getEmail()))
            throw new EmailAlreadyExistsException("Email already registered");
        Profile newProfile = toEntity(profileDTO);
        newProfile.setActivationToken(UUID.randomUUID().toString());
        newProfile = profileRepository.save(newProfile);
        String activationLink = url + newProfile.getActivationToken();
        String subject = "Activate your Money Manager Account";
        String body = "Click on the following link to activate " + activationLink;
        emailService.sendMail(newProfile.getEmail(), subject, body);

        return toDto(newProfile);
    }

    private Profile toEntity(ProfileDTO profileDTO) {
        return Profile
                .builder()
                .name(profileDTO.getName())
                .email(profileDTO.getEmail())
                .password(profileDTO.getPassword())
                .profileImageUrl(profileDTO.getProfileImageUrl())
                .isActive(profileDTO.getIsActive())
                .build();
    }

    private ProfileDTO toDto(Profile profile) {
        return ProfileDTO
                .builder()
                .id(profile.getId())
                .name(profile.getName())
                .email(profile.getEmail())
                .profileImageUrl(profile.getProfileImageUrl())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .isActive(profile.getIsActive())
                .build();
    }

    public boolean activateProfile(String token) {
        return profileRepository.findByActivationToken(token)
                .map(profile -> {
                    profile.setActivationToken(null);
                    profile.setIsActive(true);
                    profileRepository.save(profile);
                    return true;
                })
                .orElse(false);
    }
}
