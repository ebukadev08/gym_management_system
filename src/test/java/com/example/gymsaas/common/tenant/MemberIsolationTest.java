package com.example.gymsaas.common.tenant;

import com.example.gymsaas.common.exception.ApiException;
import com.example.gymsaas.identity.repository.UserRepository;
import com.example.gymsaas.member.dto.req.MemberSignupRequest;
import com.example.gymsaas.member.repository.MemberRepository;
import com.example.gymsaas.member.service.MemberService;
import com.example.gymsaas.tenant.entity.Tenant;
import com.example.gymsaas.tenant.repository.TenantRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class MemberIsolationTest {

    @Autowired
    private TenantRepository tenantRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private MemberService memberService;

    private final List<Tenant> tenants = new ArrayList<>();

    @Test
    void each_gym_only_sees_its_own_members() {
        Tenant gymA = createTenant("Gym A");
        Tenant gymB = createTenant("Gym B");

        memberService.signUp(gymA.getSlug(), request("ada@a.com"), newThunderId());
        memberService.signUp(gymA.getSlug(), request("bola@a.com"), newThunderId());
        memberService.signUp(gymB.getSlug(), request("chi@b.com"), newThunderId());

        TenantContext.setTenantId(gymA.getId());
        assertThat(memberRepository.findAll()).hasSize(2);
        assertThat(memberRepository.findAll()).allMatch(m -> m.getTenantId().equals(gymA.getId()));

        TenantContext.setTenantId(gymB.getId());
        assertThat(memberRepository.findAll()).hasSize(1);

        TenantContext.clear();
        assertThat(memberRepository.findAll()).isEmpty();
    }

    @Test
    void unknown_gym_is_rejected() {
        assertThatThrownBy(() -> memberService.signUp("no-such-gym", request("x@x.com"), newThunderId()))
                .isInstanceOf(ApiException.class)
                .hasMessage("Gym not found");
    }

    @Test
    void same_email_twice_in_one_gym_is_rejected_but_allowed_in_another_gym() {
        Tenant gymA = createTenant("Gym A");
        Tenant gymB = createTenant("Gym B");

        memberService.signUp(gymA.getSlug(), request("same@mail.com"), newThunderId());

        assertThatThrownBy(() -> memberService.signUp(gymA.getSlug(), request("same@mail.com"), newThunderId()))
                .isInstanceOf(ApiException.class);

        memberService.signUp(gymB.getSlug(), request("same@mail.com"), newThunderId());   // no error
    }

    @AfterEach
    void cleanUp() {
        for (Tenant tenant : tenants) {
            TenantContext.callAs(tenant.getId(), () -> {
                memberRepository.deleteAll();
                return null;
            });
            userRepository.deleteAll(userRepository.findByTenantId(tenant.getId()));
        }
        tenantRepository.deleteAll(tenants);
        TenantContext.clear();
        tenants.clear();
    }

    private Tenant createTenant(String name) {
        Tenant tenant = new Tenant();
        tenant.setName(name);
        tenant.setSlug(name.toLowerCase().replace(" ", "-") + "-" + UUID.randomUUID().toString().substring(0, 8));
        Tenant saved = tenantRepository.save(tenant);
        tenants.add(saved);
        return saved;
    }

    private MemberSignupRequest request(String email) {
        return new MemberSignupRequest(email, "Test", "Member", null, null);
    }

    private String newThunderId() {
        return "test-" + UUID.randomUUID();
    }
}