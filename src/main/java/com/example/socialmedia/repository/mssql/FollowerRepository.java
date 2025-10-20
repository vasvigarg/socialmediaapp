package com.example.socialmedia.repository.mssql;

import com.example.socialmedia.model.mssql.Follower;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Modifying;

import java.util.List;
import java.util.Optional;

@Repository
public interface FollowerRepository extends JpaRepository<Follower, Long> {

    Optional<Follower> findByFollowerIdAndFolloweeId(Long followerId, Long followeeId);

    @Modifying
    @Query("DELETE FROM Follower f WHERE f.followerId = :followerId AND f.followeeId = :followeeId")
    int deleteByFollowerIdAndFolloweeId(Long followerId, Long followeeId);

    List<Follower> findAllByFollowerId(Long followerId);

    List<Follower> findAllByFolloweeId(Long followeeId);
}