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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibraryServiceTest {

    @Mock
    private UserMediaRepository userMediaRepository;

    @Mock
    private MediaRepository mediaRepository;

    private LibraryService libraryService;

    @BeforeEach
    void setUp() {
        libraryService = new LibraryService(userMediaRepository, mediaRepository, new LibraryMapper());
    }

    @Test
    void addToLibrarySuccess() {
        Media media = new Media();
        media.setId("m1");
        media.setName("Vinland Saga");
        media.setType(MediaType.ANIME);
        media.setTotalEpisodes(24);

        LibraryEntryRequest request = new LibraryEntryRequest();
        request.setMediaId("m1");
        request.setStatus(MediaStatus.IN_PROGRESS);
        request.setEpisodesWatched(12);

        when(mediaRepository.findById("m1")).thenReturn(Optional.of(media));
        when(userMediaRepository.existsByUserIdAndMediaId("u1", "m1")).thenReturn(false);
        when(userMediaRepository.save(any(UserMedia.class))).thenAnswer(inv -> {
            UserMedia saved = inv.getArgument(0);
            saved.setId("e1");
            return saved;
        });

        LibraryEntryResponse response = libraryService.addToLibrary("u1", request);

        assertEquals("e1", response.getId());
        assertEquals("Vinland Saga", response.getMediaName());
        assertEquals(MediaStatus.IN_PROGRESS, response.getStatus());
        assertEquals(12, response.getEpisodesWatched());
    }

    @Test
    void addToLibraryDuplicateThrowsConflict() {
        Media media = new Media();
        media.setId("m1");

        LibraryEntryRequest request = new LibraryEntryRequest();
        request.setMediaId("m1");
        request.setStatus(MediaStatus.PLANNED);

        when(mediaRepository.findById("m1")).thenReturn(Optional.of(media));
        when(userMediaRepository.existsByUserIdAndMediaId("u1", "m1")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> libraryService.addToLibrary("u1", request));
        verify(userMediaRepository, never()).save(any());
    }

    @Test
    void addToLibraryExceedingTotalEpisodesThrowsBadRequest() {
        Media media = new Media();
        media.setId("m1");
        media.setTotalEpisodes(24);

        LibraryEntryRequest request = new LibraryEntryRequest();
        request.setMediaId("m1");
        request.setStatus(MediaStatus.IN_PROGRESS);
        request.setEpisodesWatched(25);

        when(mediaRepository.findById("m1")).thenReturn(Optional.of(media));
        when(userMediaRepository.existsByUserIdAndMediaId("u1", "m1")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> libraryService.addToLibrary("u1", request));
        verify(userMediaRepository, never()).save(any());
    }

    @Test
    void getUserLibraryFiltersByTypeAndStatus() {
        UserMedia e1 = new UserMedia();
        e1.setId("e1");
        e1.setUserId("u1");
        e1.setMediaId("m1");
        e1.setStatus(MediaStatus.IN_PROGRESS);

        UserMedia e2 = new UserMedia();
        e2.setId("e2");
        e2.setUserId("u1");
        e2.setMediaId("m2");
        e2.setStatus(MediaStatus.COMPLETED);

        Media m1 = new Media();
        m1.setId("m1");
        m1.setName("Vinland Saga");
        m1.setType(MediaType.ANIME);

        Media m2 = new Media();
        m2.setId("m2");
        m2.setName("Interstellar");
        m2.setType(MediaType.MOVIE);

        when(userMediaRepository.findByUserId("u1")).thenReturn(List.of(e1, e2));
        when(mediaRepository.findAllById(List.of("m1", "m2"))).thenReturn(List.of(m1, m2));

        List<LibraryEntryResponse> filtered =
                libraryService.getUserLibrary("u1", MediaType.ANIME, MediaStatus.IN_PROGRESS);

        assertEquals(1, filtered.size());
        assertEquals("Vinland Saga", filtered.get(0).getMediaName());
    }

    @Test
    void updateLibraryEntryOwnedByAnotherUserThrowsNotFound() {
        UserMedia entry = new UserMedia();
        entry.setId("e1");
        entry.setUserId("other-user");
        entry.setMediaId("m1");

        LibraryEntryUpdateRequest request = new LibraryEntryUpdateRequest();
        request.setStatus(MediaStatus.COMPLETED);

        when(userMediaRepository.findById("e1")).thenReturn(Optional.of(entry));

        assertThrows(ResourceNotFoundException.class,
                () -> libraryService.updateLibraryEntry("u1", "e1", request));
        verify(userMediaRepository, never()).save(any());
    }

    @Test
    void removeFromLibrarySuccess() {
        UserMedia entry = new UserMedia();
        entry.setId("e1");
        entry.setUserId("u1");
        entry.setMediaId("m1");

        when(userMediaRepository.findById("e1")).thenReturn(Optional.of(entry));

        libraryService.removeFromLibrary("u1", "e1");

        verify(userMediaRepository).delete(entry);
    }
}
