-- =====================================================================
-- 演示种子数据（课程演示环境专用，部署到公网前必须修改密码）
-- 演示账号：admin / 123456，coach001 / 123456，member001 / 123456
-- 密码哈希为 BCrypt(123456)，与 Spring Security BCryptPasswordEncoder 兼容
-- =====================================================================
USE fitclub;

-- 角色
INSERT INTO sys_role (role_id, role_code, role_name, description) VALUES
  (1, 'ADMIN',  '管理员', '俱乐部运营与全局管理'),
  (2, 'MEMBER', '会员',   '会员自助服务'),
  (3, 'COACH',  '教练',   '教练工作台与学员管理');

-- 系统用户（统一密码 123456）
INSERT INTO sys_user (user_id, username, password, real_name, phone, status) VALUES
  (1, 'admin',      '$2b$10$gI8mmCNECFVOYKdW8l1bUuohaiguhFJO67a.w2NvUFWHnASUj5J4S', '系统管理员', '13800000000', 1),
  (2, 'coach001',   '$2b$10$gI8mmCNECFVOYKdW8l1bUuohaiguhFJO67a.w2NvUFWHnASUj5J4S', '王强',     '13800000101', 1),
  (3, 'coach002',   '$2b$10$gI8mmCNECFVOYKdW8l1bUuohaiguhFJO67a.w2NvUFWHnASUj5J4S', '李娜',     '13800000102', 1),
  (4, 'coach003',   '$2b$10$gI8mmCNECFVOYKdW8l1bUuohaiguhFJO67a.w2NvUFWHnASUj5J4S', '张伟',     '13800000103', 1),
  (10, 'member001', '$2b$10$gI8mmCNECFVOYKdW8l1bUuohaiguhFJO67a.w2NvUFWHnASUj5J4S', '陈晓明',   '13800000001', 1),
  (11, 'member002', '$2b$10$gI8mmCNECFVOYKdW8l1bUuohaiguhFJO67a.w2NvUFWHnASUj5J4S', '刘婷',     '13800000002', 1),
  (12, 'member003', '$2b$10$gI8mmCNECFVOYKdW8l1bUuohaiguhFJO67a.w2NvUFWHnASUj5J4S', '赵磊',     '13800000003', 1),
  (13, 'member004', '$2b$10$gI8mmCNECFVOYKdW8l1bUuohaiguhFJO67a.w2NvUFWHnASUj5J4S', '孙悦',     '13800000004', 1),
  (14, 'member005', '$2b$10$gI8mmCNECFVOYKdW8l1bUuohaiguhFJO67a.w2NvUFWHnASUj5J4S', '周杰',     '13800000005', 1),
  (15, 'member006', '$2b$10$gI8mmCNECFVOYKdW8l1bUuohaiguhFJO67a.w2NvUFWHnASUj5J4S', '吴芳',     '13800000006', 1);

INSERT INTO sys_user_role (user_id, role_id) VALUES
  (1,1), (2,3), (3,3), (4,3), (10,2), (11,2), (12,2), (13,2), (14,2), (15,2);

-- 场地
INSERT INTO venue (venue_id, venue_name, venue_type, location, capacity, status) VALUES
  (1, '团课室 A', 'CLASSROOM', '一层东侧', 24, 1),
  (2, '团课室 B', 'CLASSROOM', '一层西侧', 20, 1),
  (3, '自由器械区', 'GYM', '二层大厅', 60, 1),
  (4, '私教区', 'STUDIO', '二层北侧', 12, 1),
  (5, '瑜伽室', 'STUDIO', '三层', 18, 1);

-- 教练（coach_id 1..3 对应 user_id 2..4）
INSERT INTO coach (coach_id, user_id, coach_no, name, gender, phone, specialty, hire_date, status) VALUES
  (1, 2, 'C2026001', '王强', 'M', '13800000101', '力量训练、体态评估', '2023-03-01', 'ACTIVE'),
  (2, 3, 'C2026002', '李娜', 'F', '13800000102', '瑜伽、普拉提',       '2023-07-15', 'ACTIVE'),
  (3, 4, 'C2026003', '张伟', 'M', '13800000103', '动感单车、减脂计划', '2024-01-10', 'ACTIVE');

