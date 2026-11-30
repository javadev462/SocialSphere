package com.socialsphere.auth.controller;

import com.socialsphere.auth.dto.LoginRequest;
import com.socialsphere.auth.dto.LoginResponse;
import com.socialsphere.auth.dto.Request;
import com.socialsphere.auth.dto.Response;
import com.socialsphere.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<Response> register(
            @Valid @RequestBody Request request) {

        Response response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody @Valid LoginRequest request) {

        System.out.println("Received email: " + request.email());
        LoginResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }



}
