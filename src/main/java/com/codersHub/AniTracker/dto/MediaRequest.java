package com.codersHub.AniTracker.dto;

import com.codersHub.AniTracker.entity.MediaType;
import com.codersHub.AniTracker.entity.WatchPlatform;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class MediaRequest {

    @NotBlank(message = "Name is required")
    private String name;

    private List<String> alternativeTitles;

    private String description;

    @NotNull(message = "Media type is required")
    private MediaType type;

    private List<String> genres;

    private LocalDate releaseDate;

    @Min(value = 1888, message = "Release year must be valid")
    private Integer releaseYear;

    @Min(value = 1, message = "Total episodes must be at least 1")
    private Integer totalEpisodes;

    @Min(value = 1, message = "Total seasons must be at least 1")
    private Integer totalSeasons;

    @Min(value = 1, message = "Runtime must be at least 1 minute")
    private Integer runtimeMinutes;

    private List<@Valid WatchPlatform> watchPlatforms;
}
