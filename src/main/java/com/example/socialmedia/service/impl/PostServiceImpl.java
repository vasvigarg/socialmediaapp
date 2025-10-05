package com.example.socialmedia.service.impl;

import com.example.socialmedia.dto.PostCreationDto;
import com.example.socialmedia.model.mongodb.Post;
import com.example.socialmedia.model.mongodb.Post.PostMetadata;
import com.example.socialmedia.repository.mongodb.PostRepository;
import com.example.socialmedia.service.PostService;
import com.example.socialmedia.service.UserService;
import com.example.socialmedia.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.Instant;
import java.util.Optional;

@Service
public class PostServiceImpl implements PostService {

    private static final Logger log = LoggerFactory.getLogger(PostServiceImpl.class);

    private final PostRepository postRepository;
    private final UserService userService;

    public PostServiceImpl(PostRepository postRepository, UserService userService) {
        this.postRepository = postRepository;
        this.userService = userService;
    }

    @Override
    public Post createPost(PostCreationDto postDto) {

        userService.findUserById(postDto.getUserId());

        Post post = new Post();
        post.setUserId(postDto.getUserId());
        post.setContent(postDto.getContent());
        post.setImages(postDto.getImages());
        post.setTimestamp(Instant.now());

        PostMetadata metadata = new PostMetadata();
        if (postDto.getLocation() != null) {
            metadata.setLocation(postDto.getLocation());
        }
        if (postDto.getTags() != null && !postDto.getTags().isEmpty()) {
            metadata.setTags(postDto.getTags());
        }
        post.setMetadata(metadata);

        log.info("Creating new post for user: {}", postDto.getUserId());
        return postRepository.save(post);
    }

    @Override
    public Post findPostById(String id) throws ResourceNotFoundException {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with ID: " + id));
    }

    @Override
    public Post updatePost(String id, PostCreationDto postDto) throws ResourceNotFoundException {
        Post existingPost = findPostById(id);

        existingPost.setContent(postDto.getContent());

        PostMetadata metadata = existingPost.getMetadata() != null
                ? existingPost.getMetadata()
                : new PostMetadata();
        if (postDto.getLocation() != null) {
            metadata.setLocation(postDto.getLocation());
        }
        if (postDto.getTags() != null && !postDto.getTags().isEmpty()) {
            metadata.setTags(postDto.getTags());
        }
        existingPost.setMetadata(metadata);

        log.info("Updating post with ID: {}", id);
        return postRepository.save(existingPost);
    }


    @Override
    public boolean deletePost(String id) throws ResourceNotFoundException {

        Optional<Post> post = postRepository.findById(id);
        if (post.isEmpty()) {
            throw new ResourceNotFoundException("Post not found with ID: " + id);
        }

        log.warn("Deleting post with ID: {}", id);
        postRepository.deleteById(id);

        return true;
    }

    // ----------------------------------------------------
    // ELIMINATED TOCTOU using Atomic Check and Atomic Write
    // ----------------------------------------------------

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


