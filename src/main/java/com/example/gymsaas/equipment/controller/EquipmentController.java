package com.example.gymsaas.equipment.controller;

import com.example.gymsaas.common.api.ApiRes;
import com.example.gymsaas.equipment.dto.req.CategoryRequest;
import com.example.gymsaas.equipment.dto.res.CategoryResponse;
import com.example.gymsaas.equipment.dto.req.EquipmentRequest;
import com.example.gymsaas.equipment.dto.res.EquipmentResponse;
import com.example.gymsaas.equipment.dto.req.StatusRequest;
import com.example.gymsaas.equipment.service.EquipmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/equipment")
@PreAuthorize("hasAuthority('EQUIPMENT_MANAGE')")
public class EquipmentController {

    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    // ----- categories -----

    @PostMapping("/categories")
    public ResponseEntity<ApiRes<CategoryResponse>> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiRes.success("Category created", equipmentService.createCategory(request)));
    }

    @GetMapping("/categories")
    public ApiRes<List<CategoryResponse>> listCategories() {
        return ApiRes.success("Categories", equipmentService.listCategories());
    }

    // ----- equipment -----

    @PostMapping
    public ResponseEntity<ApiRes<EquipmentResponse>> create(@Valid @RequestBody EquipmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiRes.success("Equipment added", equipmentService.create(request)));
    }

    @GetMapping
    public ApiRes<List<EquipmentResponse>> list(@RequestParam(required = false) String status) {
        return ApiRes.success("Equipment list", equipmentService.list(status));
    }

    @GetMapping("/{id}")
    public ApiRes<EquipmentResponse> get(@PathVariable UUID id) {
        return ApiRes.success("Equipment", equipmentService.get(id));
    }

    @PutMapping("/{id}")
    public ApiRes<EquipmentResponse> update(@PathVariable UUID id, @Valid @RequestBody EquipmentRequest request) {
        return ApiRes.success("Equipment updated", equipmentService.update(id, request));
    }

    @PutMapping("/{id}/status")
    public ApiRes<EquipmentResponse> changeStatus(@PathVariable UUID id, @Valid @RequestBody StatusRequest request) {
        return ApiRes.success("Status updated", equipmentService.changeStatus(id, request));
    }
}