package com.codersHub.AniTracker.entity;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Document
public class Media {
    @Id
    private String id;

    @NotBlank(message = "Name is Required!")
    @Indexed
    private String name;

    private List<String> alternativeTitles;

    private String description;

    @NotNull(message = "Media Type should not be Null!")
    @Indexed
    private MediaType type;

    @Indexed
    private List<String> genres;

    private LocalDate releaseDate;

    @Min(value = 1888, message = "Release year must be valid!")
    private Integer releaseYear;

    @Min(value = 1, message = "Total episodes must be at least 1!")
    private Integer totalEpisodes;

    @Min(value = 1, message = "Total seasons must be at least 1!")
    private Integer totalSeasons;

    @Min(value = 1, message = "Runtime must be at least 1 minute!")
    private Integer runtimeMinutes;

    private List<@Valid WatchPlatform> watchPlatforms;
}
