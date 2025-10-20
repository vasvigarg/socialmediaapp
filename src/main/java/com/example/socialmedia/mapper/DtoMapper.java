package com.example.socialmedia.mapper;

import com.example.socialmedia.dto.*;
import com.example.socialmedia.model.mongodb.*;
import com.example.socialmedia.model.mssql.User;

import java.time.Instant;
import java.time.LocalDateTime;

public class DtoMapper {

    // ---- Comment ----
    public static Comment toComment(CommentCreationDto dto, String postId) {
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(dto.getUserId());
        comment.setContent(dto.getContent());
        comment.setTimestamp(Instant.now());
        return comment;
    }

    // ---- Post ----
    public static Post toPost(PostCreationDto dto) {
        Post post = new Post();
        post.setUserId(dto.getUserId());
        post.setContent(dto.getContent());
        post.setImages(dto.getImages());
        post.setLocation(dto.getLocation());
        post.setTags(dto.getTags());
        post.setTimestamp(Instant.now());
        post.setLikeCount(0);
        post.setCommentCount(0);
        return post;
    }

    // ---- User ----
    public static User toUser(UserCreationDto dto) {
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }
}
