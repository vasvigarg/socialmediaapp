package com.example.socialmedia.service.impl;

import com.example.socialmedia.dto.CommentCreationDto;
import com.example.socialmedia.mapper.DtoMapper;
import com.example.socialmedia.model.mongodb.Comment;
import com.example.socialmedia.model.mongodb.Post;
import com.example.socialmedia.repository.mongodb.CommentRepository;
import com.example.socialmedia.service.CommentService;
import com.example.socialmedia.service.UserService;
import com.example.socialmedia.service.PostService;
import com.example.socialmedia.service.RedisCacheService;
import com.example.socialmedia.service.CacheInvalidationService;
import com.example.socialmedia.util.InputSanitizer;
import com.example.socialmedia.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private static final Logger log = LoggerFactory.getLogger(CommentServiceImpl.class);

    private final CommentRepository commentRepository;
    private final UserService userService;
    private final PostService postService;
    private final RedisCacheService redisCacheService;
    private final CacheInvalidationService cacheInvalidationService;
    private final InputSanitizer sanitizer;

    public CommentServiceImpl(CommentRepository commentRepository,
                              UserService userService,
                              PostService postService,
                              RedisCacheService redisCacheService,
                              CacheInvalidationService cacheInvalidationService,
                              InputSanitizer sanitizer) {
        this.commentRepository = commentRepository;
        this.userService = userService;
        this.postService = postService;
        this.redisCacheService = redisCacheService;
        this.cacheInvalidationService = cacheInvalidationService;
        this.sanitizer = sanitizer;
    }

    @Override
    @Transactional
    public Comment createComment(String postId, CommentCreationDto commentDto) throws ResourceNotFoundException {
        userService.findUserById(commentDto.getUserId());
        Post post = postService.findPostById(postId);

        Comment comment = DtoMapper.toComment(commentDto, postId);
        comment.setContent(sanitizer.sanitize(commentDto.getContent()));

        Comment savedComment = commentRepository.save(comment);

        postService.incrementCommentCount(postId);
        redisCacheService.incrementPostScore(postId, 0.5);
        cacheInvalidationService.invalidateFollowerFeeds(post.getUserId());

        log.info("Comment created for post {} by user {}", postId, commentDto.getUserId());

        return savedComment;
    }

    @Override
    public List<Comment> getCommentsByPostId(String postId) throws ResourceNotFoundException {
        postService.findPostById(postId);
        return commentRepository.findAllByPostIdOrderByTimestampDesc(postId);
    }

    @Override
    @Transactional
    public boolean deleteComment(String commentId) throws ResourceNotFoundException {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with ID: " + commentId));

        String postId = comment.getPostId();

        try {
            commentRepository.delete(comment);
            postService.decrementCommentCount(postId);
            redisCacheService.incrementPostScore(postId, -0.5);

            Post post = postService.findPostById(postId);
            cacheInvalidationService.invalidateFollowerFeeds(post.getUserId());

            log.info("Comment {} deleted from post {}", commentId, postId);
            return true;

        } catch (Exception e) {
            log.error("Error deleting comment {}: {}", commentId, e.getMessage(), e);
            throw new RuntimeException("Failed to delete comment", e);
        }
    }
}