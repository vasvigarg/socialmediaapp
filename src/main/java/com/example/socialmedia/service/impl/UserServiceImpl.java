package com.example.socialmedia.service.impl;

import com.example.socialmedia.dto.UserCreationDto;
import com.example.socialmedia.mapper.DtoMapper;
import com.example.socialmedia.model.mssql.User;
import com.example.socialmedia.model.mssql.Follower;
import com.example.socialmedia.repository.mssql.UserRepository;
import com.example.socialmedia.repository.mssql.FollowerRepository;
import com.example.socialmedia.service.UserService;
import com.example.socialmedia.service.CacheInvalidationService;
import com.example.socialmedia.exception.ResourceNotFoundException;
import com.example.socialmedia.exception.DataConflictException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final FollowerRepository followerRepository;
    private final PasswordEncoder passwordEncoder;
    private final CacheInvalidationService cacheInvalidationService;

    public UserServiceImpl(UserRepository userRepository,
                           FollowerRepository followerRepository,
                           PasswordEncoder passwordEncoder,
                           CacheInvalidationService cacheInvalidationService) {
        this.userRepository = userRepository;
        this.followerRepository = followerRepository;
        this.passwordEncoder = passwordEncoder;
        this.cacheInvalidationService = cacheInvalidationService;
    }

    @Override
    @Transactional
    public User createUser(UserCreationDto userDto) throws DataConflictException {
        if (userRepository.findByEmail(userDto.getEmail()) != null) {
            throw new DataConflictException("User with email " + userDto.getEmail() + " already exists.");
        }

        User user = DtoMapper.toUser(userDto);
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));

        log.info("Creating new user with email: {}", userDto.getEmail());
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

        cacheInvalidationService.invalidateUserFeed(followerId);
        log.info("User {} followed user {}. Feed cache invalidated.", followerId, followeeId);

        return true;
    }

    @Override
    @Transactional
    public boolean unfollowUser(Long followerId, Long followeeId) throws ResourceNotFoundException {
        if (followerId.equals(followeeId)) return false;

        findUserById(followerId);
        findUserById(followeeId);

        int deletedCount = followerRepository.deleteByFollowerIdAndFolloweeId(followerId, followeeId);

        if (deletedCount > 0) {
            cacheInvalidationService.invalidateUserFeed(followerId);
            log.info("User {} unfollowed user {}. Feed cache invalidated.", followerId, followeeId);
        }

        return deletedCount > 0;
    }
}