package com.example.socialmedia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CommentCreationDto {
    @NotNull(message = "User ID is required")
    private Long userId;

    @NotBlank(message = "Content cannot be empty")
    @Size(max = 250, message = "Content must be less than 250 characters")
    private String content;
}