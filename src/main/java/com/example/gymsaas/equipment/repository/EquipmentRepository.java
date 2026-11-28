package com.example.gymsaas.equipment.repository;

import com.example.gymsaas.equipment.entity.*;
import com.example.gymsaas.equipment.enums.EquipmentStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, UUID> {

    List<Equipment> findByTenantId(UUID tenantId);
    Optional<Equipment> findBySerialNumberIgnoreCase(String serialNumber);
    List<Equipment> findByStatus(EquipmentStatus status);
}
