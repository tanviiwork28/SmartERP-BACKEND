package com.smarterp.auth.service.impl;

import com.smarterp.auth.dto.AuthResponse;
import com.smarterp.auth.dto.LoginRequest;
import com.smarterp.auth.dto.RegisterRequest;
import com.smarterp.auth.service.AuthService;
import com.smarterp.exception.DuplicateResourceException;
import com.smarterp.security.JwtTokenProvider;
import com.smarterp.security.UserPrincipal;
import com.smarterp.user.entity.Role;
import com.smarterp.user.entity.User;
import com.smarterp.user.mapper.UserMapper;
import com.smarterp.user.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserMapper userMapper;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager,
                           JwtTokenProvider tokenProvider,
                           UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException("Email already registered: " + request.email());
        }

        Set<Role> roles = (request.roles() == null || request.roles().isEmpty())
                ? new HashSet<>(Set.of(Role.USER))   // default role
                : new HashSet<>(request.roles());

        User user = User.builder()
                .fullName(request.fullName())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))  // never store plaintext
                .enabled(true)
                .roles(roles)
                .build();

        User saved = userRepository.save(user);

        // Issue a token immediately so the client is logged in after registering.
        String token = tokenProvider.generateToken(UserPrincipal.from(saved));
        return buildResponse(token, saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        // Delegates credential checking to Spring Security; throws BadCredentialsException on mismatch.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String token = tokenProvider.generateToken(principal);

        User user = userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(); // present by definition after successful auth
        return buildResponse(token, user);
    }

    private AuthResponse buildResponse(String token, User user) {
        return AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresInMs(tokenProvider.getExpirationMs())
                .user(userMapper.toResponse(user))
                .build();
    }
}
