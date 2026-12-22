package com.codersHub.AniTracker.service;

import com.codersHub.AniTracker.dto.LibraryEntryRequest;
import com.codersHub.AniTracker.dto.LibraryEntryResponse;
import com.codersHub.AniTracker.dto.LibraryEntryUpdateRequest;
import com.codersHub.AniTracker.entity.Media;
import com.codersHub.AniTracker.entity.MediaStatus;
import com.codersHub.AniTracker.entity.MediaType;
import com.codersHub.AniTracker.entity.UserMedia;
import com.codersHub.AniTracker.exception.DuplicateResourceException;
import com.codersHub.AniTracker.exception.ResourceNotFoundException;
import com.codersHub.AniTracker.mapper.LibraryMapper;
import com.codersHub.AniTracker.repository.MediaRepository;
import com.codersHub.AniTracker.repository.UserMediaRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LibraryService {

    private final UserMediaRepository userMediaRepository;
    private final MediaRepository mediaRepository;
    private final LibraryMapper libraryMapper;

    public LibraryService(
            UserMediaRepository userMediaRepository,
            MediaRepository mediaRepository,
            LibraryMapper libraryMapper) {
        this.userMediaRepository = userMediaRepository;
        this.mediaRepository = mediaRepository;
        this.libraryMapper = libraryMapper;
    }

    public LibraryEntryResponse addToLibrary(String userId, LibraryEntryRequest request) {
        Media media = mediaRepository.findById(request.getMediaId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Media not found with id: " + request.getMediaId()));

        if (userMediaRepository.existsByUserIdAndMediaId(userId, request.getMediaId())) {
            throw new DuplicateResourceException("Media is already in your library");
        }

        int episodesWatched = request.getEpisodesWatched() != null ? request.getEpisodesWatched() : 0;
        int seasonsWatched = request.getSeasonsWatched() != null ? request.getSeasonsWatched() : 0;
        validateProgress(episodesWatched, seasonsWatched, media);

        UserMedia entry = new UserMedia();
        entry.setUserId(userId);
        entry.setMediaId(media.getId());
        entry.setStatus(request.getStatus());
        entry.setEpisodesWatched(episodesWatched);
        entry.setSeasonsWatched(seasonsWatched);

        UserMedia saved = userMediaRepository.save(entry);
        return libraryMapper.toResponse(saved, media);
    }

    public List<LibraryEntryResponse> getUserLibrary(
            String userId, MediaType type, MediaStatus status) {
        List<UserMedia> entries = userMediaRepository.findByUserId(userId);
        if (entries.isEmpty()) {
            return List.of();
        }

        List<String> mediaIds = entries.stream().map(UserMedia::getMediaId).distinct().toList();
        Map<String, Media> mediaMap = new HashMap<>();
        for (Media media : mediaRepository.findAllById(mediaIds)) {
            mediaMap.put(media.getId(), media);
        }

        return entries.stream()
                .filter(entry -> status == null || entry.getStatus() == status)
                .filter(entry -> {
                    if (type == null) {
                        return true;
                    }
                    Media media = mediaMap.get(entry.getMediaId());
                    return media != null && media.getType() == type;
                })
                .map(entry -> libraryMapper.toResponse(entry, mediaMap.get(entry.getMediaId())))
                .toList();
    }

    public LibraryEntryResponse updateLibraryEntry(
            String userId, String entryId, LibraryEntryUpdateRequest request) {
        UserMedia entry = findOwnedEntry(userId, entryId);
        Media media = mediaRepository.findById(entry.getMediaId()).orElse(null);

        int episodesWatched = request.getEpisodesWatched() != null ? request.getEpisodesWatched() : 0;
        int seasonsWatched = request.getSeasonsWatched() != null ? request.getSeasonsWatched() : 0;
        if (media != null) {
            validateProgress(episodesWatched, seasonsWatched, media);
        }

        entry.setStatus(request.getStatus());
        entry.setEpisodesWatched(episodesWatched);
        entry.setSeasonsWatched(seasonsWatched);

        UserMedia saved = userMediaRepository.save(entry);
        return libraryMapper.toResponse(saved, media);
    }

    public void removeFromLibrary(String userId, String entryId) {
        UserMedia entry = findOwnedEntry(userId, entryId);
        userMediaRepository.delete(entry);
    }

    private UserMedia findOwnedEntry(String userId, String entryId) {
        UserMedia entry = userMediaRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Library entry not found with id: " + entryId));

        if (!entry.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Library entry not found with id: " + entryId);
        }
        return entry;
    }

    private void validateProgress(int episodesWatched, int seasonsWatched, Media media) {
        if (media.getTotalEpisodes() != null && episodesWatched > media.getTotalEpisodes()) {
            throw new IllegalArgumentException(
                    "Episodes watched cannot exceed total episodes (" + media.getTotalEpisodes() + ")");
        }
        if (media.getTotalSeasons() != null && seasonsWatched > media.getTotalSeasons()) {
            throw new IllegalArgumentException(
                    "Seasons watched cannot exceed total seasons (" + media.getTotalSeasons() + ")");
        }
    }
}
