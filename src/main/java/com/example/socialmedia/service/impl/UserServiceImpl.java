package com.example.socialmedia.service.impl;

import com.example.socialmedia.dto.UserCreationDto;
import com.example.socialmedia.model.mssql.User;
import com.example.socialmedia.model.mssql.Follower;
import com.example.socialmedia.repository.mssql.UserRepository;
import com.example.socialmedia.repository.mssql.FollowerRepository;
import com.example.socialmedia.service.UserService;
import com.example.socialmedia.exception.ResourceNotFoundException;
import com.example.socialmedia.exception.DataConflictException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final FollowerRepository followerRepository;

    public UserServiceImpl(UserRepository userRepository, FollowerRepository followerRepository) {
        this.userRepository = userRepository;
        this.followerRepository = followerRepository;
    }

    @Override
    @Transactional
    public User createUser(UserCreationDto userDto) throws DataConflictException {
        if (userRepository.findByEmail(userDto.getEmail()) != null) {
            throw new DataConflictException("User with email " + userDto.getEmail() + " already exists.");
        }

        User user = new User();
        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());
        user.setPassword(userDto.getPassword());
        user.setCreatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    @Override
    public User findUserById(Long id) throws ResourceNotFoundException {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    @Override
    @Transactional
    public boolean followUser(Long followerId, Long followeeId) throws ResourceNotFoundException {
        if (followerId.equals(followeeId)) {
            throw new DataConflictException("User cannot follow themselves.");
        }

        User follower = findUserById(followerId);
        User followee = findUserById(followeeId);

        if (followerRepository.findByFollowerIdAndFolloweeId(followerId, followeeId).isPresent()) {
            return false;
        }

        Follower follow = new Follower();
        follow.setFollowerId(follower.getId());
        follow.setFolloweeId(followee.getId());

        followerRepository.save(follow);
        return true;
    }

    @Override
    @Transactional
    public boolean unfollowUser(Long followerId, Long followeeId) throws ResourceNotFoundException {
        if (followerId.equals(followeeId)) return false;

        findUserById(followerId);
        findUserById(followeeId);

        int deletedCount = followerRepository.deleteByFollowerIdAndFolloweeId(followerId, followeeId);

        return deletedCount > 0;
    }
}
