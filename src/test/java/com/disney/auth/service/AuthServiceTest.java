package com.disney.auth.service;

import com.disney.auth.AuthServiceApplication;
import com.disney.auth.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = AuthServiceApplication.class)
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Test
    void testRegister() {
        User user = User.builder()
                .email("test@example.com")
                .passwordHash("password123")
                .name("Test User")
                .build();

        User saved = authService.register(user).block();

        System.out.println("Registered User ID: " + saved.getId());
    }
}
