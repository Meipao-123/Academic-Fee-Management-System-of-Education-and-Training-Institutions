package com.meipao.edu.crm.controller;

import com.meipao.edu.core.model.dto.ApiResponse;
import com.meipao.edu.crm.model.entity.HoursAccount;
import com.meipao.edu.crm.model.entity.RenewalAlert;
import com.meipao.edu.crm.service.HoursAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 课时预警 API — CR-EDU-004 */
@RestController
@RequestMapping("/api/v1/crm/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final HoursAlertService hoursAlertService;

    @GetMapping("/low-hours")
    public ApiResponse<List<HoursAccount>> lowHours() {
        return ApiResponse.success(hoursAlertService.getLowHoursStudents());
    }

    @PostMapping("/check-now")
    public ApiResponse<String> checkNow() {
        hoursAlertService.checkAndAlertAll();
        return ApiResponse.success("扫描完成");
    }
}
