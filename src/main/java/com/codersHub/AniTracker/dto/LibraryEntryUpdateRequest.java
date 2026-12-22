package com.codersHub.AniTracker.dto;

import com.codersHub.AniTracker.entity.MediaStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LibraryEntryUpdateRequest {

    @NotNull(message = "Media status is required")
    private MediaStatus status;

    @Min(value = 0, message = "Episodes watched cannot be negative")
    private Integer episodesWatched = 0;

    @Min(value = 0, message = "Seasons watched cannot be negative")
    private Integer seasonsWatched = 0;
}
