package com.lachu.backend.service;

import com.lachu.backend.dto.AuthDTO;
import com.lachu.backend.dto.ProfileDTO;
import com.lachu.backend.entity.Profile;
import com.lachu.backend.exception.EmailAlreadyExistsException;
import com.lachu.backend.repository.ProfileRepository;
import com.lachu.backend.util.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final String url;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public ProfileService(ProfileRepository profileRepository,
                          EmailService emailService,
                          PasswordEncoder passwordEncoder,
                          @Value("${app.activation.url}") String url, AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.profileRepository = profileRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.url = url;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public ProfileDTO register(ProfileDTO profileDTO) {
        if (profileRepository.existsByEmail(profileDTO.getEmail()))
            throw new EmailAlreadyExistsException("Email already registered");

        Profile newProfile = toEntity(profileDTO);
        newProfile.setActivationToken(UUID.randomUUID().toString());
        newProfile = profileRepository.save(newProfile);

        String activationLink = url + newProfile.getActivationToken();
        String subject = "Activate your Money Manager Account";
        String body = "<p>Click the link below to activate your account:</p>"
                + "<p><a href='" + activationLink + "'>Activate Account</a></p>";
        emailService.sendMail(newProfile.getEmail(), subject, body);

        return toDto(newProfile);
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

    private Profile toEntity(ProfileDTO dto) {
        return Profile.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .profileImageUrl(dto.getProfileImageUrl())
                .isActive(false)
                .build();
    }

    private ProfileDTO toDto(Profile profile) {
        return ProfileDTO.builder()
                .id(profile.getId())
                .name(profile.getName())
                .email(profile.getEmail())
                .profileImageUrl(profile.getProfileImageUrl())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .isActive(profile.getIsActive())
                .build();
    }

    public boolean isAccountActive(String email) {
        return profileRepository.findByEmail(email)
                .map(Profile::getIsActive)
                .orElse(false);
    }

    public Profile getCurrentProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return profileRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Profile not found with email: " + authentication.getName()));
    }

    public ProfileDTO getPublicProfile(String email) {
        Profile currentUser;
        if (email == null) {
            currentUser = getCurrentProfile();
        } else {
            currentUser = profileRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException(
                            "Profile not found with email: " + email));
        }
        return toDto(currentUser);
    }

    public Map<String, Object> authenticateAndGenerateToken(AuthDTO authDTO) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authDTO.getEmail(), authDTO.getPassword()));
            String token = jwtUtil.generateToken(authDTO.getEmail());
            return Map.of(
                    "JWT Token", token,
                    "user", getPublicProfile(authDTO.getEmail())
            );
        } catch (Exception e) {
            throw new RuntimeException("Invalid username or password");
        }
    }
}