package com.socialsphere.users.repository;

import com.socialsphere.users.entity.UserFollow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserFollowRepo extends JpaRepository<UserFollow, UUID> {

    // Check whether a follow relationship already exists.
    boolean existsByFollower_IdAndFollowing_Id(UUID followerId, UUID followingId);

    // Find users followed by a particular user.
    List<UserFollow> findAllByFollower_Id(UUID followerId);

    // Find users who follow a particular user.
    List<UserFollow> findAllByFollowing_Id(UUID followingId);

    // Count following and followers.
    long countByFollower_Id(UUID followerId);

    long countByFollowing_Id(UUID followingId);

    // Remove a follow relationship.
    void deleteByFollower_IdAndFollowing_Id(UUID followerId, UUID followingId);
}
