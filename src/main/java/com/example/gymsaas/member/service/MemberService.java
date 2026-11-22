package com.example.gymsaas.member.service;

import java.util.List;

import com.example.gymsaas.member.dto.req.MemberSignupRequest;
import com.example.gymsaas.member.dto.res.MemberResponse;

public interface MemberService {
    MemberResponse signUp(String slug, MemberSignupRequest request, String externalIdentityId);
    List<MemberResponse> listMembers();

}
