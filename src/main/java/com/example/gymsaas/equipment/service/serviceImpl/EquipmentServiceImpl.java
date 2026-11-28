package com.example.gymsaas.equipment.service.serviceImpl;

import com.example.gymsaas.common.exception.ApiException;
import com.example.gymsaas.equipment.dto.req.CategoryRequest;
import com.example.gymsaas.equipment.dto.res.CategoryResponse;
import com.example.gymsaas.equipment.dto.req.EquipmentRequest;
import com.example.gymsaas.equipment.dto.res.EquipmentResponse;
import com.example.gymsaas.equipment.dto.req.StatusRequest;
import com.example.gymsaas.equipment.entity.Equipment;
import com.example.gymsaas.equipment.entity.EquipmentCategory;
import com.example.gymsaas.equipment.enums.EquipmentStatus;
import com.example.gymsaas.equipment.repository.EquipmentCategoryRepository;
import com.example.gymsaas.equipment.repository.EquipmentRepository;
import com.example.gymsaas.equipment.service.EquipmentService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class EquipmentServiceImpl implements EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentCategoryRepository categoryRepository;

    public EquipmentServiceImpl(EquipmentRepository equipmentRepository,
                                EquipmentCategoryRepository categoryRepository) {
        this.equipmentRepository = equipmentRepository;
        this.categoryRepository = categoryRepository;
    }

    // ----- categories -----

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ApiException(HttpStatus.CONFLICT, "This category already exists");
        }
        EquipmentCategory category = new EquipmentCategory();
        category.setName(name);
        category = categoryRepository.save(category);
        return new CategoryResponse(category.getId(), category.getName());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> listCategories() {
        return categoryRepository.findAll().stream()
                .sorted(Comparator.comparing(EquipmentCategory::getName, String.CASE_INSENSITIVE_ORDER))
                .map(c -> new CategoryResponse(c.getId(), c.getName()))
                .toList();
    }

    // ----- equipment -----

    @Override
    @Transactional
    public EquipmentResponse create(EquipmentRequest request) {
        String serial = cleanSerial(request.serialNumber());
        checkSerialIsFree(serial, null);

        Equipment equipment = new Equipment();
        apply(equipment, request, serial);
        return toResponse(equipmentRepository.save(equipment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EquipmentResponse> list(String status) {
        List<Equipment> items = (status == null || status.isBlank())
                ? equipmentRepository.findAll()
                : equipmentRepository.findByStatus(parseStatus(status));

        return items.stream()
                .sorted(Comparator.comparing(Equipment::getName, String.CASE_INSENSITIVE_ORDER))
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EquipmentResponse get(UUID id) {
        return toResponse(find(id));
    }

    @Override
    @Transactional
    public EquipmentResponse update(UUID id, EquipmentRequest request) {
        Equipment equipment = find(id);
        if (equipment.getStatus() == EquipmentStatus.RETIRED) {
            throw new ApiException(HttpStatus.CONFLICT, "Retired equipment cannot be changed");
        }
        String serial = cleanSerial(request.serialNumber());
        checkSerialIsFree(serial, equipment.getId());

        apply(equipment, request, serial);
        return toResponse(equipment);   // saved automatically when the transaction ends
    }

    @Override
    @Transactional
    public EquipmentResponse changeStatus(UUID id, StatusRequest request) {
        Equipment equipment = find(id);
        if (equipment.getStatus() == EquipmentStatus.RETIRED) {
            throw new ApiException(HttpStatus.CONFLICT, "Retired equipment cannot be changed");
        }
        equipment.setStatus(parseStatus(request.status()));
        return toResponse(equipment);
    }

    // ----- helpers -----

    // findById is limited to the caller's gym by Hibernate, so another gym's item is "not found"
    private Equipment find(UUID id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Equipment not found"));
    }

    private void apply(Equipment equipment, EquipmentRequest request, String serial) {
        EquipmentCategory category = null;
        if (request.categoryId() != null) {
            category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found"));
        }
        equipment.setName(request.name().trim());
        equipment.setCategory(category);
        equipment.setSerialNumber(serial);
        equipment.setPurchasedAt(request.purchasedAt());
    }

    private String cleanSerial(String serial) {
        return (serial == null || serial.isBlank()) ? null : serial.trim();
    }

    private void checkSerialIsFree(String serial, UUID ownId) {
        if (serial == null) {
            return;
        }
        equipmentRepository.findBySerialNumberIgnoreCase(serial)
                .filter(other -> !other.getId().equals(ownId))
                .ifPresent(other -> {
                    throw new ApiException(HttpStatus.CONFLICT, "Another item already has this serial number");
                });
    }

    private EquipmentStatus parseStatus(String value) {
        try {
            return EquipmentStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Status must be AVAILABLE, IN_USE, MAINTENANCE or RETIRED");
        }
    }

    private EquipmentResponse toResponse(Equipment equipment) {
        EquipmentCategory category = equipment.getCategory();
        return new EquipmentResponse(
                equipment.getId(),
                equipment.getName(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null,
                equipment.getSerialNumber(),
                equipment.getStatus().name(),
                equipment.getPurchasedAt());
    }
}