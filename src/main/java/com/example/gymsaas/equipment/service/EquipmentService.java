package com.example.gymsaas.equipment.service;

import com.example.gymsaas.equipment.dto.req.CategoryRequest;
import com.example.gymsaas.equipment.dto.res.CategoryResponse;
import com.example.gymsaas.equipment.dto.req.EquipmentRequest;
import com.example.gymsaas.equipment.dto.res.EquipmentResponse;
import com.example.gymsaas.equipment.dto.req.StatusRequest;

import java.util.List;
import java.util.UUID;

public interface EquipmentService {

    CategoryResponse createCategory(CategoryRequest request);

    List<CategoryResponse> listCategories();

    EquipmentResponse create(EquipmentRequest request);

    List<EquipmentResponse> list(String status);

    EquipmentResponse get(UUID id);

    EquipmentResponse update(UUID id, EquipmentRequest request);

    EquipmentResponse changeStatus(UUID id, StatusRequest request);
}