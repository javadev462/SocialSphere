package com.socialsphere.auth.service;

import com.socialsphere.auth.dto.LoginRequest;
import com.socialsphere.auth.dto.LoginResponse;
import com.socialsphere.auth.dto.Request;
import com.socialsphere.auth.dto.Response;
import com.socialsphere.auth.entity.User;
import com.socialsphere.auth.enums.Role;
import com.socialsphere.auth.exception.AuthException;
import com.socialsphere.auth.repository.UserRepo;
import com.socialsphere.auth.security.JwtSecurity;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService{
    //Mandatory dependencies should be final so it cannot be reassigned
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtSecurity jwtSecurity;

    public AuthServiceImpl(UserRepo userRepo, PasswordEncoder passwordEncoder,
                           JwtSecurity jwtSecurity) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtSecurity = jwtSecurity;
    }

    @Override
    public Response register(Request request) {
        // Check if email already exists
        if (userRepo.existsByEmail(request.email())) {
            throw new RuntimeException("Email already registered");
        }

        // Check if username already exists
        if (userRepo.existsByUsername(request.username())) {
            throw new RuntimeException("Username already taken");
        }

        // Create User entity
        User user = new User();

        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        user.setEnabled(true);

        // Save user
        User savedUser = userRepo.save(user);

        // Return response
        return new Response(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                "User registered successfully",
                savedUser.getCreatedAt()
        );
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        System.out.println("Login email: " + request.email());

        // Step 1: Find user
        User user = userRepo.findByEmail(request.email())
                .orElseThrow(() -> {
                    System.out.println("DEBUG: User not found");
                    return new RuntimeException("Invalid email or password");
                });

        System.out.println("DEBUG: User found");

        // Step 2: Verify password
        boolean passwordMatched = passwordEncoder.matches(
                request.password(),
                user.getPassword()
        );

        System.out.println("DEBUG: Password matched = " + passwordMatched);

        if (!passwordMatched) {
            throw new RuntimeException("Invalid email or password");
        }

        //step 3: Generate token
        String token = jwtSecurity.generateToken(user.getEmail());

        // Step 4: Return response
        return new LoginResponse(
                token,
                "Bearer",
                "Login successful"
        );
    }

}
