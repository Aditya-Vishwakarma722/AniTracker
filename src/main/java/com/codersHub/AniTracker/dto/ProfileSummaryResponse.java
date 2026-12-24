package com.codersHub.AniTracker.dto;

import com.codersHub.AniTracker.entity.MediaStatus;
import com.codersHub.AniTracker.entity.MediaType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProfileSummaryResponse {

    private long totalEntries;
    private long totalEpisodesWatched;
    private Map<MediaType, Long> countsByType;
    private Map<MediaStatus, Long> countsByStatus;
}