-- 会员（member_id 1..6 对应 user_id 10..15）
INSERT INTO member (member_id, user_id, member_no, name, gender, phone, birth_date, coach_id, join_date, status) VALUES
  (1, 10, 'M20260001', '陈晓明', 'M', '13800000001', '1995-06-12', 1, '2026-01-05', 'ACTIVE'),
  (2, 11, 'M20260002', '刘婷',   'F', '13800000002', '1998-09-20', 2, '2026-02-11', 'ACTIVE'),
  (3, 12, 'M20260003', '赵磊',   'M', '13800000003', '1992-11-03', 1, '2026-03-18', 'ACTIVE'),
  (4, 13, 'M20260004', '孙悦',   'F', '13800000004', '1999-04-25', 3, '2026-05-02', 'ACTIVE'),
  (5, 14, 'M20260005', '周杰',   'M', '13800000005', '1990-08-17', 2, '2026-06-20', 'ACTIVE'),
  (6, 15, 'M20260006', '吴芳',   'F', '13800000006', '1997-12-08', 3, '2026-08-09', 'ACTIVE');

-- 会员卡类型
INSERT INTO member_card_type (type_id, type_name, card_type, duration_days, total_times, price, status, description) VALUES
  (1, '月卡',     'PERIOD', 30,   NULL, 299.00, 1, '30 天不限次'),
  (2, '季卡',     'PERIOD', 90,   NULL, 799.00, 1, '90 天不限次'),
  (3, '30 次卡',  'TIMES',  NULL, 30,   399.00, 1, '有效期 365 天，共 30 次'),
  (4, '私教 10 次卡', 'TIMES', NULL, 10, 1680.00, 1, '有效期 365 天，共 10 次');

-- 健身项目
INSERT INTO fitness_item (item_id, item_name, category, difficulty, duration_min, capacity, venue_id, price, status) VALUES
  (1, '瑜伽基础',   'YOGA',      'BEGINNER',     60, 18, 5, 0.00, 1),
  (2, '动感单车',   'SPINNING',  'INTERMEDIATE', 45, 20, 1, 0.00, 1),
  (3, '力量训练营', 'STRENGTH',  'ADVANCED',     60, 12, 3, 0.00, 1),
  (4, '普拉提核心', 'PILATES',   'BEGINNER',     50, 16, 2, 0.00, 1),
  (5, '拳击有氧',   'BOXING',    'INTERMEDIATE', 45, 16, 1, 0.00, 1),
  (6, '综合体能',   'OTHER',     'INTERMEDIATE', 60, 20, 3, 0.00, 1);

-- 健身器械
INSERT INTO equipment (equipment_id, equipment_name, model, venue_id, quantity, status, purchase_date) VALUES
  (1, '跑步机',   'Technogym Excite', 3, 12, 1, '2024-02-10'),
  (2, '哑铃架',   'Life Fitness',     3,  4, 1, '2024-02-10'),
  (3, '卧推架',   'Hammer Strength',  3,  3, 1, '2024-05-20'),
  (4, '动感单车', 'Peloton',          1, 20, 1, '2024-06-01'),
  (5, '瑜伽垫',   'Manduka',          5, 25, 1, '2024-06-01'),
  (6, '划船机',   'Concept2',         3,  6, 1, '2025-01-15');

-- 缴费订单（含 PAID / UNPAID）
INSERT INTO payment_order (order_id, order_no, member_id, card_type_id, amount, pay_status, pay_channel, idempotency_key, paid_time, create_by) VALUES
  (1, 'PAY202607010001', 1, 2, 799.00, 'PAID',   'MOCK_WECHAT', 'demo-key-001', '2026-07-01 10:12:00', 1),
  (2, 'PAY202608010002', 2, 1, 299.00, 'PAID',   'MOCK_ALIPAY', 'demo-key-002', '2026-08-01 09:30:00', 1),
  (3, 'PAY202609010003', 3, 3, 399.00, 'PAID',   'MOCK_WECHAT', 'demo-key-003', '2026-09-01 14:05:00', 1),
  (4, 'PAY202610010004', 4, 1, 299.00, 'PAID',   'MOCK_ALIPAY', 'demo-key-004', '2026-10-01 11:20:00', 1),
  (5, 'PAY202611010005', 5, 2, 799.00, 'PAID',   'MOCK_WECHAT', 'demo-key-005', '2026-11-01 16:40:00', 1),
  (6, 'PAY202612010006', 6, 3, 399.00, 'PAID',   'MOCK_ALIPAY', 'demo-key-006', '2026-12-01 10:00:00', 1),
  (7, 'PAY202612200007', 1, 4, 1680.00, 'UNPAID', NULL,          'demo-key-007', NULL, 1);

