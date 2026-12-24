package com.codersHub.AniTracker.service;
import com.codersHub.AniTracker.entity.Media;
import com.codersHub.AniTracker.entity.MediaType;
import com.codersHub.AniTracker.entity.WatchPlatform;
import com.codersHub.AniTracker.exception.ResourceNotFoundException;
import com.codersHub.AniTracker.repository.MediaRepository;
import com.codersHub.AniTracker.repository.UserMediaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MediaServiceTest {

    @Mock
    private MediaRepository mediaRepository;

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private UserMediaRepository userMediaRepository;

    @InjectMocks
    private MediaService mediaService;

    @Test
    void GetAllMediaTest(){
        Media media = new Media();
        media.setName("Attack on Titan");

        List<Media> expectedMedia = List.of(media);

        when(mediaRepository.findAll()).thenReturn(expectedMedia);

        List<Media> actualMedia = mediaService.GetAllMedia();

        assertEquals(expectedMedia,actualMedia);
        verify(mediaRepository).findAll();

    }

    @Test
    void GetNoMediaTest(){
        Media media = new Media();
        List<Media> mediaList = List.of();

        when(mediaRepository.findAll()).thenReturn(mediaList);

        List<Media> actualMedia = mediaService.GetAllMedia();

        assertEquals(mediaList,actualMedia);
        verify(mediaRepository).findAll();
    }

    @Test
    void GetMediaByIdTest(){
        String id = "123";
        Media expectedMedia = new Media();
        expectedMedia.setId(id);
        expectedMedia.setName("Tokyo Ghoul");

        when(mediaRepository.findById(id)).thenReturn(java.util.Optional.of(expectedMedia));

        Media actualMedia = mediaService.getMediaById(id);

        assertEquals(expectedMedia,actualMedia);
        verify(mediaRepository).findById(id);
    }

    @Test
    void GetMediaByIdNotFound(){
        String id = "999";
        when(mediaRepository.findById(id)).thenReturn(java.util.Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> mediaService.getMediaById(id)
        );
        verify(mediaRepository).findById(id);
    }

    @Test
    void SaveMediaTest(){
        Media media = new Media();
        media.setName("One Piece");

        when(mediaRepository.save(media)).thenReturn(media);

        Media savedMedia = mediaService.SaveMedia(media);

        assertEquals(media,savedMedia);
        verify(mediaRepository).save(media);
    }



    @Test
    void UpdateMediaTest() {
        String id = "123";

        Media existingMedia = new Media();
        existingMedia.setId(id);
        existingMedia.setName("One Piece");
        existingMedia.setDescription("Original description");
        existingMedia.setType(MediaType.ANIME);

        Media updatedMedia = new Media();
        updatedMedia.setName("One Piece");
        updatedMedia.setAlternativeTitles(List.of("Wan Pisu"));
        updatedMedia.setDescription("Updated description");
        updatedMedia.setType(MediaType.ANIME);
        updatedMedia.setGenres(List.of("Action", "Adventure"));
        updatedMedia.setReleaseDate(LocalDate.of(1999, 10, 20));
        updatedMedia.setReleaseYear(1999);
        updatedMedia.setTotalEpisodes(1100);
        updatedMedia.setTotalSeasons(20);
        updatedMedia.setRuntimeMinutes(24);
        updatedMedia.setWatchPlatforms(List.of(
                new WatchPlatform("Crunchyroll", "https://www.crunchyroll.com")
        ));

        when(mediaRepository.findById(id))
                .thenReturn(java.util.Optional.of(existingMedia));

        when(mediaRepository.save(existingMedia))
                .thenReturn(existingMedia);

        Media result = mediaService.updateMedia(id, updatedMedia);

        assertEquals("One Piece", result.getName());
        assertEquals(List.of("Wan Pisu"), result.getAlternativeTitles());
        assertEquals("Updated description", result.getDescription());
        assertEquals(MediaType.ANIME, result.getType());
        assertEquals(List.of("Action", "Adventure"), result.getGenres());
        assertEquals(LocalDate.of(1999, 10, 20), result.getReleaseDate());
        assertEquals(1999, result.getReleaseYear());
        assertEquals(1100, result.getTotalEpisodes());
        assertEquals(20, result.getTotalSeasons());
        assertEquals(24, result.getRuntimeMinutes());
        assertEquals(1, result.getWatchPlatforms().size());
        assertEquals("Crunchyroll", result.getWatchPlatforms().get(0).getPlatformName());

        verify(mediaRepository).findById(id);
        verify(mediaRepository).save(existingMedia);
    }



    @Test
    void UpdateMediaNotFoundTest() {
        String id = "999";

        Media updatedMedia = new Media();
        updatedMedia.setName("One Piece");

        when(mediaRepository.findById(id))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> mediaService.updateMedia(id, updatedMedia)
        );

        verify(mediaRepository).findById(id);
        verify(mediaRepository, never()).save(any(Media.class));
    }

    @Test
    void DeleteMediaTest(){
        String id = "999";

        when(mediaRepository.existsById(id)).thenReturn(true);

        mediaService.deleteMedia(id);

        verify(mediaRepository).existsById(id);
        verify(userMediaRepository).deleteByMediaId(id);
        verify(mediaRepository).deleteById(id);
    }

    @Test
    void DeleteMediaByIdNotFound(){
        String id = "999";
        when(mediaRepository.existsById(id)).thenReturn(false);
        assertThrows(
                ResourceNotFoundException.class,
                () -> mediaService.deleteMedia(id)
        );

        verify(mediaRepository).existsById(id);
        verify(userMediaRepository, never()).deleteByMediaId(id);
        verify(mediaRepository,never()).deleteById(id);
    }

    @Test
    void searchMediaAppliesFiltersAndPagination() {
        Media media = new Media();
        media.setName("Vinland Saga");
        media.setType(MediaType.ANIME);

        when(mongoTemplate.find(any(Query.class), eq(Media.class)))
                .thenReturn(List.of(media));

        List<Media> results = mediaService.searchMedia(
                "Vinland", MediaType.ANIME, "Action", 2019, "Crunchyroll", 1, 10);

        assertEquals(1, results.size());
        assertEquals("Vinland Saga", results.get(0).getName());

        ArgumentCaptor<Query> queryCaptor = ArgumentCaptor.forClass(Query.class);
        verify(mongoTemplate).find(queryCaptor.capture(), eq(Media.class));
        Query captured = queryCaptor.getValue();
        assertEquals(10, captured.getLimit());
        assertEquals(10L, captured.getSkip());
        assertTrue(captured.getQueryObject().containsKey("$and"));
    }
}
