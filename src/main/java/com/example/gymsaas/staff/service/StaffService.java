package com.example.gymsaas.staff.service;

import java.util.List;
import java.util.UUID;

import com.example.gymsaas.common.security.CurrentUser;
import com.example.gymsaas.staff.dto.req.AssignRoleRequest;
import com.example.gymsaas.staff.dto.req.OnboardStaffRequest;
import com.example.gymsaas.staff.dto.res.StaffResponse;

public interface StaffService {

    StaffResponse onboard(OnboardStaffRequest request, CurrentUser caller, boolean callerIsAdmin);
    StaffResponse assignRole(UUID userId, AssignRoleRequest request, CurrentUser caller, boolean callerIsAdmin);
    List<StaffResponse> listStaff();

}
