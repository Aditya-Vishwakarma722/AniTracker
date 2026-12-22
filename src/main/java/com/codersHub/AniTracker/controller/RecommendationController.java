package com.codersHub.AniTracker.controller;

import com.codersHub.AniTracker.dto.MediaResponse;
import com.codersHub.AniTracker.service.RecommendationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping
    public List<MediaResponse> getRecommendations(
            Authentication authentication,
            @RequestParam(required = false) Integer limit) {
        return recommendationService.getRecommendations(authentication.getName(), limit);
    }
}
