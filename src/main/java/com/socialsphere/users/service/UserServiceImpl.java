package com.socialsphere.users.service;

import com.socialsphere.auth.entity.User;
import com.socialsphere.auth.repository.UserRepo;
import com.socialsphere.users.dto.UserProfileResponse;
import com.socialsphere.users.entity.UserFollow;
import com.socialsphere.users.repository.UserFollowRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepo userRepo;
    private final UserFollowRepo userFollowRepo;

    public UserServiceImpl(UserRepo userRepo, UserFollowRepo userFollowRepo)
    {
        this.userRepo = userRepo;
        this.userFollowRepo = userFollowRepo;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getMyProfile(String email) {

        User user = userRepo.findByEmail(email)
                .filter(User::isEnabled)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name(),
                user.getCreatedAt()
        );
    }

    @Override
    @Transactional
    public void followUser(String currentUserEmail, UUID targetUserId) {

        // Find the currently authenticated user.
        User follower = userRepo.findByEmail(currentUserEmail)
                .filter(User::isEnabled)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Current user not found"));

        // Find the target user.
        User following = userRepo.findById(targetUserId)
                .filter(User::isEnabled)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Target user not found"));

        // Prevent users from following themselves.
        if (follower.getId().equals(following.getId())) {
            throw new IllegalArgumentException("You cannot follow yourself");
        }

        // Prevent duplicate follow relationships.
        if (userFollowRepo.existsByFollower_IdAndFollowing_Id(
                follower.getId(), following.getId())) {
            throw new IllegalStateException("Already following this user");
        }

        // Create and save the follow relationship.
        UserFollow userFollow = new UserFollow();
        userFollow.setFollower(follower);
        userFollow.setFollowing(following);

        userFollowRepo.save(userFollow);
    }

    @Override
    @Transactional
    public void unfollowUser(String currentUserEmail, UUID targetUserId) {

        // Find the currently authenticated user.
        User follower = userRepo.findByEmail(currentUserEmail)
                .filter(User::isEnabled)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Current user not found"));

        // Find the target user.
        User following = userRepo.findById(targetUserId)
                .filter(User::isEnabled)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Target user not found"));

        // Prevent users from unfollowing themselves.
        if (follower.getId().equals(following.getId())) {
            throw new IllegalArgumentException("You cannot unfollow yourself");
        }

        // Check whether the follow relationship exists.
        if (!userFollowRepo.existsByFollower_IdAndFollowing_Id(
                follower.getId(), following.getId())) {
            throw new IllegalStateException("You are not following this user");
        }

        // Delete the existing follow relationship.
        userFollowRepo.deleteByFollower_IdAndFollowing_Id(
                follower.getId(), following.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserProfileResponse> getAllUsers(Pageable pageable) {

        // Fetch users from database using pagination.
        return userRepo.findAll(pageable)
                .map(user -> new UserProfileResponse(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getRole().name(),
                        user.getCreatedAt()
                ));
    }
}
