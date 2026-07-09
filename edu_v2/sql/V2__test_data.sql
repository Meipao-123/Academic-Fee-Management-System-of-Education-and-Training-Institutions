-- =============================================================================
-- EDU v2 测试数据 — 覆盖 19 张表
-- 插入顺序按外键依赖: ADM → CRM → ENR → ACA → FIN → CR-004
-- =============================================================================

USE edu_v2;

-- ==================== ADM 模块 ====================

-- 校区 (campus_id 手动管理，因无 campus 表)
-- 1=旗舰校区, 2=南山校区, 3=福田校区

-- 用户 (5 种角色)
INSERT INTO t_adm_user (id, campus_id, username, password_hash, role, status) VALUES
(1, 1, 'consultant_zhang', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CONSULTANT', 'ACTIVE'),
(2, 1, 'academic_li',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACADEMIC', 'ACTIVE'),
(3, 2, 'finance_wang',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'FINANCE', 'ACTIVE'),
(4, 1, 'principal_zhao', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PRINCIPAL', 'ACTIVE'),
(5, 3, 'admin_sun',      '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', 'ACTIVE'),
(6, 2, 'consultant_zhou','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CONSULTANT', 'ACTIVE'),
(7, 3, 'academic_wu',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACADEMIC', 'ACTIVE'),
(8, 1, 'finance_liu',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'FINANCE', 'ACTIVE');

INSERT INTO t_adm_system_config (config_key, config_value, description) VALUES
('alert_warning_threshold', '5', '课时预警阈值（剩余课时≤此值触发警告）'),
('alert_urgent_threshold', '2', '课时紧急阈值（剩余课时≤此值触发紧急提醒）'),
('default_refund_period', '30', '默认退费处理期限（天）'),
('campus_count', '3', '校区总数'),
('business_hours_start', '08:00', '营业开始时间'),
('business_hours_end', '21:00', '营业结束时间');

-- ==================== CRM 模块 ====================

-- 线索
INSERT INTO t_crm_lead (id, campus_id, name, phone, source, status, consultant_id) VALUES
(1,  1, '王小明', '13800138001', 'ONLINE_AD',   'CONVERTED',   1),
(2,  1, '李小红', '13800138002', 'REFERRAL',    'CONVERTED',   1),
(3,  2, '张小刚', '13800138003', 'WALK_IN',     'CONVERTED',   6),
(4,  1, '刘思思', '13800138004', 'ONLINE_AD',   'FOLLOWING', 1),
(5,  2, '陈大宝', '13800138005', 'GROUND_PUSH', 'CONVERTED',   6),
(6,  3, '赵小雅', '13800138006', 'REFERRAL',    'PENDING',     6),
(7,  1, '黄子轩', '13800138007', 'WALK_IN',     'FOLLOWING', 1),
(8,  1, '杨一一', '13800138008', 'ONLINE_AD',   'PENDING',     1),
(9,  2, '马小可', '13800138009', 'REFERRAL',    'CONVERTED',   6),
(10, 3, '周朵朵', '13800138010', 'ONLINE_AD',   'FOLLOWING', 6);

-- 学员
INSERT INTO t_crm_student (id, campus_id, name, phone, wechat_id, age_group, status, lead_id, consultant_id) VALUES
(1, 1, '王小明', '13800138001', 'wx_xiaoming',  '6-8',   'ACTIVE',  1, 1),
(2, 1, '李小红', '13800138002', 'wx_xiaohong',  '9-11',  'ACTIVE',  2, 1),
(3, 2, '张小刚', '13800138003', 'wx_xiaogang',  '12-14', 'ACTIVE',  3, 6),
(4, 2, '陈大宝', '13800138005', 'wx_dabao',     '6-8',   'ACTIVE',  5, 6),
(5, 2, '马小可', '13800138009', 'wx_xiaoke',    '9-11',  'ACTIVE',  9, 6),
(6, 1, '孙一航', '13800138011', 'wx_yihang',    '6-8',   'ACTIVE',  NULL, 1),
(7, 3, '吴思远', '13800138012', 'wx_siyuan',    '12-14', 'ACTIVE',  NULL, 6),
(8, 1, '郑晓彤', '13800138013', 'wx_xiaotong',  '9-11',  'ACTIVE',  NULL, 1),
(9, 3, '林小杰', '13800138014', 'wx_xiaojie',   '6-8',   'ACTIVE',  NULL, 6),
(10,2, '郭子琪', '13800138015', 'wx_ziqi',      '9-11',  'SUSPENDED',  NULL, 6);

-- 跟进记录
INSERT INTO t_crm_follow_up (id, campus_id, lead_id, consultant_id, content, follow_up_time) VALUES
(1, 1, 4, 1, '家长对编程课程感兴趣，已发送试听课邀请', '2026-07-01 10:30:00'),
(2, 1, 7, 1, '家长咨询数学培优班，已安排本周六试听', '2026-07-02 14:00:00'),
(3, 1, 8, 1, '首次电话沟通，家长表示会考虑', '2026-07-03 09:15:00'),
(4, 3, 10, 6, '家长带孩子参观了校区，对英语课程感兴趣', '2026-07-01 16:45:00'),
(5, 2, 6, 6, '转介绍线索，已电话联系安排试听', '2026-07-02 11:00:00');

-- 转介绍
INSERT INTO t_crm_referral (id, campus_id, referrer_student_id, referred_student_id, status) VALUES
(1, 1, 2, 5, 'CONVERTED'),
(2, 1, 1, 8, 'PENDING');

-- ==================== ENR 模块 ====================

-- 课程
INSERT INTO t_enr_course (id, campus_id, name, type, unit_price, total_hours) VALUES
(1, 1, '少儿编程启蒙班',  'FIXED_HOURS', 3600.00, 30),
(2, 1, '少儿编程进阶班',  'FIXED_HOURS', 4800.00, 40),
(3, 1, '小学数学培优班',  'TERM',        2800.00, 20),
(4, 2, '少儿英语启蒙班',  'FIXED_HOURS', 3200.00, 30),
(5, 2, '少儿英语进阶班',  'FIXED_HOURS', 4200.00, 40),
(6, 3, '初中数学强化班',  'TERM',        3600.00, 24),
(7, 3, '初中英语提高班',  'STAGE',       4000.00, 32),
(8, 1, '少儿美术兴趣班',  'FIXED_HOURS', 2400.00, 20),
(9, 2, '硬笔书法基础班',  'FIXED_HOURS', 1800.00, 16),
(10,1, '中考冲刺数学班',  'STAGE',       5600.00, 40);

-- 班级
INSERT INTO t_enr_class (id, campus_id, course_id, name, teacher_id, room, max_capacity, occupied_count, semester_start, semester_end) VALUES
(1,  1, 1, '编程启蒙周六0930班',  1, 'A101', 20, 15, '2026-07-01', '2026-12-31'),
(2,  1, 1, '编程启蒙周日0930班',  1, 'A102', 20, 12, '2026-07-01', '2026-12-31'),
(3,  1, 2, '编程进阶周六1400班',  2, 'A201', 25, 18, '2026-07-01', '2026-12-31'),
(4,  1, 3, '数学培优周六1030班',  3, 'B101', 25, 20, '2026-07-01', '2026-12-31'),
(5,  2, 4, '英语启蒙周日0930班',  4, 'C101', 20, 14, '2026-07-01', '2026-12-31'),
(6,  2, 5, '英语进阶周六1400班',  5, 'C201', 25, 16, '2026-07-01', '2026-12-31'),
(7,  3, 6, '数学强化周六0830班',  6, 'D101', 30, 22, '2026-07-01', '2026-12-31'),
(8,  1, 8, '美术兴趣周六1030班',  7, 'E101', 15, 10, '2026-07-01', '2026-12-31'),
(9,  2, 9, '书法基础周日0930班',  8, 'C102', 15, 8,  '2026-07-01', '2026-12-31'),
(10, 1, 10,'中考冲刺周六1400班',  9, 'B201', 30, 25, '2026-07-01', '2026-12-31');

-- 报名订单
INSERT INTO t_enr_order (id, campus_id, order_no, student_id, class_id, total_amount, discount_amount, paid_amount, status, promotion_code) VALUES
(1,  1, 'ORD20260701001', 1, 1,  3600.00, 200.00, 3400.00, 'PAID',    'NEW2026'),
(2,  1, 'ORD20260701002', 2, 4,  2800.00, 0.00,   2800.00, 'PAID',    NULL),
(3,  2, 'ORD20260702001', 3, 5,  3200.00, 150.00, 3050.00, 'PAID',    'REFERRAL50'),
(4,  2, 'ORD20260702002', 4, 5,  3200.00, 300.00, 2900.00, 'PAID',    'SIBLING300'),
(5,  2, 'ORD20260703001', 5, 6,  4200.00, 0.00,   2000.00, 'PENDING', NULL),
(6,  1, 'ORD20260704001', 6, 1,  3600.00, 0.00,   3600.00, 'PAID',    NULL),
(7,  3, 'ORD20260705001', 7, 7,  3600.00, 0.00,   0.00,    'PENDING', NULL),
(8,  1, 'ORD20260706001', 8, 8,  2400.00, 100.00, 2300.00, 'PAID',    'EARLYBIRD'),
(9,  3, 'ORD20260707001', 9, 7,  3600.00, 0.00,   3600.00, 'PAID',    NULL),
(10, 1, 'ORD20260708001', 1, 10, 5600.00, 500.00, 5100.00, 'PAID',    'UPGRADE500');

-- 支付记录
INSERT INTO t_enr_payment (id, campus_id, order_id, channel, transaction_no, amount, status, paid_at) VALUES
(1,  1, 1,  'WECHAT',       'wx20260701001', 3400.00, 'CONFIRMED', '2026-07-01 10:05:00'),
(2,  1, 2,  'ALIPAY',       'ali20260701002',2800.00, 'CONFIRMED', '2026-07-01 14:30:00'),
(3,  2, 3,  'BANK_TRANSFER','bank20260702001',3050.00, 'CONFIRMED', '2026-07-02 09:15:00'),
(4,  2, 4,  'WECHAT',       'wx20260702002', 2900.00, 'CONFIRMED', '2026-07-02 16:00:00'),
(5,  2, 5,  'ALIPAY',       'ali20260703001',2000.00, 'CONFIRMED', '2026-07-03 11:20:00'),
(6,  1, 6,  'WECHAT',       'wx20260704001', 3600.00, 'CONFIRMED', '2026-07-04 10:00:00'),
(7,  1, 8,  'ALIPAY',       'ali20260706001',2300.00, 'CONFIRMED', '2026-07-06 15:45:00'),
(8,  3, 9,  'BANK_TRANSFER','bank20260707001',3600.00, 'CONFIRMED', '2026-07-07 09:30:00'),
(9,  1, 10, 'WECHAT',       'wx20260708001', 5100.00, 'CONFIRMED', '2026-07-08 11:00:00'),
(10, 1, 1,  'WECHAT',       'wx20260701001-R', 200.00,  'REFUNDED','2026-07-09 10:00:00');

-- ==================== ACA 模块 ====================

-- 排课计划
INSERT INTO t_aca_schedule (id, campus_id, class_id, teacher_id, room_id, weekday, time_start, time_end, semester_start, semester_end) VALUES
(1,  1, 1,  1, 101, 6, '09:30', '11:00', '2026-07-01', '2026-12-31'),
(2,  1, 2,  1, 102, 7, '09:30', '11:00', '2026-07-01', '2026-12-31'),
(3,  1, 3,  2, 201, 6, '14:00', '15:30', '2026-07-01', '2026-12-31'),
(4,  1, 4,  3, 101, 6, '10:30', '12:00', '2026-07-01', '2026-12-31'),
(5,  2, 5,  4, 101, 7, '09:30', '11:00', '2026-07-01', '2026-12-31'),
(6,  2, 6,  5, 201, 6, '14:00', '15:30', '2026-07-01', '2026-12-31'),
(7,  3, 7,  6, 101, 6, '08:30', '10:00', '2026-07-01', '2026-12-31'),
(8,  1, 8,  7, 101, 6, '10:30', '12:00', '2026-07-01', '2026-12-31'),
(9,  2, 9,  8, 102, 7, '09:30', '11:00', '2026-07-01', '2026-12-31'),
(10, 1, 10, 9, 201, 6, '14:00', '16:00', '2026-07-01', '2026-12-31');

-- 课时实例（7月前2周排课）
INSERT INTO t_aca_lesson (id, campus_id, schedule_id, lesson_date, time_start, time_end, status) VALUES
-- 编程启蒙周六0930班（schedule_id=1）
(1,  1, 1, '2026-07-04', '09:30', '11:00', 'COMPLETED'),
(2,  1, 1, '2026-07-11', '09:30', '11:00', 'COMPLETED'),
(3,  1, 1, '2026-07-18', '09:30', '11:00', 'SCHEDULED'),
(4,  1, 1, '2026-07-25', '09:30', '11:00', 'SCHEDULED'),
-- 编程启蒙周日0930班（schedule_id=2）
(5,  1, 2, '2026-07-05', '09:30', '11:00', 'COMPLETED'),
(6,  1, 2, '2026-07-12', '09:30', '11:00', 'COMPLETED'),
(7,  1, 2, '2026-07-19', '09:30', '11:00', 'SCHEDULED'),
-- 编程进阶周六1400班（schedule_id=3）
(8,  1, 3, '2026-07-04', '14:00', '15:30', 'COMPLETED'),
(9,  1, 3, '2026-07-11', '14:00', '15:30', 'COMPLETED'),
(10, 1, 3, '2026-07-18', '14:00', '15:30', 'SCHEDULED'),
-- 数学培优周六1030班（schedule_id=4）
(11, 1, 4, '2026-07-04', '10:30', '12:00', 'COMPLETED'),
(12, 1, 4, '2026-07-11', '10:30', '12:00', 'COMPLETED'),
(13, 1, 4, '2026-07-18', '10:30', '12:00', 'SCHEDULED'),
-- 英语启蒙周日0930班（schedule_id=5）
(14, 2, 5, '2026-07-05', '09:30', '11:00', 'COMPLETED'),
(15, 2, 5, '2026-07-12', '09:30', '11:00', 'COMPLETED'),
(16, 2, 5, '2026-07-19', '09:30', '11:00', 'SCHEDULED'),
-- 英语进阶周六1400班（schedule_id=6）
(17, 2, 6, '2026-07-04', '14:00', '15:30', 'COMPLETED'),
(18, 2, 6, '2026-07-11', '14:00', '15:30', 'COMPLETED'),
-- 数学强化周六0830班（schedule_id=7）
(19, 3, 7, '2026-07-04', '08:30', '10:00', 'COMPLETED'),
(20, 3, 7, '2026-07-11', '08:30', '10:00', 'COMPLETED'),
-- 美术兴趣周六1030班（schedule_id=8）
(21, 1, 8, '2026-07-04', '10:30', '12:00', 'COMPLETED'),
(22, 1, 8, '2026-07-11', '10:30', '12:00', 'COMPLETED'),
-- 书法基础周日0930班（schedule_id=9）
(23, 2, 9, '2026-07-05', '09:30', '11:00', 'COMPLETED'),
(24, 2, 9, '2026-07-12', '09:30', '11:00', 'COMPLETED'),
-- 中考冲刺周六1400班（schedule_id=10）
(25, 1, 10, '2026-07-04', '14:00', '16:00', 'COMPLETED'),
(26, 1, 10, '2026-07-11', '14:00', '16:00', 'COMPLETED'),
(27, 1, 10, '2026-07-18', '14:00', '16:00', 'SCHEDULED');

-- 考勤记录
INSERT INTO t_aca_attendance (id, campus_id, student_id, lesson_id, status, method, hour_type, check_in_time) VALUES
-- 编程启蒙周六0930班（学生1,6 在班级1）
(1,  1, 1, 1, 'PRESENT', 'QR_SCAN', 'NORMAL', '2026-07-04 09:35:00'),
(2,  1, 6, 1, 'PRESENT', 'QR_SCAN', 'NORMAL', '2026-07-04 09:40:00'),
(3,  1, 1, 2, 'LATE',    'QR_SCAN', 'NORMAL', '2026-07-11 09:50:00'),
(4,  1, 6, 2, 'PRESENT', 'QR_SCAN', 'NORMAL', '2026-07-11 09:30:00'),
-- 数学培优周六1030班（学生2 在班级4）
(5,  1, 2, 11, 'PRESENT', 'QR_SCAN', 'NORMAL', '2026-07-04 10:35:00'),
(6,  1, 2, 12, 'PRESENT', 'QR_SCAN', 'NORMAL', '2026-07-11 10:32:00'),
-- 英语启蒙周日0930班（学生3,4 在班级5）
(7,  2, 3, 14, 'PRESENT', 'MANUAL',  'NORMAL', '2026-07-05 09:28:00'),
(8,  2, 4, 14, 'ABSENT',  NULL,      'NORMAL', NULL),
(9,  2, 3, 15, 'PRESENT', 'QR_SCAN', 'NORMAL', '2026-07-12 09:33:00'),
(10, 2, 4, 15, 'PRESENT', 'QR_SCAN', 'NORMAL', '2026-07-12 09:40:00');

-- 调课申请
INSERT INTO t_aca_reschedule (id, campus_id, schedule_id, new_date, new_time_start, new_time_end, reason, status, deadline) VALUES
(1, 1, 1, '2026-07-25', '09:30', '11:00', '原教室需要维修，申请调换教室', 'PENDING', '2026-07-20 18:00:00'),
(2, 2, 5, '2026-07-26', '09:30', '11:00', '教师因参加培训需调课', 'APPROVED', '2026-07-18 18:00:00');

-- 请假记录
INSERT INTO t_aca_leave (id, campus_id, student_id, lesson_id, reason, status) VALUES
(1, 1, 6, NULL, '家庭旅游，申请下周课程请假一次', 'APPROVED'),
(2, 2, 4, 14, '感冒发烧，无法参加周日的课程', 'APPROVED'),
(3, 1, 1, NULL, '学校期末考试冲突', 'PENDING');

-- ==================== FIN 模块 ====================

-- 收费台帐
INSERT INTO t_fin_ledger (id, campus_id, order_id, entry_type, amount, balance_after, summary) VALUES
(1,  1, 1,  'PAYMENT',   3400.00, 3400.00, '编程启蒙班报名缴费'),
(2,  1, 2,  'PAYMENT',   2800.00, 2800.00, '数学培优班报名缴费'),
(3,  2, 3,  'PAYMENT',   3050.00, 3050.00, '英语启蒙班报名缴费'),
(4,  2, 4,  'PAYMENT',   2900.00, 2900.00, '英语启蒙班报名缴费'),
(5,  2, 5,  'PAYMENT',   2000.00, 2000.00, '英语进阶班报名缴费（部分）'),
(6,  1, 6,  'PAYMENT',   3600.00, 3600.00, '编程启蒙班报名缴费'),
(7,  1, 8,  'PAYMENT',   2300.00, 2300.00, '美术兴趣班报名缴费'),
(8,  3, 9,  'PAYMENT',   3600.00, 3600.00, '数学强化班报名缴费'),
(9,  1, 10, 'PAYMENT',   5100.00, 5100.00, '中考冲刺班报名缴费'),
(10, 1, 1,  'REFUND',    -200.00, 3200.00, '优惠差额退款');

-- 退费申请
INSERT INTO t_fin_refund (id, campus_id, order_id, student_id, request_amount, calculated_amount, approved_amount, reason, status) VALUES
(1, 1, 1, 1, 200.00, 200.00, 200.00, '下单时多收优惠金额，申请退回', 'APPROVED'),
(2, 1, 6, 6, 1800.00, 1500.00, NULL, '上了2次课不满意，申请退剩余课时费', 'APPLIED');

-- ==================== CR-EDU-004 新增表 ====================

-- 学员课时账户
INSERT INTO t_stu_hours_account (id, campus_id, student_id, course_id, total_hours, consumed_hours, gift_hours, status) VALUES
(1,  1, 1, 1, 30.0, 6.0, 2.0, 'ACTIVE'),    -- 编程启蒙，已上2次课(4h) + 2次记录(另行2h)
(2,  1, 2, 3, 20.0, 4.0, 0.0, 'ACTIVE'),    -- 数学培优，已上2次课
(3,  2, 3, 4, 30.0, 4.0, 1.0, 'ACTIVE'),    -- 英语启蒙，已上2次课
(4,  2, 4, 4, 30.0, 3.0, 1.0, 'ACTIVE'),    -- 英语启蒙，1次缺席不算消耗? 按实际到课
(5,  2, 5, 5, 40.0, 4.0, 0.0, 'ACTIVE'),    -- 英语进阶
(6,  1, 6, 1, 30.0, 4.0, 0.0, 'ACTIVE'),    -- 编程启蒙
(7,  3, 7, 6, 24.0, 4.0, 0.0, 'ACTIVE'),    -- 数学强化
(8,  1, 8, 8, 20.0, 4.0, 0.0, 'ACTIVE'),    -- 美术兴趣
(9,  3, 9, 6, 24.0, 4.0, 0.0, 'ACTIVE'),    -- 数学强化
(10, 1, 1, 10, 40.0, 6.0, 0.0, 'ACTIVE');   -- 中考冲刺

-- 课时预警续费提醒 (剩余≤5 WARNING, ≤2 URGENT)
INSERT INTO t_stu_renewal_alert (id, campus_id, student_id, course_id, remaining_hours, alert_level, notified_consultant, notified_parent) VALUES
(1, 1, 1, 1, 4.5, 'WARNING', 1, 0),   -- 剩余课时已不足5节
(2, 2, 4, 4, 1.5, 'URGENT',  1, 1),   -- 剩余课时不足2节，已通知
(3, 1, 6, 1, 3.0, 'WARNING', 0, 0),   -- 还差1节课时到2节紧急线
(4, 2, 5, 5, 5.0, 'WARNING', 0, 0);   -- 刚好5节，刚到预警线
