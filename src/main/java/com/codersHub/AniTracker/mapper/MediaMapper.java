package com.codersHub.AniTracker.mapper;

import com.codersHub.AniTracker.dto.MediaRequest;
import com.codersHub.AniTracker.dto.MediaResponse;
import com.codersHub.AniTracker.entity.Media;
import org.springframework.stereotype.Component;

@Component
public class MediaMapper {

    public Media toMedia(MediaRequest mediaRequest) {

        Media media = new Media();

        media.setName(mediaRequest.getName());
        media.setAlternativeTitles(mediaRequest.getAlternativeTitles());
        media.setDescription(mediaRequest.getDescription());
        media.setType(mediaRequest.getType());
        media.setGenres(mediaRequest.getGenres());
        media.setReleaseDate(mediaRequest.getReleaseDate());
        media.setReleaseYear(mediaRequest.getReleaseYear());
        media.setTotalEpisodes(mediaRequest.getTotalEpisodes());
        media.setTotalSeasons(mediaRequest.getTotalSeasons());
        media.setRuntimeMinutes(mediaRequest.getRuntimeMinutes());
        media.setWatchPlatforms(mediaRequest.getWatchPlatforms());

        return media;
    }

    public MediaResponse toMediaResponse(Media media) {

        MediaResponse response = new MediaResponse();

        response.setId(media.getId());
        response.setName(media.getName());
        response.setAlternativeTitles(media.getAlternativeTitles());
        response.setDescription(media.getDescription());
        response.setType(media.getType());
        response.setGenres(media.getGenres());
        response.setReleaseDate(media.getReleaseDate());
        response.setReleaseYear(media.getReleaseYear());
        response.setTotalEpisodes(media.getTotalEpisodes());
        response.setTotalSeasons(media.getTotalSeasons());
        response.setRuntimeMinutes(media.getRuntimeMinutes());
        response.setWatchPlatforms(media.getWatchPlatforms());

        return response;
    }
}
