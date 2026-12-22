package com.codersHub.AniTracker.mapper;

import com.codersHub.AniTracker.dto.LibraryEntryResponse;
import com.codersHub.AniTracker.entity.Media;
import com.codersHub.AniTracker.entity.UserMedia;
import org.springframework.stereotype.Component;

@Component
public class LibraryMapper {

    public LibraryEntryResponse toResponse(UserMedia entry, Media media) {
        LibraryEntryResponse response = new LibraryEntryResponse();
        response.setId(entry.getId());
        response.setUserId(entry.getUserId());
        response.setMediaId(entry.getMediaId());
        response.setStatus(entry.getStatus());
        response.setEpisodesWatched(entry.getEpisodesWatched());
        response.setSeasonsWatched(entry.getSeasonsWatched());

        if (media != null) {
            response.setMediaName(media.getName());
            response.setMediaType(media.getType());
            response.setTotalEpisodes(media.getTotalEpisodes());
            response.setTotalSeasons(media.getTotalSeasons());
        }

        return response;
    }
}
