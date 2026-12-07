package com.lachu.backend.controller;

import com.lachu.backend.dto.ProfileDTO;
import com.lachu.backend.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping()
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @PostMapping("/register")
    public ResponseEntity<ProfileDTO> register(@Valid @RequestBody ProfileDTO profileDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(profileService.register(profileDTO));
    }

    @GetMapping("/activate")
    public ResponseEntity<String> activateProfile(@RequestParam String token) {
        return profileService.activateProfile(token) ? ResponseEntity.ok("Profile activated successfully") : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Profile not activated");
    }
}
