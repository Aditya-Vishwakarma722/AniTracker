package com.codersHub.AniTracker.service;

import com.codersHub.AniTracker.entity.Media;
import com.codersHub.AniTracker.entity.MediaType;
import com.codersHub.AniTracker.exception.ResourceNotFoundException;
import com.codersHub.AniTracker.repository.MediaRepository;
import com.codersHub.AniTracker.repository.UserMediaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class MediaService {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 20;
    private static final int MAX_SIZE = 100;

    private final MediaRepository mediaRepository;
    private final MongoTemplate mongoTemplate;
    private final UserMediaRepository userMediaRepository;

    public MediaService(
            MediaRepository mediaRepository,
            MongoTemplate mongoTemplate,
            UserMediaRepository userMediaRepository) {
        this.mediaRepository = mediaRepository;
        this.mongoTemplate = mongoTemplate;
        this.userMediaRepository = userMediaRepository;
    }

    //SAVE MEDIA
    public Media SaveMedia(Media media){
        return mediaRepository.save(media);
    }

    //GET ALL MEDIA
    public List<Media> GetAllMedia() { return mediaRepository.findAll(); }

    //SEARCH & FILTER MEDIA
    public List<Media> searchMedia(
            String search,
            MediaType type,
            String genre,
            Integer releaseYear,
            String platform,
            Integer page,
            Integer size) {
        List<Criteria> filters = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            String escaped = Pattern.quote(search.trim());
            filters.add(new Criteria().orOperator(
                    Criteria.where("name").regex(escaped, "i"),
                    Criteria.where("alternativeTitles").regex(escaped, "i")));
        }
        if (type != null) {
            filters.add(Criteria.where("type").is(type));
        }
        if (genre != null && !genre.isBlank()) {
            String escapedGenre = "^" + Pattern.quote(genre.trim()) + "$";
            filters.add(Criteria.where("genres").regex(escapedGenre, "i"));
        }
        if (releaseYear != null) {
            filters.add(Criteria.where("releaseYear").is(releaseYear));
        }
        if (platform != null && !platform.isBlank()) {
            String escapedPlatform = "^" + Pattern.quote(platform.trim()) + "$";
            filters.add(Criteria.where("watchPlatforms.platformName").regex(escapedPlatform, "i"));
        }

        Query query = new Query();
        if (!filters.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(filters));
        }

        int safePage = (page != null && page >= 0) ? page : DEFAULT_PAGE;
        int safeSize = (size != null && size > 0) ? Math.min(size, MAX_SIZE) : DEFAULT_SIZE;
        query.with(PageRequest.of(safePage, safeSize));

        return mongoTemplate.find(query, Media.class);
    }

    //GET MEDIA BY ID
    public Media getMediaById(String id){ return mediaRepository.findById(id)
            .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Media not found with id: " + id
                    )
            );
    }

    //UPDATE MEDIA BY ID
    public Media updateMedia(String id, Media media){
        Media existingMedia = mediaRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Media not found with id: " + id
                        )
                );

        existingMedia.setName(media.getName());
        existingMedia.setAlternativeTitles(media.getAlternativeTitles());
        existingMedia.setDescription(media.getDescription());
        existingMedia.setType(media.getType());
        existingMedia.setGenres(media.getGenres());
        existingMedia.setReleaseDate(media.getReleaseDate());
        existingMedia.setReleaseYear(media.getReleaseYear());
        existingMedia.setTotalEpisodes(media.getTotalEpisodes());
        existingMedia.setTotalSeasons(media.getTotalSeasons());
        existingMedia.setRuntimeMinutes(media.getRuntimeMinutes());
        existingMedia.setWatchPlatforms(media.getWatchPlatforms());

        return mediaRepository.save(existingMedia);
    }

    //DELETE MEDIA BY ID
    public void deleteMedia(String id){
        if (!mediaRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Media not found with id: " + id
            );
        }
        userMediaRepository.deleteByMediaId(id);
        mediaRepository.deleteById(id);
    }

}