-- 支付流水
INSERT INTO payment_flow (flow_id, order_id, trade_no, amount, pay_channel, status, pay_time) VALUES
  (1, 1, 'TRD202607010001', 799.00, 'MOCK_WECHAT', 'SUCCESS', '2026-07-01 10:12:01'),
  (2, 2, 'TRD202608010002', 299.00, 'MOCK_ALIPAY', 'SUCCESS', '2026-08-01 09:30:01'),
  (3, 3, 'TRD202609010003', 399.00, 'MOCK_WECHAT', 'SUCCESS', '2026-09-01 14:05:01'),
  (4, 4, 'TRD202610010004', 299.00, 'MOCK_ALIPAY', 'SUCCESS', '2026-10-01 11:20:01'),
  (5, 5, 'TRD202611010005', 799.00, 'MOCK_WECHAT', 'SUCCESS', '2026-11-01 16:40:01'),
  (6, 6, 'TRD202612010006', 399.00, 'MOCK_ALIPAY', 'SUCCESS', '2026-12-01 10:00:01');

-- 会员卡（期限卡与次卡）
INSERT INTO member_card (card_id, card_no, member_id, type_id, order_id, start_date, end_date, remain_times, status) VALUES
  (1, 'MC202607010001', 1, 2, 1, '2026-12-01', '2027-06-01', NULL, 'ACTIVE'),
  (2, 'MC202608010002', 2, 1, 2, '2026-12-01', '2027-01-01', NULL, 'ACTIVE'),
  (3, 'MC202609010003', 3, 3, 3, '2026-09-01', '2027-09-01', 28,   'ACTIVE'),
  (4, 'MC202610010004', 4, 1, 4, '2026-10-01', '2026-10-30', NULL, 'EXPIRED'),
  (5, 'MC202611010005', 5, 2, 5, '2026-11-01', '2027-01-29', NULL, 'ACTIVE'),
  (6, 'MC202612010006', 6, 3, 6, '2026-12-01', '2027-12-01', 30,   'ACTIVE');

-- 预约记录（覆盖近 6 个月，含 BOOKED / COMPLETED / CANCELLED / NO_SHOW）
INSERT INTO booking (booking_id, booking_no, member_id, booking_type, item_id, coach_id, booking_date, start_time, end_time, status, cancel_reason, cancel_time) VALUES
  (1,  'BK202607050001', 1, 'COACH', NULL, 1, '2026-07-05', '10:00:00', '11:00:00', 'COMPLETED', NULL, NULL),
  (2,  'BK202607120002', 1, 'ITEM',  2,    NULL, '2026-07-12', '18:00:00', '18:45:00', 'COMPLETED', NULL, NULL),
  (3,  'BK202608060003', 2, 'ITEM',  1,    NULL, '2026-08-06', '09:00:00', '10:00:00', 'COMPLETED', NULL, NULL),
  (4,  'BK202608150004', 2, 'COACH', NULL, 2, '2026-08-15', '14:00:00', '15:00:00', 'COMPLETED', NULL, NULL),
  (5,  'BK202609080005', 3, 'ITEM',  3,    NULL, '2026-09-08', '19:00:00', '20:00:00', 'COMPLETED', NULL, NULL),
  (6,  'BK202609180006', 3, 'COACH', NULL, 1, '2026-09-18', '10:00:00', '11:00:00', 'NO_SHOW',   NULL, NULL),
  (7,  'BK202610100007', 4, 'ITEM',  4,    NULL, '2026-10-10', '15:00:00', '15:50:00', 'COMPLETED', NULL, NULL),
  (8,  'BK202610220008', 4, 'ITEM',  5,    NULL, '2026-10-22', '18:00:00', '18:45:00', 'CANCELLED', '临时出差', '2026-10-20 09:00:00'),
  (9,  'BK202611050009', 5, 'COACH', NULL, 2, '2026-11-05', '11:00:00', '12:00:00', 'COMPLETED', NULL, NULL),
  (10, 'BK202611190010', 5, 'ITEM',  6,    NULL, '2026-11-19', '17:00:00', '18:00:00', 'COMPLETED', NULL, NULL),
  (11, 'BK202612050011', 6, 'ITEM',  1,    NULL, '2026-12-05', '09:00:00', '10:00:00', 'COMPLETED', NULL, NULL),
  (12, 'BK202612120012', 6, 'COACH', NULL, 3, '2026-12-12', '16:00:00', '17:00:00', 'COMPLETED', NULL, NULL),
  (13, 'BK202612280013', 1, 'COACH', NULL, 1, '2026-12-28', '10:00:00', '11:00:00', 'BOOKED',    NULL, NULL),
  (14, 'BK202612290014', 2, 'ITEM',  1,    NULL, '2026-12-29', '09:00:00', '10:00:00', 'BOOKED',    NULL, NULL),
  (15, 'BK202612290015', 3, 'ITEM',  2,    NULL, '2026-12-29', '18:00:00', '18:45:00', 'BOOKED',    NULL, NULL),
  (16, 'BK202612300016', 4, 'COACH', NULL, 3, '2026-12-30', '14:00:00', '15:00:00', 'BOOKED',    NULL, NULL);

