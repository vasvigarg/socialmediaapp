package com.example.socialmedia.service.impl;

import com.example.socialmedia.dto.PostCreationDto;
import com.example.socialmedia.mapper.DtoMapper;
import com.example.socialmedia.model.mongodb.Post;
import com.example.socialmedia.repository.mongodb.PostRepository;
import com.example.socialmedia.service.PostService;
import com.example.socialmedia.service.UserService;
import com.example.socialmedia.service.CacheInvalidationService;
import com.example.socialmedia.util.InputSanitizer;
import com.example.socialmedia.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Optional;

@Service
public class PostServiceImpl implements PostService {

    private static final Logger log = LoggerFactory.getLogger(PostServiceImpl.class);

    private final PostRepository postRepository;
    private final UserService userService;
    private final InputSanitizer sanitizer;
    private final CacheInvalidationService cacheInvalidationService;

    public PostServiceImpl(PostRepository postRepository,
                           UserService userService,
                           InputSanitizer sanitizer,
                           CacheInvalidationService cacheInvalidationService) {
        this.postRepository = postRepository;
        this.userService = userService;
        this.sanitizer = sanitizer;
        this.cacheInvalidationService = cacheInvalidationService;
    }

    @Override
    public Post createPost(PostCreationDto postDto) {
        userService.findUserById(postDto.getUserId());

        Post post = DtoMapper.toPost(postDto);

        post.setContent(sanitizer.sanitize(postDto.getContent()));
        if (postDto.getLocation() != null) {
            post.setLocation(sanitizer.sanitize(postDto.getLocation()));
        }
        if (postDto.getTags() != null) {
            post.setTags(postDto.getTags().stream()
                    .map(sanitizer::sanitize)
                    .toList());
        }

        log.info("Creating new post for user: {}", postDto.getUserId());
        Post savedPost = postRepository.save(post);

        cacheInvalidationService.invalidateFollowerFeeds(postDto.getUserId());

        return savedPost;
    }

    @Override
    public Post findPostById(String id) throws ResourceNotFoundException {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with ID: " + id));
    }

    @Override
    public Post updatePost(String id, PostCreationDto postDto) throws ResourceNotFoundException {
        Post existingPost = findPostById(id);

        existingPost.setContent(sanitizer.sanitize(postDto.getContent()));
        if (postDto.getLocation() != null) {
            existingPost.setLocation(sanitizer.sanitize(postDto.getLocation()));
        }
        if (postDto.getTags() != null) {
            existingPost.setTags(postDto.getTags().stream()
                    .map(sanitizer::sanitize)
                    .toList());
        }

        log.info("Updating post with ID: {}", id);
        Post updatedPost = postRepository.save(existingPost);

        cacheInvalidationService.invalidateFollowerFeeds(existingPost.getUserId());

        return updatedPost;
    }

    @Override
    public boolean deletePost(String id) throws ResourceNotFoundException {
        Optional<Post> postOpt = postRepository.findById(id);
        if (postOpt.isEmpty()) {
            throw new ResourceNotFoundException("Post not found with ID: " + id);
        }

        Post post = postOpt.get();
        log.warn("Deleting post with ID: {}", id);
        postRepository.deleteById(id);

        cacheInvalidationService.invalidateFollowerFeeds(post.getUserId());

        return true;
    }

    @Override
    public void incrementLikeCount(String postId) throws ResourceNotFoundException {
        long updatedCount = postRepository.incrementLikeCountAtomically(postId);

        if (updatedCount == 0) {
            throw new ResourceNotFoundException("Post not found with ID: " + postId);
        }
        log.debug("Incremented like count for post ID: {}", postId);
    }

    @Override
    public void decrementLikeCount(String postId) throws ResourceNotFoundException {
        long updatedCount = postRepository.decrementLikeCountAtomically(postId);

        if (updatedCount == 0) {
            throw new ResourceNotFoundException("Post not found with ID: " + postId);
        }
        log.debug("Decremented like count for post ID: {}", postId);
    }

    @Override
    public void incrementCommentCount(String postId) throws ResourceNotFoundException {
        long updatedCount = postRepository.incrementCommentCountAtomically(postId);

        if (updatedCount == 0) {
            throw new ResourceNotFoundException("Post not found with ID: " + postId);
        }
        log.debug("Incremented comment count for post ID: {}", postId);
    }

    @Override
    public void decrementCommentCount(String postId) throws ResourceNotFoundException {
        long updatedCount = postRepository.decrementCommentCountAtomically(postId);

        if (updatedCount == 0) {
            throw new ResourceNotFoundException("Post not found with ID: " + postId);
        }
        log.debug("Decremented comment count for post ID: {}", postId);
    }
}