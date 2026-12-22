package com.codersHub.AniTracker.service;

import com.codersHub.AniTracker.dto.ProfileSummaryResponse;
import com.codersHub.AniTracker.dto.UserProfileResponse;
import com.codersHub.AniTracker.entity.Media;
import com.codersHub.AniTracker.entity.MediaStatus;
import com.codersHub.AniTracker.entity.MediaType;
import com.codersHub.AniTracker.entity.User;
import com.codersHub.AniTracker.entity.UserMedia;
import com.codersHub.AniTracker.exception.ResourceNotFoundException;
import com.codersHub.AniTracker.repository.MediaRepository;
import com.codersHub.AniTracker.repository.UserMediaRepository;
import com.codersHub.AniTracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMediaRepository userMediaRepository;

    @Mock
    private MediaRepository mediaRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void getProfileSuccess() {
        User user = new User();
        user.setId("u1");
        user.setUsername("luffy");
        user.setEmail("luffy@example.com");
        user.setPasswordHash("secret-hash");
        user.setPreferredGenres(List.of("Action"));

        when(userRepository.findById("u1")).thenReturn(Optional.of(user));

        UserProfileResponse profile = userService.getProfile("u1");

        assertEquals("u1", profile.getId());
        assertEquals("luffy", profile.getUsername());
        assertEquals("luffy@example.com", profile.getEmail());
        assertEquals(List.of("Action"), profile.getPreferredGenres());
    }

    @Test
    void getProfileNotFoundThrows() {
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getProfile("missing"));
    }

    @Test
    void getLibrarySummaryGroupsByTypeAndStatus() {
        UserMedia e1 = new UserMedia();
        e1.setMediaId("m1");
        e1.setStatus(MediaStatus.IN_PROGRESS);

        UserMedia e2 = new UserMedia();
        e2.setMediaId("m2");
        e2.setStatus(MediaStatus.COMPLETED);

        UserMedia e3 = new UserMedia();
        e3.setMediaId("m3");
        e3.setStatus(MediaStatus.COMPLETED);

        Media m1 = new Media();
        m1.setId("m1");
        m1.setType(MediaType.ANIME);

        Media m2 = new Media();
        m2.setId("m2");
        m2.setType(MediaType.ANIME);

        Media m3 = new Media();
        m3.setId("m3");
        m3.setType(MediaType.MOVIE);

        when(userMediaRepository.findByUserId("u1")).thenReturn(List.of(e1, e2, e3));
        when(mediaRepository.findAllById(List.of("m1", "m2", "m3"))).thenReturn(List.of(m1, m2, m3));

        ProfileSummaryResponse summary = userService.getLibrarySummary("u1");

        assertEquals(3, summary.getTotalEntries());
        assertEquals(2L, summary.getCountsByType().get(MediaType.ANIME));
        assertEquals(1L, summary.getCountsByType().get(MediaType.MOVIE));
        assertEquals(0L, summary.getCountsByType().get(MediaType.CARTOON));
        assertEquals(2L, summary.getCountsByStatus().get(MediaStatus.COMPLETED));
        assertEquals(1L, summary.getCountsByStatus().get(MediaStatus.IN_PROGRESS));
        assertEquals(0L, summary.getCountsByStatus().get(MediaStatus.DROPPED));
    }
}
