package com.example.gymsaas.identity.controller;

import com.example.gymsaas.common.api.ApiRes;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** TEMPORARY: delete when the real endpoints exist. */
@RestController
@RequestMapping("/api/test")
public class RbacTestController {

    @GetMapping("/class-view")
    @PreAuthorize("hasAuthority('CLASS_VIEW')")
    public ApiRes<Void> classView() {
        return ApiRes.success("You can view classes", null);
    }

    @PostMapping("/class-create")
    @PreAuthorize("hasAuthority('CLASS_CREATE')")
    public ApiRes<Void> classCreate() {
        return ApiRes.success("You can create classes", null);
    }
}