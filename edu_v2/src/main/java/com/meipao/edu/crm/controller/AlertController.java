package com.meipao.edu.crm.controller;

import com.meipao.edu.core.model.dto.ApiResponse;
import com.meipao.edu.crm.model.entity.HoursAccount;
import com.meipao.edu.crm.model.entity.RenewalAlert;
import com.meipao.edu.crm.service.HoursAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 课时与预警 API — CR-EDU-004 */
@RestController
@RequestMapping("/api/v1/crm")
@RequiredArgsConstructor
public class AlertController {

    private final HoursAlertService hoursAlertService;
    private final com.meipao.edu.crm.repository.HoursAccountRepository hoursAccountRepository;
    private final com.meipao.edu.crm.repository.RenewalAlertRepository alertRepository;


    // ── 课时账户 ──

    @GetMapping("/hours-accounts")
    public ApiResponse<List<HoursAccount>> listHoursAccounts() {
        return ApiResponse.success(hoursAlertService.getAllHoursAccounts());
    }

    /** 消耗课时（自动检查并生成续费预警） */
    @PostMapping("/hours-accounts/{id}/consume")
    public ApiResponse<HoursAccount> consumeHours(@PathVariable Long id,
                                                   @RequestParam java.math.BigDecimal hours) {
        HoursAccount account = hoursAccountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("课时账户不存在"));
        account.setConsumedHours(account.getConsumedHours().add(hours));
        if (account.getConsumedHours().compareTo(account.getTotalHours()) >= 0) {
            account.setStatus("DEPLETED");
        }
        account = hoursAccountRepository.save(account);
        // 自动检查并生成续费预警
        java.math.BigDecimal remaining = account.getTotalHours().subtract(account.getConsumedHours());
        if (remaining.compareTo(new java.math.BigDecimal("5")) <= 0 && account.getStatus().equals("ACTIVE")) {
            String level = remaining.compareTo(new java.math.BigDecimal("2")) <= 0 ? "URGENT" : "WARNING";
            hoursAlertService.createAlert(account.getCampusId(), account.getStudentId(), account.getCourseId(), remaining, level);
        }
        return ApiResponse.success(account);
    }

    /** 调整课时（增加总课时或赠送课时） */
    @PutMapping("/hours-accounts/{id}")
    public ApiResponse<HoursAccount> updateHours(@PathVariable Long id,
                                                  @RequestBody java.util.Map<String, Object> body) {
        HoursAccount account = hoursAccountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("课时账户不存在"));
        if (body.containsKey("totalHours")) {
            account.setTotalHours(new java.math.BigDecimal(body.get("totalHours").toString()));
        }
        if (body.containsKey("giftHours")) {
            account.setGiftHours(new java.math.BigDecimal(body.get("giftHours").toString()));
        }
        if (body.containsKey("status")) {
            account.setStatus(body.get("status").toString());
        }
        // 如果总课时>已消耗，自动恢复为ACTIVE
        if (account.getTotalHours().compareTo(account.getConsumedHours()) > 0) {
            account.setStatus("ACTIVE");
        }
        return ApiResponse.success(hoursAccountRepository.save(account));
    }

    @GetMapping("/alerts/low-hours")
    public ApiResponse<List<HoursAccount>> lowHours() {
        return ApiResponse.success(hoursAlertService.getLowHoursStudents());
    }

    // ── 续费预警 ──

    @GetMapping("/alerts")
    public ApiResponse<List<RenewalAlert>> listAlerts() {
        return ApiResponse.success(hoursAlertService.getAllAlerts());
    }

    /** 标记已通知顾问 */
    @PutMapping("/alerts/{id}/notify-consultant")
    public ApiResponse<RenewalAlert> notifyConsultant(@PathVariable Long id) {
        RenewalAlert alert = alertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预警记录不存在"));
        alert.setNotifiedConsultant(true);
        return ApiResponse.success(alertRepository.save(alert));
    }

    /** 标记已通知家长 */
    @PutMapping("/alerts/{id}/notify-parent")
    public ApiResponse<RenewalAlert> notifyParent(@PathVariable Long id) {
        RenewalAlert alert = alertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预警记录不存在"));
        alert.setNotifiedParent(true);
        return ApiResponse.success(alertRepository.save(alert));
    }

    @PostMapping("/alerts/check-now")
    public ApiResponse<String> checkNow() {
        hoursAlertService.checkAndAlertAll();
        return ApiResponse.success("扫描完成");
    }
}
