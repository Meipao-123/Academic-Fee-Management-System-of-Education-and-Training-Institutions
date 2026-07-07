-- =============================================================================
-- EDU v2 MySQL DDL — 19 张表含外键 + 唯一约束 + 组合索引
-- 建表顺序按外键依赖: ADM → CRM → ENR → ACA → FIN → CR-004
-- =============================================================================

CREATE DATABASE IF NOT EXISTS edu_v2 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE edu_v2;

-- ==================== ADM 模块（被依赖，先建）====================

CREATE TABLE t_adm_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(200) NOT NULL,
    role VARCHAR(30) NOT NULL COMMENT 'CONSULTANT/ACADEMIC/FINANCE/PRINCIPAL/ADMIN',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE INDEX uk_user_username (username),
    INDEX idx_user_campus_role (campus_id, role)
) COMMENT '用户';

CREATE TABLE t_adm_system_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(100) NOT NULL,
    config_value TEXT,
    description VARCHAR(500),
    updated_by VARCHAR(50),
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE INDEX uk_config_key (config_key)
) COMMENT '系统配置';

CREATE TABLE t_adm_audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT,
    operator_id BIGINT,
    operator_name VARCHAR(50),
    module VARCHAR(30),
    action VARCHAR(50),
    target_type VARCHAR(50),
    target_id VARCHAR(50),
    before_snapshot TEXT,
    after_snapshot TEXT,
    ip_address VARCHAR(50),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_created (created_at),
    INDEX idx_audit_module_action (module, action),
    INDEX idx_audit_operator_time (operator_id, created_at),
    CONSTRAINT fk_audit_operator FOREIGN KEY (operator_id) REFERENCES t_adm_user(id)
) COMMENT '审计日志';

-- ==================== CRM 模块 ====================

CREATE TABLE t_crm_lead (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    source VARCHAR(20) NOT NULL COMMENT 'ONLINE_AD/REFERRAL/WALK_IN/GROUND_PUSH',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    consultant_id BIGINT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_lead_phone (phone),
    INDEX idx_lead_campus_status (campus_id, status),
    INDEX idx_lead_consultant_status (consultant_id, status),
    CONSTRAINT fk_lead_consultant FOREIGN KEY (consultant_id) REFERENCES t_adm_user(id)
) COMMENT '线索';

CREATE TABLE t_crm_student (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    wechat_id VARCHAR(50),
    age_group VARCHAR(10),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    lead_id BIGINT,
    consultant_id BIGINT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE INDEX uk_student_phone (phone),
    INDEX idx_student_campus_status (campus_id, status),
    INDEX idx_student_consultant (consultant_id),
    CONSTRAINT fk_student_lead FOREIGN KEY (lead_id) REFERENCES t_crm_lead(id),
    CONSTRAINT fk_student_consultant FOREIGN KEY (consultant_id) REFERENCES t_adm_user(id)
) COMMENT '学员';

CREATE TABLE t_crm_follow_up (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT NOT NULL,
    lead_id BIGINT NOT NULL,
    consultant_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    follow_up_time DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_follow_lead_time (lead_id, follow_up_time),
    CONSTRAINT fk_followup_lead FOREIGN KEY (lead_id) REFERENCES t_crm_lead(id),
    CONSTRAINT fk_followup_consultant FOREIGN KEY (consultant_id) REFERENCES t_adm_user(id)
) COMMENT '跟进记录';

CREATE TABLE t_crm_referral (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT NOT NULL,
    referrer_student_id BIGINT NOT NULL,
    referred_student_id BIGINT NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE INDEX uk_referral_pair (referrer_student_id, referred_student_id),
    INDEX idx_referral_referrer (referrer_student_id),
    CONSTRAINT fk_referral_referrer FOREIGN KEY (referrer_student_id) REFERENCES t_crm_student(id),
    CONSTRAINT fk_referral_referred FOREIGN KEY (referred_student_id) REFERENCES t_crm_student(id)
) COMMENT '转介绍';

