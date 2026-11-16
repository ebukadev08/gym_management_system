package com.example.gymsaas.identity.controller;

import com.example.gymsaas.common.api.ApiRes;
import com.example.gymsaas.common.security.AppAuthenticationToken;
import com.example.gymsaas.common.security.CurrentUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class MeController {

    @GetMapping("/me")
    public ApiRes<Map<String, Object>> me(Authentication authentication) {
        AppAuthenticationToken token = (AppAuthenticationToken) authentication;
        CurrentUser user = token.getCurrentUser();
        Map<String, Object> data = Map.of(
                "userId", user.userId(),
                "tenantId", String.valueOf(user.tenantId()),
                "email", user.email(),
                "authorities", token.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .sorted()
                        .toList());
        return ApiRes.success("Current user", data);
    }
}