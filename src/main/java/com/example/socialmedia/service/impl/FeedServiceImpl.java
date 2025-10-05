package com.example.socialmedia.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.example.socialmedia.model.mssql.Follower;
import com.example.socialmedia.model.mongodb.Post;
import com.example.socialmedia.repository.mssql.FollowerRepository;
import com.example.socialmedia.repository.mongodb.PostRepository;
import com.example.socialmedia.service.FeedService;
import com.example.socialmedia.service.RedisCacheService;
import com.example.socialmedia.service.UserService;
import com.example.socialmedia.exception.ResourceNotFoundException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FeedServiceImpl implements FeedService {

    private static final Logger log = LoggerFactory.getLogger(FeedServiceImpl.class);
    private static final String FEED_CACHE_KEY_PREFIX = "user:feed:";
    private static final Duration FEED_TTL = Duration.ofMinutes(5);

    private final FollowerRepository followerRepository;
    private final PostRepository postRepository;
    private final UserService userService;
    private final RedisCacheService redisCacheService;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    public FeedServiceImpl(FollowerRepository followerRepository,
                           PostRepository postRepository,
                           UserService userService,
                           RedisCacheService redisCacheService,
                           StringRedisTemplate stringRedisTemplate,
                           ObjectMapper objectMapper) {
        this.followerRepository = followerRepository;
        this.postRepository = postRepository;
        this.userService = userService;
        this.redisCacheService = redisCacheService;
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<Post> getUserFeed(Long userId) throws ResourceNotFoundException {
        // 1. Check for user existence (SQL Server)
        userService.findUserById(userId);

        String cacheKey = FEED_CACHE_KEY_PREFIX + userId;

        // 2. Robust Cache Retrieval (Deserialize JSON String)
        String cachedData = stringRedisTemplate.opsForValue().get(cacheKey);

        if (cachedData != null) {
            try {
                List<Post> cachedFeed = objectMapper.readValue(cachedData, new TypeReference<List<Post>>() {});
                log.info("Feed for user {} retrieved from cache. Size: {}", userId, cachedFeed.size());
                return cachedFeed;

            } catch (Exception e) {
                log.error("Failed to deserialize cached feed for user {}. Deleting cache key.", userId, e);
                stringRedisTemplate.delete(cacheKey);
            }
        }

        // 3. Database Fetch (SQL Server & MongoDB)
        List<Follower> follows = followerRepository.findAllByFollowerId(userId);

        if (follows.isEmpty()) {
            log.info("User {} is not following anyone. Returning empty feed.", userId);
            return Collections.emptyList();
        }

        Set<Long> followeeIds = follows.stream()
                .map(Follower::getFolloweeId)
                .collect(Collectors.toSet());
        log.debug("User {} follows IDs: {}", userId, followeeIds);

        List<Post> userFeed = postRepository.findByUserIdInOrderByTimestampDesc(followeeIds.stream().toList());
        log.info("Feed for user {} fetched from DB. Size: {}", userId, userFeed.size());

        // 4. Cache Update (Serialize to JSON String)
        try {
            String feedJson = objectMapper.writeValueAsString(userFeed);
            stringRedisTemplate.opsForValue().set(cacheKey, feedJson, FEED_TTL);
            log.info("Feed for user {} successfully cached with TTL {}.", userId, FEED_TTL);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize feed for user {} for caching.", userId, e);
        } catch (Exception e) {
            log.error("Error setting data in Redis for user {}. Error: {}", userId, e.getMessage(), e);
        }

        return userFeed;
    }

    /**
     * Retrieves the top N trending posts by fetching IDs from Redis and then
     * fetching the full documents from MongoDB.
     */
    public List<Post> getTrendingFeed() {
        // 1. Fetch the top 50 Post IDs from the Redis Sorted Set (ZSet)
        List<String> trendingIds = redisCacheService.getTrendingPosts(0, 49);

        if (trendingIds.isEmpty()) {
            log.info("No posts found in the trending feed.");
            return Collections.emptyList();
        }

        // 2. Fetch the full Post documents from MongoDB using the list of IDs
        List<Post> trendingPosts = postRepository.findAllById(trendingIds);
        log.info("Retrieved {} trending posts from MongoDB.", trendingPosts.size());

        return trendingPosts;
    }
}