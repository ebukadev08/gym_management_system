package com.example.gymsaas.billing.repository;

import com.example.gymsaas.billing.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, UUID> {

    List<MembershipPlan> findByTenantIdAndActiveTrue(UUID tenantId);
    List<MembershipPlan> findByActiveTrue();
    Optional<MembershipPlan> findByNameIgnoreCase(String name);
}
