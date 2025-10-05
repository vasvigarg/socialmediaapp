package com.example.socialmedia.service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RedisCacheService {

    private static final String TRENDING_POSTS_KEY = "trending:posts";
    private final RedisTemplate<String, Object> redisTemplate;

    public RedisCacheService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Increments the score (like count) of a post in the trending sorted set.
     * Uses ZINCRBY, which is atomic.
     */
    public Double incrementPostScore(String postId, double delta) {
        // Increment the score for a member (postId) in the sorted set
        return redisTemplate.opsForZSet().incrementScore(TRENDING_POSTS_KEY, postId, delta);
    }

    /**
     * Fetches top N trending post IDs from the sorted set.
     * Uses ZREVRANGE to get posts by score in descending order.
     *
     * @param start The starting zero-based index (e.g., 0 for the first post).
     * @param end The ending zero-based index (e.g., 9 for the 10th post).
     * @return A List of post IDs (Strings).
     */
    public List<String> getTrendingPosts(long start, long end) {
        Set<Object> trendingSet = redisTemplate.opsForZSet().reverseRange(TRENDING_POSTS_KEY, start, end);

        if (trendingSet == null) {
            return Collections.emptyList();
        }

        // The members of the ZSet are stored as Objects but are logically Post IDs (Strings)
        return trendingSet.stream()
                .map(Object::toString)
                .collect(Collectors.toList());
    }
}
