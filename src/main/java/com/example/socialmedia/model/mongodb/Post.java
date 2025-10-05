package com.example.socialmedia.model.mongodb;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;
import java.util.List;

@Document(collection = "posts")
@Data
public class Post {
    @Id
    private String id;
    private Long userId;
    private String content;
    private List<String> images;
    private Instant timestamp = Instant.now();
    private int likeCount = 0;
    private int commentCount = 0;
    private PostMetadata metadata;

    @Data
    public static class PostMetadata {
        private String location;
        private List<String> tags;
    }
}