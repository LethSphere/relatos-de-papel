package com.relatos.users.service;

import com.relatos.users.dto.UserProfileResponse;
import com.relatos.users.entity.UserAccount;
import com.relatos.users.exception.ResourceNotFoundException;
import com.relatos.users.repository.UserAccountRepository;
import com.relatos.users.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserProfileService {
    private final UserAccountRepository repository;

    public UserProfileService(UserAccountRepository repository) {
        this.repository = repository;
    }

    public UserProfileResponse getProfile(AuthenticatedUser authenticatedUser) {
        UserAccount user = repository.findById(authenticatedUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario autenticado"));
        return toResponse(user);
    }

    private UserProfileResponse toResponse(UserAccount user) {
        UserProfileResponse response = new UserProfileResponse();
        response.setId(user.getId());
        response.setName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setAvatarUrl(user.getAvatarUrl());
        return response;
    }
}
