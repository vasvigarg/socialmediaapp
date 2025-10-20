package com.example.socialmedia.service;

import com.example.socialmedia.model.mssql.Follower;
import com.example.socialmedia.repository.mssql.FollowerRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Set;

@Service
public class CacheInvalidationService {

    private static final Logger log = LoggerFactory.getLogger(CacheInvalidationService.class);
    private static final String FEED_CACHE_KEY_PREFIX = "user:feed:";

    private final StringRedisTemplate stringRedisTemplate;
    private final FollowerRepository followerRepository;

    public CacheInvalidationService(StringRedisTemplate stringRedisTemplate,
                                    FollowerRepository followerRepository) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.followerRepository = followerRepository;
    }

    /**
     * Invalidates all cached feed entries for a specific user
     */
    public void invalidateUserFeed(Long userId) {
        try {
            Set<String> keys = stringRedisTemplate.keys(FEED_CACHE_KEY_PREFIX + userId + ":*");
            if (keys != null && !keys.isEmpty()) {
                stringRedisTemplate.delete(keys);
                log.info("Invalidated {} feed cache entries for user {}", keys.size(), userId);
            }
        } catch (Exception e) {
            log.error("Error invalidating feed cache for user {}: {}", userId, e.getMessage(), e);
        }
    }

    /**
     * Invalidates cached feeds for all followers of a specific user
     * Call this when a user creates/updates/deletes a post, or when someone likes/comments
     */
    public void invalidateFollowerFeeds(Long postAuthorId) {
        try {
            List<Follower> followers = followerRepository.findAllByFolloweeId(postAuthorId);

            if (followers.isEmpty()) {
                log.debug("User {} has no followers. No cache invalidation needed.", postAuthorId);
                return;
            }

            followers.forEach(follower -> {
                invalidateUserFeed(follower.getFollowerId());
            });

            log.info("Invalidated feeds for {} followers of user {}", followers.size(), postAuthorId);
        } catch (Exception e) {
            log.error("Error invalidating follower feeds for user {}: {}", postAuthorId, e.getMessage(), e);
        }
    }
}