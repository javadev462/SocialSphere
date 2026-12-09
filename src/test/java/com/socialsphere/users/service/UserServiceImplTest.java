package com.socialsphere.users.service;

import com.socialsphere.auth.entity.User;
import com.socialsphere.auth.repository.UserRepo;
import com.socialsphere.users.entity.UserFollow;
import com.socialsphere.users.repository.UserFollowRepo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
//it manage the mockito lifecycle
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    // Mock user repository to avoid actual database calls.
    @Mock
    private UserRepo userRepo;

    // Mock follow repository to isolate business logic.
    @Mock
    private UserFollowRepo userFollowRepo;

    // Inject mocked repositories into the service implementation.
    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void shouldFollowUserSuccessfully() {

        // Arrange: Create current user and target user.
        UUID followerId = UUID.randomUUID();
        UUID followingId = UUID.randomUUID();

        String currentUserEmail = "ronak@example.com";

        // Create enabled mock users using the reusable helper.
        User follower = mockEnabledUser();
        User following = mockEnabledUser();

        // Configure unique IDs for both users.
        when(follower.getId()).thenReturn(followerId);
        when(following.getId()).thenReturn(followingId);

        // Mock the existing current user using the reusable helper.
        mockCurrentUser(currentUserEmail, follower);

        // Mock the existing target user using the reusable helper.
        mockTargetUser(followingId, following);

        when(userFollowRepo.existsByFollower_IdAndFollowing_Id(
                followerId, followingId))
                .thenReturn(false);

        // Act: Execute the follow operation.
        userService.followUser(currentUserEmail, followingId);
        // Verify that the follow relationship is saved exactly once.
        // Capture the UserFollow object passed to the repository.
        ArgumentCaptor<UserFollow> captor =
                ArgumentCaptor.forClass(UserFollow.class);

// Verify save() was called exactly once and capture its argument.
        verify(userFollowRepo, times(1)).save(captor.capture());

// Get the captured follow relationship.
        UserFollow savedFollow = captor.getValue();

// Verify correct follower and following users were assigned.
        assertEquals(followerId, savedFollow.getFollower().getId());
        assertEquals(followingId, savedFollow.getFollowing().getId());
    }

    @Test
    void shouldThrowExceptionWhenCurrentUserNotFound() {

        // Arrange: Provide an email that does not exist.
        String currentUserEmail = "unknown@example.com";
        UUID targetUserId = UUID.randomUUID();

        // Mock repository to return an empty result.
        when(userRepo.findByEmail(currentUserEmail))
                .thenReturn(Optional.empty());

        // Act & Assert: Verify that the expected exception is thrown.
        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userService.followUser(currentUserEmail, targetUserId)
        );

        // Verify the exception message.
        assertEquals("Current user not found", exception.getMessage());

        // Follow repository should not be accessed when current user is missing.
        verifyNoInteractions(userFollowRepo);
    }

    @Test
    void shouldThrowExceptionWhenTargetUserNotFound() {

        // Arrange: Prepare an existing current user and a non-existing target user.
        String currentUserEmail = "ronak@example.com";
        UUID targetUserId = UUID.randomUUID();

        // Create an enabled current user.
        User follower = mockEnabledUser();

        // Mock the existing current user using the reusable helper.
        mockCurrentUser(currentUserEmail, follower);

        // Target user does not exist in the database.
        when(userRepo.findById(targetUserId))
                .thenReturn(Optional.empty());

        // Act & Assert: Verify the expected exception.
        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userService.followUser(currentUserEmail, targetUserId)
        );

        assertEquals("Target user not found", exception.getMessage());

        // Follow repository should not be accessed when target user is missing.
        verifyNoInteractions(userFollowRepo);
    }

    @Test
    void shouldThrowExceptionWhenUserTriesToFollowHimself() {

        // Arrange: Prepare the current user.
        String email = "ronak@example.com";
        UUID userId = UUID.randomUUID();

        // Create enabled mock users using the reusable helper.
        User follower = mockEnabledUser();
        User following = mockEnabledUser();

        // Both objects represent the same user.
        when(follower.getId()).thenReturn(userId);
        when(following.getId()).thenReturn(userId);

        // Mock the existing current user using the reusable helper.
        mockCurrentUser(email, follower);

        // Mock the same user as the target user.
        mockTargetUser(userId, following);

        // Act & Assert: Verify self-follow exception.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.followUser(email, userId)
        );

        // Verify exception message.
        assertEquals("You cannot follow yourself", exception.getMessage());

        // No follow repository operation should happen.
        verifyNoInteractions(userFollowRepo);
    }
    // Verifies that duplicate follow requests are rejected.
    @Test
    void shouldThrowExceptionWhenUserAlreadyFollowingTarget() {

        // Arrange: Prepare current user and target user.
        String email = "ronak@example.com";
        UUID followerId = UUID.randomUUID();
        UUID followingId = UUID.randomUUID();

        // Create enabled mock users using the reusable helper.
        User follower = mockEnabledUser();
        User following = mockEnabledUser();

       // Configure unique IDs for both users.
        when(follower.getId()).thenReturn(followerId);
        when(following.getId()).thenReturn(followingId);

        // Mock the existing current user using the reusable helper.
        mockCurrentUser(email, follower);

        // Mock the existing target user using the reusable helper.
        mockTargetUser(followingId, following);

        // User is already following the target user.
        when(userFollowRepo.existsByFollower_IdAndFollowing_Id(
                followerId, followingId))
                .thenReturn(true);

        // Act & Assert: Verify duplicate-follow exception.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> userService.followUser(email, followingId)
        );

        // Verify exception message.
        assertEquals("Already following this user", exception.getMessage());

        // Verify that the existing follow relationship was checked.
        verify(userFollowRepo).existsByFollower_IdAndFollowing_Id(
                followerId, followingId);

        // Verify that no new relationship was saved.
        verify(userFollowRepo, never()).save(any(UserFollow.class));
    }

    @Test
    void shouldThrowExceptionWhenCurrentUserIsDisabled() {

        // Arrange: Prepare a disabled current user.
        String email = "ronak@example.com";

        User follower = mock(User.class);

        // Current user account is disabled.
        when(follower.isEnabled()).thenReturn(false);

        // Mock the existing current user using the reusable helper.
        mockCurrentUser(email, follower);

        // Act & Assert: Verify the expected exception.
        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userService.followUser(email, UUID.randomUUID())
        );

        // Verify exception message.
        assertEquals("Current user not found", exception.getMessage());

        // Target user lookup should never happen.
        verify(userRepo, never()).findById(any(UUID.class));

        // Follow repository should not be accessed.
        verifyNoInteractions(userFollowRepo);
    }

    @Test
    void shouldThrowExceptionWhenTargetUserIsDisabled() {

        // Arrange: Prepare current and disabled target users.
        String email = "ronak@example.com";
        UUID targetUserId = UUID.randomUUID();

        // Create an enabled current user.
        User follower = mockEnabledUser();

        // Create a target user whose account is disabled.
        User following = mock(User.class);
        when(following.isEnabled()).thenReturn(false);

        // Mock the existing current user using the reusable helper.
        mockCurrentUser(email, follower);

        // Mock the existing target user using the reusable helper.
        mockTargetUser(targetUserId, following);

        // Act & Assert: Verify target user exception.
        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userService.followUser(email, targetUserId)
        );

        // Verify exception message.
        assertEquals("Target user not found", exception.getMessage());

        // Follow repository should not be accessed.
        verifyNoInteractions(userFollowRepo);
    }

    /* --Unfollow user Test Cases-- */

    @Test
    void shouldUnfollowUserSuccessfully() {

        // Arrange: Prepare current user and target user.
        String email = "ronak@example.com";
        UUID followerId = UUID.randomUUID();
        UUID followingId = UUID.randomUUID();

        // Create enabled mock users.
        User follower = mockEnabledUser();
        User following = mockEnabledUser();

        // Configure unique user IDs.
        when(follower.getId()).thenReturn(followerId);
        when(following.getId()).thenReturn(followingId);

        // Mock existing current and target users.
        mockCurrentUser(email, follower);
        mockTargetUser(followingId, following);

        // Mock an existing follow relationship.
        when(userFollowRepo.existsByFollower_IdAndFollowing_Id(
                followerId, followingId))
                .thenReturn(true);

        // Act: Execute the unfollow operation.
        userService.unfollowUser(email, followingId);

        // Assert: Verify the relationship is deleted exactly once.
        verify(userFollowRepo, times(1))
                .deleteByFollower_IdAndFollowing_Id(followerId, followingId);
    }

    @Test
    void shouldThrowExceptionWhenCurrentUserNotFoundDuringUnfollow() {

        // Arrange: Prepare an unknown current user.
        String email = "unknown@example.com";
        UUID targetUserId = UUID.randomUUID();

        // Mock repository to return an empty result.
        when(userRepo.findByEmail(email))
                .thenReturn(Optional.empty());

        // Act & Assert: Verify the expected exception.
        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userService.unfollowUser(email, targetUserId)
        );

        // Verify exception message.
        assertEquals("Current user not found", exception.getMessage());

        // Follow repository should not be accessed.
        verifyNoInteractions(userFollowRepo);
    }

    @Test
    void shouldThrowExceptionWhenTargetUserNotFoundDuringUnfollow() {

        // Arrange: Prepare an existing current user and a missing target user.
        String email = "ronak@example.com";
        UUID targetUserId = UUID.randomUUID();

        // Create an enabled current user.
        User follower = mockEnabledUser();

        // Mock the existing current user.
        mockCurrentUser(email, follower);

        // Target user does not exist.
        when(userRepo.findById(targetUserId))
                .thenReturn(Optional.empty());

        // Act & Assert: Verify the expected exception.
        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userService.unfollowUser(email, targetUserId)
        );

        // Verify exception message.
        assertEquals("Target user not found", exception.getMessage());

        // Follow repository should not be accessed.
        verifyNoInteractions(userFollowRepo);
    }

    @Test
    void shouldThrowExceptionWhenUserTriesToUnfollowHimself() {

        // Arrange: Prepare the current user.
        String email = "ronak@example.com";
        UUID userId = UUID.randomUUID();

        // Create enabled mock users.
        User follower = mockEnabledUser();
        User following = mockEnabledUser();

        // Both objects represent the same user.
        when(follower.getId()).thenReturn(userId);
        when(following.getId()).thenReturn(userId);

        // Mock current and target user.
        mockCurrentUser(email, follower);
        mockTargetUser(userId, following);

        // Act & Assert: Verify self-unfollow exception.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.unfollowUser(email, userId)
        );

        // Verify exception message.
        assertEquals("You cannot unfollow yourself", exception.getMessage());

        // Follow repository should not be accessed.
        verifyNoInteractions(userFollowRepo);
    }

    @Test
    void shouldThrowExceptionWhenUserIsNotFollowingTarget() {

        // Arrange: Prepare current user and target user.
        String email = "ronak@example.com";
        UUID followerId = UUID.randomUUID();
        UUID followingId = UUID.randomUUID();

        // Create enabled mock users.
        User follower = mockEnabledUser();
        User following = mockEnabledUser();

        // Configure unique user IDs.
        when(follower.getId()).thenReturn(followerId);
        when(following.getId()).thenReturn(followingId);

        // Mock current and target users.
        mockCurrentUser(email, follower);
        mockTargetUser(followingId, following);

        // No existing follow relationship is present.
        when(userFollowRepo.existsByFollower_IdAndFollowing_Id(
                followerId, followingId))
                .thenReturn(false);

        // Act & Assert: Verify the expected exception.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> userService.unfollowUser(email, followingId)
        );

        // Verify exception message.
        assertEquals("You are not following this user", exception.getMessage());

        // Verify relationship deletion never happens.
        verify(userFollowRepo, never())
                .deleteByFollower_IdAndFollowing_Id(followerId, followingId);
    }

    @Test
    void shouldThrowExceptionWhenCurrentUserIsDisabledDuringUnfollow() {

        // Arrange: Prepare a disabled current user.
        String email = "ronak@example.com";
        User follower = mock(User.class);

        // Current user account is disabled.
        when(follower.isEnabled()).thenReturn(false);

        // Mock the existing current user.
        mockCurrentUser(email, follower);

        // Act & Assert: Verify the expected exception.
        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userService.unfollowUser(email, UUID.randomUUID())
        );

        // Verify exception message.
        assertEquals("Current user not found", exception.getMessage());

        // Target user lookup should never happen.
        verify(userRepo, never()).findById(any(UUID.class));

        // Follow repository should not be accessed.
        verifyNoInteractions(userFollowRepo);
    }

    @Test
    void shouldThrowExceptionWhenTargetUserIsDisabledDuringUnfollow() {

        // Arrange: Prepare current user and disabled target user.
        String email = "ronak@example.com";
        UUID targetUserId = UUID.randomUUID();

        // Create an enabled current user.
        User follower = mockEnabledUser();

        // Create a disabled target user.
        User following = mock(User.class);
        when(following.isEnabled()).thenReturn(false);

        // Mock current and target users.
        mockCurrentUser(email, follower);
        mockTargetUser(targetUserId, following);

        // Act & Assert: Verify the expected exception.
        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userService.unfollowUser(email, targetUserId)
        );

        // Verify exception message.
        assertEquals("Target user not found", exception.getMessage());

        // Follow repository should not be accessed.
        verifyNoInteractions(userFollowRepo);
    }

    // Creates a mocked user whose account is enabled.
    private User mockEnabledUser() {

        // Create a Mockito mock of the User entity.
        User user = mock(User.class);

        // Configure the mock to return true for isEnabled().
        when(user.isEnabled()).thenReturn(true);

        return user;
    }

    // Mock repository response for an existing current user.
    private void mockCurrentUser(String email, User user) {
        when(userRepo.findByEmail(email))
                .thenReturn(Optional.of(user));
    }

    // Mock repository response for an existing target user.
    private void mockTargetUser(UUID targetUserId, User user) {

        // Return the supplied user when the target user ID is searched.
        when(userRepo.findById(targetUserId))
                .thenReturn(Optional.of(user));
    }

}