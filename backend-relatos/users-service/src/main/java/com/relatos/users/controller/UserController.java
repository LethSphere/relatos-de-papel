package com.relatos.users.controller;

import com.relatos.users.dto.UserProfileResponse;
import com.relatos.users.security.AuthenticatedUser;
import com.relatos.users.service.UserProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserProfileService userProfileService;

    public UserController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> profile(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(userProfileService.getProfile(user));
    }
}
