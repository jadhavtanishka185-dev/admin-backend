package com.gadaelectronics.controller;

import com.gadaelectronics.dto.admin.DashboardResponse;
import com.gadaelectronics.service.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    @GetMapping
    public DashboardResponse get() {
        return adminDashboardService.getDashboard();
    }
}

