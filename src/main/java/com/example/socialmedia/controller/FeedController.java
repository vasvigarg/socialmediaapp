package com.example.socialmedia.controller;

import com.example.socialmedia.model.mongodb.Post;
import com.example.socialmedia.service.FeedService;
import com.example.socialmedia.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users/{userId}/feed")
public class FeedController {

    private final FeedService feedService;

    public FeedController(FeedService feedService) {
        this.feedService = feedService;
    }

    @GetMapping
    public ResponseEntity<List<Post>> getUserFeed(@PathVariable Long userId)
            throws ResourceNotFoundException {

        List<Post> feed = feedService.getUserFeed(userId);
        return new ResponseEntity<>(feed, HttpStatus.OK);
    }
}
