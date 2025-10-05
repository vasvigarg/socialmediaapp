package com.example.socialmedia.model.mssql;

import lombok.Data;
import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Follower", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"followerId", "followeeId"})
})
@Data
public class Follower implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long followerId;   // who is following

    @Column(nullable = false)
    private Long followeeId;   // who is being followed

}