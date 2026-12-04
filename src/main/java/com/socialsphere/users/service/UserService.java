package com.socialsphere.users.service;

import com.socialsphere.users.dto.UserProfileResponse;

import java.util.UUID;

public interface UserService {
    UserProfileResponse getMyProfile(String email);

    // Follow another user using the authenticated user's email.
    // currentUserEmail--Identifies the currently authenticated user by email.
    // targetUserId--Specifies the ID of the user to follow.
    // Returns no value after successfully completing the operation.
    void followUser(String currentUserEmail, UUID targetUserId);
}
