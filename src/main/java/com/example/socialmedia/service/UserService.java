package com.example.socialmedia.service;

import com.example.socialmedia.dto.UserCreationDto;
import com.example.socialmedia.model.mssql.User;
import com.example.socialmedia.exception.ResourceNotFoundException;
import com.example.socialmedia.exception.DataConflictException;

public interface UserService {
    User createUser(UserCreationDto userDto) throws DataConflictException;
    User findUserById(Long id) throws ResourceNotFoundException;
    boolean followUser(Long followerId, Long followeeId) throws ResourceNotFoundException;
    boolean unfollowUser(Long followerId, Long followeeId) throws ResourceNotFoundException;
}
