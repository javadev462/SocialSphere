package com.socialsphere.users.service;

import com.socialsphere.users.dto.UserProfileResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface UserService {
    UserProfileResponse getMyProfile(String email);

    // Follow another user using the authenticated user's email.
    // currentUserEmail--Identifies the currently authenticated user by email.
    // targetUserId--Specifies the ID of the user to follow.
    // Returns no value after successfully completing the operation.
    void followUser(String currentUserEmail, UUID targetUserId);

    // Removes the follow relationship between the authenticated user and target user.
    void unfollowUser(String currentUserEmail, UUID targetUserId);

    // Fetch paginated users for the users list page.
    Page<UserProfileResponse> getAllUsers(Pageable pageable);

}
