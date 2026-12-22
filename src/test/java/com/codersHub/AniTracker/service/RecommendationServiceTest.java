package com.codersHub.AniTracker.service;

import com.codersHub.AniTracker.dto.MediaResponse;
import com.codersHub.AniTracker.entity.Media;
import com.codersHub.AniTracker.entity.MediaStatus;
import com.codersHub.AniTracker.entity.MediaType;
import com.codersHub.AniTracker.entity.User;
import com.codersHub.AniTracker.entity.UserMedia;
import com.codersHub.AniTracker.mapper.MediaMapper;
import com.codersHub.AniTracker.repository.MediaRepository;
import com.codersHub.AniTracker.repository.UserMediaRepository;
import com.codersHub.AniTracker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMediaRepository userMediaRepository;

    @Mock
    private MediaRepository mediaRepository;

    private RecommendationService recommendationService;

    @BeforeEach
    void setUp() {
        recommendationService = new RecommendationService(
                userRepository, userMediaRepository, mediaRepository, new MediaMapper());
    }

    @Test
    void recommendsUnwatchedTitlesRankedByGenreOverlap() {
        User user = new User();
        user.setId("u1");
        user.setPreferredGenres(List.of("Historical"));

        UserMedia watched = new UserMedia();
        watched.setUserId("u1");
        watched.setMediaId("m1");
        watched.setStatus(MediaStatus.COMPLETED);

        UserMedia dropped = new UserMedia();
        dropped.setUserId("u1");
        dropped.setMediaId("m4");
        dropped.setStatus(MediaStatus.DROPPED);

        Media m1 = media("m1", "Vinland Saga", MediaType.ANIME, List.of("Action", "Adventure"));
        Media m2 = media("m2", "Golden Kamuy", MediaType.ANIME, List.of("Action", "Historical", "Adventure"));
        Media m3 = media("m3", "Attack on Titan", MediaType.ANIME, List.of("Action"));
        Media m4 = media("m4", "Dropped Show", MediaType.ANIME, List.of("Action", "Historical"));
        Media m5 = media("m5", "Slice of Life", MediaType.ANIME, List.of("Comedy"));

        when(userRepository.findById("u1")).thenReturn(Optional.of(user));
        when(userMediaRepository.findByUserId("u1")).thenReturn(List.of(watched, dropped));
        when(mediaRepository.findAll()).thenReturn(List.of(m1, m2, m3, m4, m5));

        List<MediaResponse> recommendations = recommendationService.getRecommendations("u1", 10);

        assertEquals(2, recommendations.size());
        assertEquals("Golden Kamuy", recommendations.get(0).getName());
        assertEquals("Attack on Titan", recommendations.get(1).getName());
    }

    @Test
    void returnsEmptyWhenUserHasNoGenreSignals() {
        User user = new User();
        user.setId("u1");
        user.setPreferredGenres(List.of());

        when(userRepository.findById("u1")).thenReturn(Optional.of(user));
        when(userMediaRepository.findByUserId("u1")).thenReturn(List.of());
        when(mediaRepository.findAll()).thenReturn(List.of());

        assertTrue(recommendationService.getRecommendations("u1", 10).isEmpty());
    }

    private Media media(String id, String name, MediaType type, List<String> genres) {
        Media m = new Media();
        m.setId(id);
        m.setName(name);
        m.setType(type);
        m.setGenres(genres);
        return m;
    }
}
