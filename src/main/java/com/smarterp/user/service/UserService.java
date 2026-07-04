package com.smarterp.user.service;

import com.smarterp.user.dto.UserResponse;

import java.util.List;

/**
 * User-facing read operations. Write operations during registration live in AuthService.
 */
public interface UserService {

    /** The currently authenticated user's profile. */
    UserResponse getCurrentUser(String email);

    UserResponse getById(Long id);

    List<UserResponse> getAll();
}
