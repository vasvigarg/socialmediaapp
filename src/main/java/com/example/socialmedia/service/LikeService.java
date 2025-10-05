package com.example.socialmedia.service;

import com.example.socialmedia.exception.ResourceNotFoundException;
import com.example.socialmedia.exception.DataConflictException;

public interface LikeService {
    void likePost(Long userId, String postId) throws ResourceNotFoundException, DataConflictException;
    void unlikePost(Long userId, String postId) throws ResourceNotFoundException;
    long getLikeCount(String postId);
}