-- ==================== ENR 模块 ====================

CREATE TABLE t_enr_course (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(30) NOT NULL COMMENT 'FIXED_HOURS/TERM/STAGE',
    unit_price DECIMAL(10,2),
    total_hours INT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE INDEX uk_course_campus_name (campus_id, name),
    INDEX idx_course_campus_type (campus_id, type)
) COMMENT '课程';

CREATE TABLE t_enr_class (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    teacher_id BIGINT,
    room VARCHAR(50),
    max_capacity INT NOT NULL,
    occupied_count INT NOT NULL DEFAULT 0,
    semester_start DATE,
    semester_end DATE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE INDEX uk_class_campus_name (campus_id, name),
    INDEX idx_class_course_campus (course_id, campus_id),
    CONSTRAINT fk_class_course FOREIGN KEY (course_id) REFERENCES t_enr_course(id)
) COMMENT '班级';

CREATE TABLE t_enr_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT NOT NULL,
    order_no VARCHAR(32) NOT NULL,
    student_id BIGINT NOT NULL,
    class_id BIGINT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    discount_amount DECIMAL(10,2) DEFAULT 0.00,
    paid_amount DECIMAL(10,2) DEFAULT 0.00,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    promotion_code VARCHAR(50),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE INDEX uk_order_no (order_no),
    INDEX idx_order_student (student_id),
    INDEX idx_order_campus_status (campus_id, status),
    CONSTRAINT fk_order_student FOREIGN KEY (student_id) REFERENCES t_crm_student(id),
    CONSTRAINT fk_order_class FOREIGN KEY (class_id) REFERENCES t_enr_class(id)
) COMMENT '报名订单';

CREATE TABLE t_enr_payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT NOT NULL,
    order_id BIGINT NOT NULL,
    channel VARCHAR(20) NOT NULL COMMENT 'WECHAT/ALIPAY/BANK_TRANSFER',
    transaction_no VARCHAR(64),
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    match_label VARCHAR(20),
    paid_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE INDEX uk_payment_transaction (transaction_no),
    INDEX idx_payment_order (order_id),
    INDEX idx_payment_order_status (order_id, status),
    CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES t_enr_order(id)
) COMMENT '支付记录';

-- ==================== ACA 模块 ====================

CREATE TABLE t_aca_schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT NOT NULL,
    class_id BIGINT NOT NULL,
    teacher_id BIGINT NOT NULL,
    room_id BIGINT,
    weekday INT NOT NULL COMMENT '1=Mon~7=Sun',
    time_start TIME NOT NULL,
    time_end TIME NOT NULL,
    semester_start DATE NOT NULL,
    semester_end DATE NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE INDEX uk_schedule_slot (class_id, weekday, time_start),
    INDEX idx_schedule_teacher_weekday (teacher_id, weekday),
    INDEX idx_schedule_room_weekday (room_id, weekday),
    CONSTRAINT fk_schedule_class FOREIGN KEY (class_id) REFERENCES t_enr_class(id)
) COMMENT '排课计划';

CREATE TABLE t_aca_lesson (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT NOT NULL,
    schedule_id BIGINT NOT NULL,
    lesson_date DATE NOT NULL,
    time_start TIME NOT NULL,
    time_end TIME NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE INDEX uk_lesson_schedule_date (schedule_id, lesson_date),
    INDEX idx_lesson_date_status (lesson_date, status),
    CONSTRAINT fk_lesson_schedule FOREIGN KEY (schedule_id) REFERENCES t_aca_schedule(id)
) COMMENT '课时实例';

