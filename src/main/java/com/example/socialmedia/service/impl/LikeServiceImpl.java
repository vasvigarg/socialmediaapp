package com.example.socialmedia.service.impl;

import com.example.socialmedia.model.mssql.Like;
import com.example.socialmedia.repository.mssql.LikeRepository;
import com.example.socialmedia.service.LikeService;
import com.example.socialmedia.service.UserService;
import com.example.socialmedia.service.PostService;
import com.example.socialmedia.service.RedisCacheService;
import com.example.socialmedia.exception.ResourceNotFoundException;
import com.example.socialmedia.exception.DataConflictException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LikeServiceImpl implements LikeService {

    private final LikeRepository likeRepository;
    private final UserService userService;
    private final PostService postService;
    private final RedisCacheService redisCacheService;

    public LikeServiceImpl(LikeRepository likeRepository, UserService userService, PostService postService, RedisCacheService redisCacheService) {
        this.likeRepository = likeRepository;
        this.userService = userService;
        this.postService = postService;
        this.redisCacheService = redisCacheService;
    }

    @Override
    @Transactional
    public void likePost(Long userId, String postId) throws ResourceNotFoundException, DataConflictException {
        userService.findUserById(userId);
        postService.findPostById(postId);

        if (likeRepository.findByUserIdAndPostId(userId, postId).isPresent()) {
            throw new DataConflictException("User " + userId + " already liked post " + postId);
        }

        Like newLike = new Like();
        newLike.setUserId(userId);
        newLike.setPostId(postId);
        likeRepository.save(newLike);

        postService.incrementLikeCount(postId);

        redisCacheService.incrementPostScore(postId, 1.0);
    }

    @Override
    @Transactional
    public void unlikePost(Long userId, String postId) throws ResourceNotFoundException {
        int deletedCount = likeRepository.deleteByUserIdAndPostId(userId, postId);

        if (deletedCount > 0) {
            postService.decrementLikeCount(postId);

            redisCacheService.incrementPostScore(postId, -1.0);
        }
    }

    @Override
    public long getLikeCount(String postId) {
        try {
            return postService.findPostById(postId).getLikeCount();
        } catch (ResourceNotFoundException e) {
            return 0;
        }
    }
}
