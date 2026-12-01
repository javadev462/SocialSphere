package com.socialsphere.users.service;

import com.socialsphere.users.dto.UserProfileResponse;

public interface UserService {
    UserProfileResponse getMyProfile(String email);
}
