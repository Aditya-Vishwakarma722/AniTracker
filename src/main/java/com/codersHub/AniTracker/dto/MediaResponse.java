package com.codersHub.AniTracker.dto;

import com.codersHub.AniTracker.entity.MediaType;
import com.codersHub.AniTracker.entity.WatchPlatform;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class MediaResponse {

    private String id;
    private String name;
    private List<String> alternativeTitles;
    private String description;
    private MediaType type;
    private List<String> genres;
    private LocalDate releaseDate;
    private Integer releaseYear;
    private Integer totalEpisodes;
    private Integer totalSeasons;
    private Integer runtimeMinutes;
    private List<WatchPlatform> watchPlatforms;
}
