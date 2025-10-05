package com.example.socialmedia.service;

import com.example.socialmedia.dto.PostCreationDto;
import com.example.socialmedia.model.mongodb.Post;
import com.example.socialmedia.exception.ResourceNotFoundException;

public interface PostService {
    Post createPost(PostCreationDto postDto);
    Post findPostById(String id) throws ResourceNotFoundException;
    Post updatePost(String id, PostCreationDto postDto) throws ResourceNotFoundException;
    boolean deletePost(String id) throws ResourceNotFoundException;

    void incrementLikeCount(String postId) throws ResourceNotFoundException;
    void decrementLikeCount(String postId) throws ResourceNotFoundException;

    void incrementCommentCount(String postId) throws ResourceNotFoundException;
    void decrementCommentCount(String postId) throws ResourceNotFoundException;
}