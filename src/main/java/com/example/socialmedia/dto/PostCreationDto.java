package com.example.socialmedia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.List;

@Data
public class PostCreationDto {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotBlank(message = "Content cannot be empty")
    @Size(max = 500, message = "Content must be less than 500 characters")
    private String content;

    private List<String> images;

    private String location;

    private List<String> tags;

}