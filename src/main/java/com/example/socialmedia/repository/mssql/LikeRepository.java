package com.example.socialmedia.repository.mssql;

import com.example.socialmedia.model.mssql.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Modifying;
import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {

    Optional<Like> findByUserIdAndPostId(Long userId, String postId);

    @Modifying
    @Query("DELETE FROM Like l WHERE l.userId = :userId AND l.postId = :postId")
    int deleteByUserIdAndPostId(Long userId, String postId);
}