CREATE TABLE t_aca_attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    lesson_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL COMMENT 'PRESENT/LATE/ABSENT/LEAVE',
    method VARCHAR(20) COMMENT 'QR_SCAN/MANUAL',
    hour_type VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    check_in_time DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE INDEX uk_attendance_student_lesson (student_id, lesson_id),
    INDEX idx_attendance_lesson_status (lesson_id, status),
    CONSTRAINT fk_attendance_student FOREIGN KEY (student_id) REFERENCES t_crm_student(id),
    CONSTRAINT fk_attendance_lesson FOREIGN KEY (lesson_id) REFERENCES t_aca_lesson(id)
) COMMENT '考勤记录';

CREATE TABLE t_aca_reschedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT NOT NULL,
    schedule_id BIGINT NOT NULL,
    new_date DATE NOT NULL,
    new_time_start TIME NOT NULL,
    new_time_end TIME NOT NULL,
    reason VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    deadline DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_reschedule_status_time (status, created_at),
    CONSTRAINT fk_reschedule_schedule FOREIGN KEY (schedule_id) REFERENCES t_aca_schedule(id)
) COMMENT '调课申请';

CREATE TABLE t_aca_leave (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    lesson_id BIGINT,
    reason VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_leave_student_status (student_id, status),
    CONSTRAINT fk_leave_student FOREIGN KEY (student_id) REFERENCES t_crm_student(id),
    CONSTRAINT fk_leave_lesson FOREIGN KEY (lesson_id) REFERENCES t_aca_lesson(id)
) COMMENT '请假记录';

-- ==================== FIN 模块 ====================

CREATE TABLE t_fin_ledger (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT NOT NULL,
    order_id BIGINT NOT NULL,
    entry_type VARCHAR(20) NOT NULL COMMENT 'PAYMENT/REFUND/ADJUSTMENT',
    amount DECIMAL(10,2) NOT NULL,
    balance_after DECIMAL(10,2),
    summary VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_ledger_order (order_id),
    INDEX idx_ledger_campus_date (campus_id, created_at),
    CONSTRAINT fk_ledger_order FOREIGN KEY (order_id) REFERENCES t_enr_order(id)
) COMMENT '收费台帐';

CREATE TABLE t_fin_refund (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT NOT NULL,
    order_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    request_amount DECIMAL(10,2) NOT NULL,
    calculated_amount DECIMAL(10,2) NOT NULL,
    approved_amount DECIMAL(10,2),
    reason VARCHAR(500),
    status VARCHAR(30) NOT NULL DEFAULT 'APPLIED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_refund_order (order_id),
    INDEX idx_refund_campus_status (campus_id, status),
    CONSTRAINT fk_refund_order FOREIGN KEY (order_id) REFERENCES t_enr_order(id),
    CONSTRAINT fk_refund_student FOREIGN KEY (student_id) REFERENCES t_crm_student(id)
) COMMENT '退费申请';

-- ==================== CR-EDU-004 新增 ====================

CREATE TABLE t_stu_hours_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    total_hours DECIMAL(6,1) NOT NULL,
    consumed_hours DECIMAL(6,1) NOT NULL DEFAULT 0,
    gift_hours DECIMAL(6,1) NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE INDEX uk_account_student_course (student_id, course_id),
    CONSTRAINT fk_hours_student FOREIGN KEY (student_id) REFERENCES t_crm_student(id),
    CONSTRAINT fk_hours_course FOREIGN KEY (course_id) REFERENCES t_enr_course(id)
) COMMENT '学员课时账户';

CREATE TABLE t_stu_renewal_alert (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campus_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    remaining_hours DECIMAL(6,1) NOT NULL,
    alert_level VARCHAR(10) NOT NULL COMMENT 'WARNING/URGENT',
    notified_consultant TINYINT(1) DEFAULT 0,
    notified_parent TINYINT(1) DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_alert_campus_level (campus_id, alert_level),
    INDEX idx_alert_student (student_id),
    CONSTRAINT fk_alert_student FOREIGN KEY (student_id) REFERENCES t_crm_student(id),
    CONSTRAINT fk_alert_course FOREIGN KEY (course_id) REFERENCES t_enr_course(id)
) COMMENT '课时预警续费提醒';
