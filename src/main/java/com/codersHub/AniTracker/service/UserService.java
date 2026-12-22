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
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMediaRepository userMediaRepository;
    private final MediaRepository mediaRepository;

    public UserService(
            UserRepository userRepository,
            UserMediaRepository userMediaRepository,
            MediaRepository mediaRepository) {
        this.userRepository = userRepository;
        this.userMediaRepository = userMediaRepository;
        this.mediaRepository = mediaRepository;
    }

    public UserProfileResponse getProfile(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPreferredGenres(),
                user.getCreatedAt());
    }

    public ProfileSummaryResponse getLibrarySummary(String userId) {
        List<UserMedia> entries = userMediaRepository.findByUserId(userId);

        Map<MediaType, Long> countsByType = new EnumMap<>(MediaType.class);
        for (MediaType type : MediaType.values()) {
            countsByType.put(type, 0L);
        }

        Map<MediaStatus, Long> countsByStatus = new EnumMap<>(MediaStatus.class);
        for (MediaStatus status : MediaStatus.values()) {
            countsByStatus.put(status, 0L);
        }

        if (!entries.isEmpty()) {
            List<String> mediaIds = entries.stream().map(UserMedia::getMediaId).distinct().toList();
            Map<String, MediaType> mediaTypeMap = new HashMap<>();
            for (Media media : mediaRepository.findAllById(mediaIds)) {
                mediaTypeMap.put(media.getId(), media.getType());
            }

            for (UserMedia entry : entries) {
                countsByStatus.merge(entry.getStatus(), 1L, Long::sum);
                MediaType type = mediaTypeMap.get(entry.getMediaId());
                if (type != null) {
                    countsByType.merge(type, 1L, Long::sum);
                }
            }
        }

        return new ProfileSummaryResponse(entries.size(), countsByType, countsByStatus);
    }
}
