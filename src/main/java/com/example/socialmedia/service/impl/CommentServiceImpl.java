package com.example.socialmedia.service.impl;

import com.example.socialmedia.dto.CommentCreationDto;
import com.example.socialmedia.model.mongodb.Comment;
import com.example.socialmedia.repository.mongodb.CommentRepository;
import com.example.socialmedia.service.CommentService;
import com.example.socialmedia.service.UserService;
import com.example.socialmedia.service.PostService;
import com.example.socialmedia.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final UserService userService;
    private final PostService postService;

    public CommentServiceImpl(CommentRepository commentRepository, UserService userService, PostService postService) {
        this.commentRepository = commentRepository;
        this.userService = userService;
        this.postService = postService;
    }

    @Override
    public Comment createComment(String postId, CommentCreationDto commentDto) throws ResourceNotFoundException {
        userService.findUserById(commentDto.getUserId());
        postService.findPostById(postId);

        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(commentDto.getUserId());
        comment.setContent(commentDto.getContent());

        Comment savedComment = commentRepository.save(comment);

        postService.incrementCommentCount(postId);

        return savedComment;
    }

    @Override
    public List<Comment> getCommentsByPostId(String postId) throws ResourceNotFoundException {
        postService.findPostById(postId);
        return commentRepository.findAllByPostIdOrderByTimestampDesc(postId);
    }

    @Override
    public boolean deleteComment(String commentId) throws ResourceNotFoundException {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with ID: " + commentId));

        postService.decrementCommentCount(comment.getPostId());
        commentRepository.delete(comment);

        return true;
    }
}
