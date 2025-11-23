package com.disney.auth.controller;

import com.disney.auth.dto.LoginRequest;
import com.disney.auth.dto.LoginResponse;
import com.disney.auth.dto.UserResponse;
import com.disney.auth.model.User;
import com.disney.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public Mono<User> register(@RequestBody User user) {
        return authService.register(user);
    }

    @PostMapping("/login")
    public Mono<LoginResponse> login(@RequestBody LoginRequest request) {
        return authService.login(request.getEmail(), request.getPassword())
                .map(LoginResponse::new);
    }

    @GetMapping("/me")
        public Mono<ResponseEntity<UserResponse>> getCurrentUser(@AuthenticationPrincipal String email) {
            return authService.getUser(email);
    }

}
