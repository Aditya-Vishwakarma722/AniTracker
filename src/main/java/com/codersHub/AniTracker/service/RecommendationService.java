package com.codersHub.AniTracker.service;

import com.codersHub.AniTracker.dto.MediaResponse;
import com.codersHub.AniTracker.entity.Media;
import com.codersHub.AniTracker.entity.MediaStatus;
import com.codersHub.AniTracker.entity.User;
import com.codersHub.AniTracker.entity.UserMedia;
import com.codersHub.AniTracker.exception.ResourceNotFoundException;
import com.codersHub.AniTracker.mapper.MediaMapper;
import com.codersHub.AniTracker.repository.MediaRepository;
import com.codersHub.AniTracker.repository.UserMediaRepository;
import com.codersHub.AniTracker.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class RecommendationService {

    private static final int DEFAULT_LIMIT = 10;
    private static final int MAX_LIMIT = 50;

    private final UserRepository userRepository;
    private final UserMediaRepository userMediaRepository;
    private final MediaRepository mediaRepository;
    private final MediaMapper mediaMapper;

    public RecommendationService(
            UserRepository userRepository,
            UserMediaRepository userMediaRepository,
            MediaRepository mediaRepository,
            MediaMapper mediaMapper) {
        this.userRepository = userRepository;
        this.userMediaRepository = userMediaRepository;
        this.mediaRepository = mediaRepository;
        this.mediaMapper = mediaMapper;
    }

    public List<MediaResponse> getRecommendations(String userId, Integer limit) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        List<UserMedia> libraryEntries = userMediaRepository.findByUserId(userId);
        List<Media> allMedia = mediaRepository.findAll();

        Set<String> libraryMediaIds = new HashSet<>();
        Set<String> positiveMediaIds = new HashSet<>();
        for (UserMedia entry : libraryEntries) {
            libraryMediaIds.add(entry.getMediaId());
            if (entry.getStatus() == MediaStatus.COMPLETED
                    || entry.getStatus() == MediaStatus.IN_PROGRESS) {
                positiveMediaIds.add(entry.getMediaId());
            }
        }

        Set<String> likedGenres = new HashSet<>();
        if (user.getPreferredGenres() != null) {
            for (String genre : user.getPreferredGenres()) {
                if (genre != null && !genre.isBlank()) {
                    likedGenres.add(genre.trim().toLowerCase(Locale.ROOT));
                }
            }
        }
        for (Media media : allMedia) {
            if (positiveMediaIds.contains(media.getId()) && media.getGenres() != null) {
                for (String genre : media.getGenres()) {
                    if (genre != null && !genre.isBlank()) {
                        likedGenres.add(genre.trim().toLowerCase(Locale.ROOT));
                    }
                }
            }
        }

        if (likedGenres.isEmpty()) {
            return List.of();
        }

        int safeLimit = (limit != null && limit > 0) ? Math.min(limit, MAX_LIMIT) : DEFAULT_LIMIT;

        return allMedia.stream()
                .filter(media -> !libraryMediaIds.contains(media.getId()))
                .map(media -> new ScoredMedia(media, countGenreOverlap(media, likedGenres)))
                .filter(scored -> scored.overlap() > 0)
                .sorted(Comparator.comparingInt(ScoredMedia::overlap).reversed()
                        .thenComparing(scored -> scored.media().getName(), String.CASE_INSENSITIVE_ORDER))
                .limit(safeLimit)
                .map(scored -> mediaMapper.toMediaResponse(scored.media()))
                .toList();
    }

    private int countGenreOverlap(Media media, Set<String> likedGenres) {
        if (media.getGenres() == null) {
            return 0;
        }
        int count = 0;
        for (String genre : media.getGenres()) {
            if (genre != null && likedGenres.contains(genre.trim().toLowerCase(Locale.ROOT))) {
                count++;
            }
        }
        return count;
    }

    private record ScoredMedia(Media media, int overlap) {}
}
