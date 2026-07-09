package com.meipao.edu.crm.service;

import com.meipao.edu.crm.model.entity.HoursAccount;
import com.meipao.edu.crm.model.entity.RenewalAlert;
import java.util.List;

/** 课时预警服务 — CR-EDU-004 */
public interface HoursAlertService {
    List<HoursAccount> getLowHoursStudents();
    List<HoursAccount> getAllHoursAccounts();
    List<RenewalAlert> getAllAlerts();
    RenewalAlert createAlert(Long campusId, Long studentId, Long courseId, java.math.BigDecimal remainingHours, String level);
    void checkAndAlertAll(); // 定时任务：扫描所有即将耗课学员并生成提醒
}
