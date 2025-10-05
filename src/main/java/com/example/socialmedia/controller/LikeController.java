package com.example.socialmedia.controller;

import com.example.socialmedia.service.LikeService;
import com.example.socialmedia.exception.ResourceNotFoundException;
import com.example.socialmedia.exception.DataConflictException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/posts/{postId}")
public class LikeController {

    private final LikeService likeService;

    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }

    @PostMapping("/like")
    public ResponseEntity<Void> likePost(@PathVariable String postId, @RequestParam Long userId)
            throws ResourceNotFoundException, DataConflictException {
        likeService.likePost(userId, postId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PostMapping("/unlike")
    public ResponseEntity<Void> unlikePost(@PathVariable String postId, @RequestParam Long userId)
            throws ResourceNotFoundException {
        likeService.unlikePost(userId, postId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/likes")
    public ResponseEntity<Long> getLikeCount(@PathVariable String postId) {
        long count = likeService.getLikeCount(postId);
        return new ResponseEntity<>(count, HttpStatus.OK);
    }
}
