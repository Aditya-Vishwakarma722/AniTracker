package com.codersHub.AniTracker.controller;

import com.codersHub.AniTracker.dto.MediaRequest;
import com.codersHub.AniTracker.dto.MediaResponse;
import com.codersHub.AniTracker.entity.Media;
import com.codersHub.AniTracker.entity.MediaType;
import com.codersHub.AniTracker.service.MediaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.codersHub.AniTracker.mapper.MediaMapper;
import java.util.List;

@RestController
@RequestMapping("/api/media")
public class MediaController {

    private final MediaService mediaService;
    private final MediaMapper mediaMapper;

    public MediaController(MediaService mediaService, MediaMapper mediaMapper) {
        this.mediaService = mediaService;
        this.mediaMapper = mediaMapper;
    }

    @PostMapping
    public MediaResponse createMedia(@Valid @RequestBody MediaRequest mediaRequest){
        Media media = mediaMapper.toMedia(mediaRequest);
        Media savedMedia = mediaService.SaveMedia(media);
        return mediaMapper.toMediaResponse(savedMedia);
    }

    @GetMapping
    public List<MediaResponse> getMedia(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) MediaType type,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) Integer releaseYear,
            @RequestParam(required = false) String platform,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        boolean hasFilterOrPagination = search != null
                || type != null
                || genre != null
                || releaseYear != null
                || platform != null
                || page != null
                || size != null;

        List<Media> mediaList = hasFilterOrPagination
                ? mediaService.searchMedia(search, type, genre, releaseYear, platform, page, size)
                : mediaService.GetAllMedia();

        return mediaList.stream().map(mediaMapper::toMediaResponse).toList();
    }

    @GetMapping("/{id}")
    public MediaResponse getMediaById(@PathVariable String id){
        Media media = mediaService.getMediaById(id);
        return mediaMapper.toMediaResponse(media);
    }

    @PutMapping("/{id}")
    public MediaResponse updateMedia(@Valid @RequestBody MediaRequest mediaRequest, @PathVariable String id){
        Media media = mediaMapper.toMedia(mediaRequest);
        Media updatedMedia = mediaService.updateMedia(id, media);
        return mediaMapper.toMediaResponse(updatedMedia);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMediaById(@PathVariable String id){
        mediaService.deleteMedia(id);
        return ResponseEntity.noContent().build();
    }
}
