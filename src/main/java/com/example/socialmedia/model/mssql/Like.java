package com.example.socialmedia.model.mssql;

import lombok.Data;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "PostLike", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"userId", "postId"})
})
@Data
public class Like {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String postId;

    private Instant createdAt = Instant.now();
}
