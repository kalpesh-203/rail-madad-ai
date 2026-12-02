package com.railmadad.controller;

import com.railmadad.dto.AuthDtos.AuthResponse;
import com.railmadad.dto.AuthDtos.LoginRequest;
import com.railmadad.dto.AuthDtos.RegisterRequest;
import com.railmadad.entity.Enums.Role;
import com.railmadad.entity.User;
import com.railmadad.repository.UserRepository;
import com.railmadad.security.JwtUtil;
import com.railmadad.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/passenger/auth")
public class PassengerAuthController {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public PassengerAuthController(AuthService authService, UserRepository userRepository, JwtUtil jwtUtil) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody @Valid RegisterRequest req) {
        return authService.register(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody @Valid LoginRequest req) {
        AuthResponse response = authService.login(req);
        // Admin and officer accounts must use their own login pages.
        if (!Role.PASSENGER.name().equals(response.role())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "This is not a passenger account. Use the Admin or Officer login.");
        }
        return response;
    }

    @GetMapping("/me")
    public AuthResponse me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        Role role = user.getRoles().contains(Role.PASSENGER) ? Role.PASSENGER
                : user.getRoles().contains(Role.ADMIN) ? Role.ADMIN
                : user.getRoles().contains(Role.OFFICER) ? Role.OFFICER
                : Role.PASSENGER;

        return new AuthResponse(jwtUtil.generate(user.getEmail(), user.getRoles()),
                user.getEmail(), user.getFullName(), role.name());
    }
}
