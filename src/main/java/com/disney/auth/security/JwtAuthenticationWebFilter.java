package com.disney.auth.security;

import com.disney.auth.repository.UserRepository;
import com.disney.auth.service.JwtService;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.Collections;

@Component
public class JwtAuthenticationWebFilter implements WebFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationWebFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {

        // 1 — get Authorization header
        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) { // If the request does not have a JWT, skip authentication.
            return chain.filter(exchange);                                           // This is important so public routes /auth/login, /auth/register still work
        }

        // 2 — extract token
        String token = authHeader.substring(7);

        // 3 — validate
        if (!jwtService.isTokenValid(token)) {  // If token is invalid → DO NOT authenticate the user.
            return chain.filter(exchange);      //Request continues unauthenticated, and the controller or security config will later
                                                // block access if the endpoint requires authentication.
        }

        // 4 — extract email
        String email;
        try {
            email = jwtService.extractEmail(token);
        } catch (Exception e) {
            return chain.filter(exchange);
        }

        // 5 — lookup user in database
        return userRepository.findByEmail(email)
                .flatMap(user -> {

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    user.getEmail(),          // principal
                                    null,                     // no credentials stored
                                    Collections.emptyList()   // no roles
                            );

                    SecurityContextImpl context = new SecurityContextImpl(authentication);

                    return chain.filter(exchange)
                            .contextWrite(ReactiveSecurityContextHolder.withSecurityContext(Mono.just(context)));
                })
                .switchIfEmpty(chain.filter(exchange)); // user not found. If not → JWT is considered invalid → continue without authentication
    }
}
