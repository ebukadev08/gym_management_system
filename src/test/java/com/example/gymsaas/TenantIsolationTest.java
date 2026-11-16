package com.example.gymsaas;

import com.example.gymsaas.common.tenant.TenantContext;
import com.example.gymsaas.gymClasses.entity.GymClass;
import com.example.gymsaas.gymClasses.repository.GymClassRepository;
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

@SpringBootTest
class TenantIsolationTest {

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private GymClassRepository gymClassRepository;

    private final List<Tenant> createdTenants = new ArrayList<>();

    @Test
    void each_gym_only_sees_its_own_classes() {
        Tenant gymA = createTenant("Gym A");
        Tenant gymB = createTenant("Gym B");

        createClassAs(gymA, "Yoga");
        createClassAs(gymA, "Spinning");
        createClassAs(gymB, "Boxing");

        TenantContext.setTenantId(gymA.getId());
        assertThat(gymClassRepository.findAll())
                .extracting(GymClass::getName)
                .containsExactlyInAnyOrder("Yoga", "Spinning");

        TenantContext.setTenantId(gymB.getId());
        assertThat(gymClassRepository.findAll())
                .extracting(GymClass::getName)
                .containsExactly("Boxing");

        TenantContext.clear();
        assertThat(gymClassRepository.findAll()).isEmpty();
    }

    @AfterEach
    void cleanUp() {
        for (Tenant tenant : createdTenants) {
            TenantContext.setTenantId(tenant.getId());
            gymClassRepository.deleteAll();
        }
        TenantContext.clear();
        tenantRepository.deleteAll(createdTenants);
        createdTenants.clear();
    }

    private Tenant createTenant(String name) {
        Tenant tenant = new Tenant();
        tenant.setName(name);
        tenant.setSlug(name.toLowerCase().replace(" ", "-") + "-" + UUID.randomUUID().toString().substring(0, 8));
        Tenant saved = tenantRepository.save(tenant);
        createdTenants.add(saved);
        return saved;
    }

    private void createClassAs(Tenant tenant, String className) {
        TenantContext.callAs(tenant.getId(), () -> {
            GymClass gymClass = new GymClass();
            gymClass.setName(className);
            return gymClassRepository.save(gymClass);
        });
    }
}