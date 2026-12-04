package com.lachu.backend.service;

import com.lachu.backend.dto.ProfileDTO;
import com.lachu.backend.entity.Profile;
import com.lachu.backend.exception.EmailAlreadyExistsException;
import com.lachu.backend.repository.ProfileRepository;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;

    public ProfileDTO register(ProfileDTO profileDTO) {
        if (profileRepository.existsByEmail(profileDTO.getEmail()))
            throw new EmailAlreadyExistsException("Email already registered");
        return toDto(profileRepository.save(toEntity(profileDTO)));
    }

    private Profile toEntity(ProfileDTO profileDTO) {
        return Profile
                .builder()
                .id(profileDTO.getId())
                .name(profileDTO.getName())
                .email(profileDTO.getEmail())
                .password(profileDTO.getPassword())
                .profileImageUrl(profileDTO.getProfileImageUrl())
                .createdAt(profileDTO.getCreatedAt())
                .updatedAt(profileDTO.getUpdatedAt())
                .activeToken(UUID.randomUUID().toString())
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
                .activeToken(UUID.randomUUID().toString())
                .isActive(profile.getIsActive())
                .build();
    }
}
