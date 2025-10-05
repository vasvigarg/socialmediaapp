package com.example.socialmedia.repository.mongodb;

import com.example.socialmedia.model.mongodb.Comment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CommentRepository extends MongoRepository<Comment, String> {
    List<Comment> findAllByPostIdOrderByTimestampDesc(String postId);
}
