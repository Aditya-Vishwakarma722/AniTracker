package com.codersHub.AniTracker.dto;

import com.codersHub.AniTracker.entity.MediaStatus;
import com.codersHub.AniTracker.entity.MediaType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LibraryEntryResponse {

    private String id;
    private String userId;
    private String mediaId;
    private String mediaName;
    private MediaType mediaType;
    private Integer totalEpisodes;
    private Integer totalSeasons;
    private MediaStatus status;
    private Integer episodesWatched;
    private Integer seasonsWatched;
}
