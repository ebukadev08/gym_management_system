package com.example.gymsaas.member.service.serviceImpl;

import com.example.gymsaas.common.exception.ApiException;
import com.example.gymsaas.common.tenant.TenantContext;
import com.example.gymsaas.identity.entity.Role;
import com.example.gymsaas.identity.entity.User;
import com.example.gymsaas.identity.repository.RoleRepository;
import com.example.gymsaas.identity.repository.UserRepository;
import com.example.gymsaas.member.dto.res.MemberResponse;
import com.example.gymsaas.member.dto.req.MemberSignupRequest;
import com.example.gymsaas.member.entity.Member;
import com.example.gymsaas.member.repository.MemberRepository;
import com.example.gymsaas.member.service.MemberService;
import com.example.gymsaas.tenant.entity.Tenant;
import com.example.gymsaas.tenant.enums.TenantStatus;
import com.example.gymsaas.tenant.repository.TenantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

@Service
public class MemberServiceImpl implements MemberService {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final MemberRepository memberRepository;
    private final TransactionTemplate transactionTemplate;

    public MemberServiceImpl(TenantRepository tenantRepository,
                         UserRepository userRepository,
                         RoleRepository roleRepository,
                         MemberRepository memberRepository,
                         TransactionTemplate transactionTemplate) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.memberRepository = memberRepository;
        this.transactionTemplate = transactionTemplate;
    }

    // No @Transactional here on purpose: the gym must be set BEFORE the transaction starts
    public MemberResponse signUp(String slug, MemberSignupRequest request, String externalIdentityId) {
        Tenant tenant = tenantRepository.findBySlug(slug)
                .filter(t -> t.getStatus() == TenantStatus.ACTIVE)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Gym not found"));

        return TenantContext.callAs(tenant.getId(),
                () -> transactionTemplate.execute(status -> createMember(tenant, request, externalIdentityId)));
    }

    // Only returns the members of the caller's own gym (Hibernate filters by itself)
    @Transactional(readOnly = true)
    public List<MemberResponse> listMembers() {
        return memberRepository.findAll().stream().map(this::toResponse).toList();
    }

    private MemberResponse createMember(Tenant tenant, MemberSignupRequest request, String externalIdentityId) {
        if (userRepository.findByExternalIdentityId(externalIdentityId).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "You already have an account");
        }
        if (userRepository.existsByTenantIdAndEmailIgnoreCase(tenant.getId(), request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "A user with this email already exists in this gym");
        }
        Role memberRole = roleRepository.findByName("MEMBER")
                .orElseThrow(() -> new IllegalStateException("MEMBER role is missing. Check the seed migration."));

        User user = new User();
        user.setTenantId(tenant.getId());
        user.setEmail(request.email());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setExternalIdentityId(externalIdentityId);
        user.setPreferredLanguageCode(tenant.getDefaultLanguageCode());
        user.getRoles().add(memberRole);
        user = userRepository.save(user);

        // tenant_id on the Member row is filled in by Hibernate from the context set above
        Member member = new Member();
        member.setUser(user);
        member.setPhone(request.phone());
        member.setDateOfBirth(request.dateOfBirth());
        member = memberRepository.save(member);

        return toResponse(member);
    }

    private MemberResponse toResponse(Member member) {
        User user = member.getUser();
        return new MemberResponse(member.getId(), user.getId(), user.getEmail(),
                user.getFirstName(), user.getLastName(), member.getPhone());
    }
}