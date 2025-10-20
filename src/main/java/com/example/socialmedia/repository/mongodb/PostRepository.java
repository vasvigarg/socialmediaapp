package com.example.socialmedia.repository.mongodb;

import com.example.socialmedia.model.mongodb.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends MongoRepository<Post, String> {

    Page<Post> findByUserIdIn(List<Long> userIds, Pageable pageable);

    @Query("{ '_id': ?0 }")
    @Update("{ '$inc': { 'likeCount': 1 } }")
    long incrementLikeCountAtomically(String postId);

    @Query("{ '_id': ?0 }")
    @Update("{ '$inc': { 'likeCount': -1 } }")
    long decrementLikeCountAtomically(String postId);

    @Query("{ '_id': ?0 }")
    @Update("{ '$inc': { 'commentCount': 1 } }")
    long incrementCommentCountAtomically(String postId);

    @Query("{ '_id': ?0 }")
    @Update("{ '$inc': { 'commentCount': -1 } }")
    long decrementCommentCountAtomically(String postId);
}
