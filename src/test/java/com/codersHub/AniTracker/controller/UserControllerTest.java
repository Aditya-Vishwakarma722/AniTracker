package com.codersHub.AniTracker.controller;

import com.codersHub.AniTracker.dto.ProfileSummaryResponse;
import com.codersHub.AniTracker.dto.ProfileUpdateRequest;
import com.codersHub.AniTracker.dto.UserProfileResponse;
import com.codersHub.AniTracker.entity.MediaStatus;
import com.codersHub.AniTracker.entity.MediaType;
import com.codersHub.AniTracker.exception.GlobalExceptionHandler;
import com.codersHub.AniTracker.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;
    private Authentication auth;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(userController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        auth = new UsernamePasswordAuthenticationToken("u1", null, List.of());
    }

    @Test
    void getProfileReturnsOk() throws Exception {
        UserProfileResponse response = new UserProfileResponse(
                "u1", "luffy", "luffy@example.com", List.of("Action"), Instant.now());

        when(userService.getProfile("u1")).thenReturn(response);

        mockMvc.perform(get("/api/profile").principal(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("luffy"))
                .andExpect(jsonPath("$.email").value("luffy@example.com"));
    }

    @Test
    void updateProfileReturnsOk() throws Exception {
        UserProfileResponse response = new UserProfileResponse(
                "u1", "zoro", "luffy@example.com", List.of("Action", "Historical"), Instant.now());

        when(userService.updateProfile(eq("u1"), any(ProfileUpdateRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/profile")
                        .principal(auth)
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "username": "zoro",
                                "preferredGenres": ["Action", "Historical"]
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("zoro"))
                .andExpect(jsonPath("$.preferredGenres[1]").value("Historical"));
    }

    @Test
    void getSummaryReturnsOk() throws Exception {
        ProfileSummaryResponse summary = new ProfileSummaryResponse(
                2,
                36,
                Map.of(MediaType.ANIME, 2L),
                Map.of(MediaStatus.COMPLETED, 2L));

        when(userService.getLibrarySummary("u1")).thenReturn(summary);

        mockMvc.perform(get("/api/profile/summary").principal(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEntries").value(2))
                .andExpect(jsonPath("$.totalEpisodesWatched").value(36))
                .andExpect(jsonPath("$.countsByType.ANIME").value(2))
                .andExpect(jsonPath("$.countsByStatus.COMPLETED").value(2));
    }
}
