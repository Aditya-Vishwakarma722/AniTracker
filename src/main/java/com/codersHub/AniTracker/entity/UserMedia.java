package com.codersHub.AniTracker.entity;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Document(collection = "user_media")
@CompoundIndex(name = "user_media_unique", def = "{'userId': 1, 'mediaId': 1}", unique = true)
public class UserMedia {

    @Id
    private String id;

    @NotBlank(message = "User ID is required")
    private String userId;

    @NotBlank(message = "Media ID is required")
    private String mediaId;

    @NotNull(message = "Media status is required")
    private MediaStatus status;

    @Min(value = 0, message = "Episodes watched cannot be negative")
    private Integer episodesWatched = 0;

    @Min(value = 0, message = "Seasons watched cannot be negative")
    private Integer seasonsWatched = 0;
}
