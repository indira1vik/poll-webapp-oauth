package com.alpha.pollsapp.controller;

import com.alpha.pollsapp.dto.MeResponse;
import com.alpha.pollsapp.model.User;
import com.alpha.pollsapp.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public MeResponse me(OAuth2AuthenticationToken auth) {
        User user = userService.findOrCreate(auth.getAuthorizedClientRegistrationId(), auth.getPrincipal());
        return new MeResponse(user.getId(), user.getName(), user.getEmail());
    }

}
