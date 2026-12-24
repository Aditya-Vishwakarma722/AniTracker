package com.codersHub.AniTracker.repository;

import com.codersHub.AniTracker.entity.UserMedia;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UserMediaRepository extends MongoRepository<UserMedia, String> {

    List<UserMedia> findByUserId(String userId);

    Optional<UserMedia> findByUserIdAndMediaId(String userId, String mediaId);

    boolean existsByUserIdAndMediaId(String userId, String mediaId);

    void deleteByMediaId(String mediaId);
}
