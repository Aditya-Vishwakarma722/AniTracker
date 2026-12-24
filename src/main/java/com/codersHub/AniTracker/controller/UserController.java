package com.codersHub.AniTracker.controller;

import com.codersHub.AniTracker.dto.ProfileSummaryResponse;
import com.codersHub.AniTracker.dto.ProfileUpdateRequest;
import com.codersHub.AniTracker.dto.UserProfileResponse;
import com.codersHub.AniTracker.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public UserProfileResponse getProfile(Authentication authentication) {
        return userService.getProfile(authentication.getName());
    }

    @PutMapping
    public UserProfileResponse updateProfile(
            Authentication authentication,
            @Valid @RequestBody ProfileUpdateRequest request) {
        return userService.updateProfile(authentication.getName(), request);
    }

    @GetMapping("/summary")
    public ProfileSummaryResponse getSummary(Authentication authentication) {
        return userService.getLibrarySummary(authentication.getName());
    }
}