-- 打卡记录（按项目分类强度系数估算消耗）
INSERT INTO checkin_record (checkin_id, member_id, booking_id, equipment_id, checkin_type, checkin_time, duration_min, calories) VALUES
  (1,  1, 1,  NULL, 'BOOKING', '2026-07-05 10:02:00', 60, 420),
  (2,  1, 2,  4,    'BOOKING', '2026-07-12 18:01:00', 45, 360),
  (3,  2, 3,  5,    'BOOKING', '2026-08-06 09:03:00', 60, 240),
  (4,  2, 4,  NULL, 'BOOKING', '2026-08-15 13:58:00', 60, 420),
  (5,  3, 5,  2,    'BOOKING', '2026-09-08 18:59:00', 60, 420),
  (6,  4, 7,  5,    'BOOKING', '2026-10-10 14:57:00', 50, 200),
  (7,  5, 9,  NULL, 'BOOKING', '2026-11-05 10:59:00', 60, 420),
  (8,  5, 10, 1,    'BOOKING', '2026-11-19 16:58:00', 60, 360),
  (9,  6, 11, 5,    'BOOKING', '2026-12-05 08:59:00', 60, 240),
  (10, 6, 12, NULL, 'BOOKING', '2026-12-12 15:59:00', 60, 420),
  (11, 1, NULL, 1,  'WALK_IN', '2026-12-20 08:30:00', 40, 280);

-- 财务支出（近 6 个月收支趋势）
INSERT INTO finance_expense (expense_id, expense_type, amount, expense_date, remark, create_by) VALUES
  (1, 'RENT',        12000.00, '2026-07-01', '七月房租', 1),
  (2, 'MAINTENANCE',  1800.00, '2026-07-18', '器械保养', 1),
  (3, 'COACH_FEE',    5200.00, '2026-07-31', '教练课时费', 1),
  (4, 'RENT',        12000.00, '2026-08-01', '八月房租', 1),
  (5, 'COACH_FEE',    5600.00, '2026-08-31', '教练课时费', 1),
  (6, 'RENT',        12000.00, '2026-09-01', '九月房租', 1),
  (7, 'MAINTENANCE',  2400.00, '2026-09-20', '器械检修', 1),
  (8, 'COACH_FEE',    6100.00, '2026-09-30', '教练课时费', 1),
  (9, 'RENT',        12000.00, '2026-10-01', '十月房租', 1),
  (10,'COACH_FEE',    6400.00, '2026-10-31', '教练课时费', 1),
  (11,'RENT',        12000.00, '2026-11-01', '十一月房租', 1),
  (12,'MAINTENANCE',  1500.00, '2026-11-15', '空调维护', 1),
  (13,'COACH_FEE',    6800.00, '2026-11-30', '教练课时费', 1),
  (14,'RENT',        12000.00, '2026-12-01', '十二月房租', 1),
  (15,'COACH_FEE',    7200.00, '2026-12-20', '教练课时费', 1);

-- 操作日志示例
INSERT INTO sys_operation_log (user_id, username, module, operation, request_uri, http_method, ip, status, cost_ms) VALUES
  (1, 'admin', 'AUTH', '登录', '/api/auth/login', 'POST', '127.0.0.1', 200, 68);
