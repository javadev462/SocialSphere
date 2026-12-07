package com.socialsphere.users.controller;
import com.socialsphere.users.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    // Mock the UserService to isolate controller testing.
    @Mock
    private UserService userService;

    // Inject the mocked UserService into UserController.
    @InjectMocks
    private UserController userController;

    @Test
    void shouldFollowUserSuccessfully() {

        // Arrange: Prepare authenticated user and target user.
        String currentUserEmail = "ronak@example.com";
        UUID targetUserId = UUID.randomUUID();

        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);

        // Mock the authenticated user's email.
        Mockito.when(authentication.getName()).thenReturn(currentUserEmail);

        // Act: Invoke the controller endpoint.
        ResponseEntity<Void> response =
                userController.followUser(targetUserId, authentication);

        // Assert: Verify HTTP 204 No Content response.
        Assertions.assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());

        // Verify that the service received the correct current and target users.
        Mockito.verify(userService).followUser(currentUserEmail, targetUserId);
    }
}
