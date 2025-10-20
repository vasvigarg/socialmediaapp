package com.example.socialmedia.service;

import com.example.socialmedia.model.mongodb.Post;
import com.example.socialmedia.exception.ResourceNotFoundException;
import java.util.List;

public interface FeedService {
    List<Post> getUserFeed(Long userId) throws ResourceNotFoundException;
    List<Post> getUserFeed(Long userId, int page, int size) throws ResourceNotFoundException;
    List<Post> getTrendingFeed();
}