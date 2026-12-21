package com.codersHub.AniTracker.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WatchPlatform {

    @NotBlank(message = "Platform name is required")
    private String platformName;

    private String url;
}
