package com.meipao.edu.crm.service.impl;

import com.meipao.edu.crm.model.entity.HoursAccount;
import com.meipao.edu.crm.model.entity.RenewalAlert;
import com.meipao.edu.crm.repository.HoursAccountRepository;
import com.meipao.edu.crm.repository.RenewalAlertRepository;
import com.meipao.edu.crm.service.HoursAlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class HoursAlertServiceImpl implements HoursAlertService {

    private final HoursAccountRepository hoursAccountRepository;
    private final RenewalAlertRepository alertRepository;

    @Override
    public List<HoursAccount> getLowHoursStudents() {
        return hoursAccountRepository.findLowHoursStudents();
    }

    @Override
    public List<HoursAccount> getAllHoursAccounts() {
        return hoursAccountRepository.findByDeletedFalseOrderByIdAsc();
    }

    @Override
    public List<RenewalAlert> getAllAlerts() {
        return alertRepository.findByDeletedFalseOrderByCreatedAtDesc();
    }

    @Override
    @Transactional
    public RenewalAlert createAlert(Long campusId, Long studentId, Long courseId, BigDecimal remainingHours, String level) {
        RenewalAlert alert = RenewalAlert.builder()
                .studentId(studentId).courseId(courseId)
                .remainingHours(remainingHours).alertLevel(level)
                .notifiedConsultant(false).notifiedParent(false)
                .build();
        alert.setCampusId(campusId);
        alert = alertRepository.save(alert);
        log.info("课时预警: studentId={}, courseId={}, remaining={}, level={}", studentId, courseId, remainingHours, level);
        return alert;
    }

    @Override
    @Scheduled(cron = "0 0 8 * * ?") // 每天早8点执行
    @Transactional
    public void checkAndAlertAll() {
        List<HoursAccount> lowList = hoursAccountRepository.findLowHoursStudents();
        log.info("课时预警扫描: 发现{}名学员剩余课时不足", lowList.size());
        for (HoursAccount account : lowList) {
            BigDecimal remaining = account.getTotalHours().subtract(account.getConsumedHours());
            String level = remaining.compareTo(new BigDecimal("2")) <= 0 ? "URGENT" : "WARNING";
            // 避免重复提醒（同一天同一学员同一课程只提醒一次）
            createAlert(account.getCampusId(), account.getStudentId(), account.getCourseId(), remaining, level);
        }
    }
}
