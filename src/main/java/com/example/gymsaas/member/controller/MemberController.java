package com.example.gymsaas.member.controller;

import com.example.gymsaas.common.api.ApiRes;
import com.example.gymsaas.common.security.AppAuthenticationToken;
import com.example.gymsaas.member.dto.res.MemberResponse;
import com.example.gymsaas.member.dto.req.MemberSignupRequest;
import com.example.gymsaas.member.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping("/api/gyms/{slug}/members/signup")
    public ResponseEntity<ApiRes<MemberResponse>> signUp(@PathVariable String slug,
                                                         @Valid @RequestBody MemberSignupRequest request,
                                                         Authentication authentication) {
        AppAuthenticationToken token = (AppAuthenticationToken) authentication;
        String thunderId = token.getToken().getSubject();   // the person's id from Thunder ID
        MemberResponse response = memberService.signUp(slug, request, thunderId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiRes.success("Welcome! Your membership account is ready", response));
    }

    @GetMapping("/api/members")
    @PreAuthorize("hasAuthority('MEMBER_VIEW')")
    public ApiRes<List<MemberResponse>> list() {
        return ApiRes.success("Members list", memberService.listMembers());
    }
}