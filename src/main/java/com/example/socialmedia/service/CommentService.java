package com.example.socialmedia.service;

import com.example.socialmedia.dto.CommentCreationDto;
import com.example.socialmedia.model.mongodb.Comment;
import com.example.socialmedia.exception.ResourceNotFoundException;
import java.util.List;

public interface CommentService {
    Comment createComment(String postId, CommentCreationDto commentDto) throws ResourceNotFoundException;
    List<Comment> getCommentsByPostId(String postId) throws ResourceNotFoundException;
    boolean deleteComment(String commentId) throws ResourceNotFoundException;
}