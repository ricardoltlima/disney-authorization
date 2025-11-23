package com.disney.auth.service;

import com.disney.auth.dto.UserResponse;
import com.disney.auth.exception.UserNotFoundException;
import com.disney.auth.model.User;
import com.disney.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    private final JwtService jwtService;


    public Mono<User> register(User user) {
        return userRepository.findByEmail(user.getEmail())
                .flatMap(existing -> Mono.<User>error(new RuntimeException("Email already registered")))
                .switchIfEmpty(
                        Mono.defer(() -> {
                            user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
                            return userRepository.save(user);
                        })
                );
    }

    public Mono<String> login(String email, String password) {
        return userRepository.findByEmail(email)
                .switchIfEmpty(Mono.error(new RuntimeException("Invalid credentials")))
                .flatMap(user -> {
                    boolean match = passwordEncoder.matches(password, user.getPasswordHash());
                    if (!match) {
                        return Mono.error(new RuntimeException("Invalid credentials"));
                    }
                    String jwt = jwtService.generateToken(user.getId(), user.getEmail());
                    return Mono.just(jwt);
                });
    }

    public Mono<ResponseEntity<UserResponse>> getUser(String email) {
        return userRepository.findByEmail(email)
                .map(user -> ResponseEntity.ok(new UserResponse(user.getName(), user.getEmail())))
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found")));
    }
}
