package com.socialsphere.users.controller;

import com.socialsphere.users.dto.UserProfileResponse;
import com.socialsphere.users.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getMyProfile(
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(userService.getMyProfile(email));
    }

    /**
     * Follow another user.
     *
     * @param userId ID of the target user whom the current user wants to follow.
     * @param authentication Provides details of the currently authenticated user.
     * @return ResponseEntity with HTTP 204 No Content after successful execution.
     */
    @PostMapping("/{userId}/follow")
    public ResponseEntity<Void> followUser(
            @PathVariable UUID userId,
            Authentication authentication) {

        // Identifies the currently authenticated user (follower) by email.
        String currentUserEmail = authentication.getName();

        // Identifies the target user whom the current user wants to follow.
        UUID targetUserId = userId;

        // Executes the follow operation through the service layer.
        userService.followUser(currentUserEmail, targetUserId);

        // Returns HTTP 204 No Content after successfully following the target user.
        return ResponseEntity.noContent().build();
    }

    //Unfollow User
    @DeleteMapping("/{userId}/follow")
    public ResponseEntity<Void> unfollowUser(
            @PathVariable UUID userId,
            Authentication authentication) {

        // Identifies the currently authenticated user.
        String currentUserEmail = authentication.getName();

        // Executes the unfollow operation through the service layer.
        userService.unfollowUser(currentUserEmail, userId);

        // Returns HTTP 204 No Content after successful unfollow.
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<Page<UserProfileResponse>> getAllUsers(
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {

        // Fetch paginated users through the service layer.
        return ResponseEntity.ok(userService.getAllUsers(pageable));
    }
}
