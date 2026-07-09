-- =============================================================================
-- EDU v2 完整测试数据 — v3 最终版
-- 覆盖全部 19 张表，兼顾所有已修复功能场景
-- =============================================================================

USE edu_v2;

-- ==================== ADM 模块 ====================

INSERT INTO t_adm_user (id, campus_id, username, password_hash, role, status) VALUES
(1, 1, 'consultant_zhang', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CONSULTANT', 'ACTIVE'),
(2, 1, 'academic_li',      '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACADEMIC', 'ACTIVE'),
(3, 2, 'academic_wang',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACADEMIC', 'ACTIVE'),
(4, 1, 'academic_zhao',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACADEMIC', 'ACTIVE'),
(5, 1, 'finance_wang',     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'FINANCE', 'ACTIVE'),
(6, 1, 'principal_zhao',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PRINCIPAL', 'ACTIVE'),
(7, 3, 'admin_sun',        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', 'ACTIVE');

INSERT INTO t_adm_system_config (config_key, config_value, description) VALUES
('alert_warning_threshold', '5', '课时预警阈值'),
('alert_urgent_threshold', '2', '课时紧急阈值'),
('default_refund_period', '30', '默认退费处理期限'),
('campus_count', '3', '校区总数'),
('business_hours_start', '08:00', '营业开始时间'),
('business_hours_end', '21:00', '营业结束时间');

-- ==================== CRM 模块 ====================

-- 线索（测试状态流转）
INSERT INTO t_crm_lead (id, campus_id, name, phone, source, status, consultant_id) VALUES
-- PENDING：待跟进 → 可变为 跟进中/已流失
(1, 1, '刘思思', '13800138004', 'ONLINE_AD',   'PENDING',     1),
(2, 1, '黄子轩', '13800138007', 'WALK_IN',     'PENDING',     1),
-- FOLLOWING：跟进中 → 可变为 已转化/已流失
(3, 1, '杨一一', '13800138008', 'ONLINE_AD',   'FOLLOWING',   1),
(4, 2, '周朵朵', '13800138010', 'ONLINE_AD',   'FOLLOWING',   6),
-- CONVERTED：已转化，不可操作
(5, 1, '王小明', '13800138001', 'ONLINE_AD',   'CONVERTED',   1),
-- LOST：已流失，不可操作
(6, 2, '赵小雅', '13800138006', 'REFERRAL',    'LOST',        6),
(7, 2, '陈大宝', '13800138005', 'GROUND_PUSH', 'PENDING',     6),
(8, 3, '马小可', '13800138009', 'REFERRAL',    'PENDING',     6);

-- 学员
INSERT INTO t_crm_student (id, campus_id, name, phone, wechat_id, age_group, status, lead_id, consultant_id) VALUES
-- 从线索转化而来
(1, 1, '王小明', '13800138001', 'wx_xiaoming', '6-8',   'ACTIVE',   5, 1),
(2, 1, '李小红', '13800138002', 'wx_xiaohong', '9-11',  'ACTIVE',   NULL, 1),
-- 手动新建
(3, 2, '张小刚', '13800138003', NULL,           NULL,   'ACTIVE',   NULL, 6),
(4, 1, '孙一航', '13800138011', 'wx_yihang',    '6-8',   'ACTIVE',   NULL, 1),
(5, 3, '吴思远', '13800138012', 'wx_siyuan',    '12-14', 'ACTIVE',   NULL, 6),
(6, 1, '郑晓彤', '13800138013', NULL,           '9-11',  'ACTIVE',   NULL, 1),
-- 已流失（不出现在订单搜索）
(7, 2, '郭子琪', '13800138015', 'wx_ziqi',      '9-11',  'LOST',     NULL, 6),
-- 暂停（不出现在班级学员统计）
(8, 3, '林小杰', '13800138014', 'wx_xiaojie',   '6-8',   'SUSPENDED', NULL, 6);

-- ==================== ENR 模块 ====================

INSERT INTO t_enr_course (id, campus_id, name, type, unit_price, total_hours) VALUES
(1, 1, '少儿编程启蒙班',  'FIXED_HOURS', 3600.00, 30),
(2, 1, '少儿编程进阶班',  'FIXED_HOURS', 4800.00, 40),
(3, 1, '小学数学培优班',  'TERM',        2800.00, 20),
(4, 2, '少儿英语启蒙班',  'FIXED_HOURS', 3200.00, 30),
(5, 2, '少儿英语进阶班',  'FIXED_HOURS', 4200.00, 40),
(6, 3, '初中数学强化班',  'TERM',        3600.00, 24),
(7, 1, '少儿美术兴趣班',  'FIXED_HOURS', 2400.00, 20),
(8, 2, '硬笔书法基础班',  'FIXED_HOURS', 1800.00, 16),
(9, 1, '中考冲刺数学班',  'STAGE',       5600.00, 40),
(10,1, '少儿编程竞赛班',  'FIXED_HOURS', 6000.00, 50);

INSERT INTO t_enr_class (id, campus_id, course_id, name, teacher_id, room, max_capacity, occupied_count, semester_start, semester_end) VALUES
(1,  1, 1, '编程启蒙周六0930班',  2, 'A101', 20, 0, '2026-07-01', '2026-12-31'),
(2,  1, 2, '编程进阶周六1400班',  2, 'A201', 25, 0, '2026-07-01', '2026-12-31'),
(3,  1, 3, '数学培优周六1030班',  4, 'B101', 25, 0, '2026-07-01', '2026-12-31'),
(4,  2, 4, '英语启蒙周日0930班',  3, 'C101', 20, 0, '2026-07-01', '2026-12-31'),
(5,  2, 5, '英语进阶周六1400班',  3, 'C201', 25, 0, '2026-07-01', '2026-12-31'),
(6,  3, 6, '数学强化周六0830班',  3, 'D101', 30, 0, '2026-07-01', '2026-12-31'),
(7,  1, 7, '美术兴趣周六1030班',  4, 'E101', 15, 0, '2026-07-01', '2026-12-31'),
(8,  2, 8, '书法基础周日0930班',  3, 'C102', 15, 0, '2026-07-01', '2026-12-31'),
(9,  1, 9, '中考冲刺周六1400班',  2, 'B201', 30, 0, '2026-07-01', '2026-12-31'),
(10, 1, 10,'编程竞赛周六0900班',  2, 'A102', 3,  0, '2026-07-01', '2026-12-31'); -- 容量=3 用于测试满员

INSERT INTO t_enr_order (id, campus_id, order_no, student_id, class_id, total_amount, discount_amount, paid_amount, status, promotion_code) VALUES
(1,  1, 'ORD20260701001', 1, 1, 3600.00, 200.00, 3400.00, 'PAID',    'NEW2026'),
(2,  1, 'ORD20260701002', 2, 3, 2800.00, 0.00,   2800.00, 'PAID',    NULL),
(3,  2, 'ORD20260702001', 3, 4, 3200.00, 150.00, 3050.00, 'PAID',    'REFERRAL50'),
(4,  1, 'ORD20260703001', 4, 1, 3600.00, 0.00,   0.00,    'PENDING', NULL),
(5,  1, 'ORD20260704001', 6, 7, 2400.00, 100.00, 0.00,    'PENDING', 'EARLYBIRD'),
(6,  1, 'ORD20260705001', 1, 7, 2400.00, 0.00,   0.00,    'CANCELLED', NULL),
-- 班级10已满员(3人): 学员2,4,6 → 再报名应拦截
(7,  1, 'ORD20260706001', 2, 10, 6000.00, 0.00,  6000.00, 'PAID',    NULL),
(8,  1, 'ORD20260707001', 4, 10, 6000.00, 0.00,  6000.00, 'PAID',    NULL),
(9,  1, 'ORD20260708001', 6, 10, 6000.00, 0.00,  6000.00, 'PAID',    NULL);

INSERT INTO t_enr_payment (id, campus_id, order_id, channel, transaction_no, amount, status, paid_at) VALUES
(1,  1, 1, 'WECHAT',       'wx20260701001', 3400.00, 'CONFIRMED', '2026-07-01 10:05:00'),
(2,  1, 2, 'ALIPAY',       'ali20260701002',2800.00, 'CONFIRMED', '2026-07-01 14:30:00'),
(3,  2, 3, 'BANK_TRANSFER','bank20260702001',3050.00, 'CONFIRMED', '2026-07-02 09:15:00'),
(4,  1, 7, 'WECHAT',       'wx20260706001', 6000.00, 'CONFIRMED', '2026-07-06 10:00:00'),
(5,  1, 8, 'ALIPAY',       'ali20260707001',6000.00, 'CONFIRMED', '2026-07-07 11:00:00'),
(6,  1, 9, 'WECHAT',       'wx20260708001', 6000.00, 'CONFIRMED', '2026-07-08 12:00:00');

-- ==================== ACA 模块 ====================

INSERT INTO t_aca_schedule (id, campus_id, class_id, teacher_id, room_id, weekday, time_start, time_end, semester_start, semester_end) VALUES
(1, 1, 1,  2, 101, 6, '09:30', '11:00', '2026-07-01', '2026-12-31'),
(2, 1, 2,  2, 201, 6, '14:00', '15:30', '2026-07-01', '2026-12-31'),
(3, 1, 3,  4, 101, 6, '10:30', '12:00', '2026-07-01', '2026-12-31'),
(4, 2, 4,  3, 101, 7, '09:30', '11:00', '2026-07-01', '2026-12-31'),
(5, 2, 5,  3, 201, 6, '14:00', '15:30', '2026-07-01', '2026-12-31');

-- ==================== FIN 模块 ====================

INSERT INTO t_fin_refund (id, campus_id, order_id, student_id, request_amount, calculated_amount, approved_amount, reason, status) VALUES
(1, 1, 1, 1, 200.00, 200.00, 200.00, '优惠差额退款', 'APPLIED'),
(2, 1, 2, 2, 1400.00, 1260.00, NULL, '上了部分课程不满意', 'APPLIED');

-- ==================== CR-EDU-004 课时账户+预警 ====================

INSERT INTO t_stu_hours_account (id, campus_id, student_id, course_id, total_hours, consumed_hours, gift_hours, status) VALUES
(1,  1, 1, 1,  30.0, 4.0,  2.0, 'ACTIVE'),   -- 学员1 编程启蒙 剩余26h
(2,  1, 2, 3,  20.0, 0.0,  0.0, 'ACTIVE'),   -- 学员2 数学培优 剩余20h
(3,  2, 3, 4,  30.0, 2.0,  1.0, 'ACTIVE'),   -- 学员3 英语启蒙 剩余28h
(4,  1, 4, 1,  30.0, 28.0, 0.0, 'ACTIVE'),   -- 学员4 编程启蒙 剩余2h → URGENT
(5,  1, 6, 7,  20.0, 16.0, 0.0, 'ACTIVE'),   -- 学员6 美术兴趣 剩余4h → WARNING
(6,  1, 2, 9,  40.0, 2.0,  0.0, 'ACTIVE'),   -- 学员2 中考冲刺 剩余38h
(7,  1, 1, 10, 50.0, 0.0,  0.0, 'ACTIVE'),   -- 学员1 编程竞赛 剩余50h
(8,  2, 3, 1,  30.0, 0.0,  0.0, 'ACTIVE'),   -- 学员3 编程启蒙(订单4 PENDING)
(9,  1, 2, 10, 50.0, 0.0,  0.0, 'ACTIVE'),   -- 学员2 编程竞赛(订单7 PAID)
(10, 1, 4, 10, 50.0, 0.0,  0.0, 'ACTIVE'),   -- 学员4 编程竞赛(订单8 PAID)
(11, 1, 6, 10, 50.0, 0.0,  0.0, 'ACTIVE');   -- 学员6 编程竞赛(订单9 PAID)

INSERT INTO t_stu_renewal_alert (id, campus_id, student_id, course_id, remaining_hours, alert_level, notified_consultant, notified_parent) VALUES
(1, 1, 4, 1, 2.0, 'URGENT',  0, 0),  -- 学员4 紧急
(2, 1, 6, 7, 4.0, 'WARNING', 0, 0);  -- 学员6 警告
