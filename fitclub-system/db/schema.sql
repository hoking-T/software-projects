-- =====================================================================
-- 数据驱动的智能健身俱乐部管理系统 - 数据库结构
-- MySQL 8.0.37 / InnoDB / utf8mb4 / utf8mb4_0900_ai_ci
-- 对应《设计规格说明书》3.2 表清单、3.3 字段详表、3.4 视图设计
-- 16 张业务与系统表 + 4 个只读统计视图；不设存储过程与触发器
-- =====================================================================
CREATE DATABASE IF NOT EXISTS fitclub
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;
USE fitclub;

SET FOREIGN_KEY_CHECKS = 0;
DROP VIEW IF EXISTS v_coach_student;
DROP VIEW IF EXISTS v_monthly_finance;
DROP VIEW IF EXISTS v_hot_item_rank;
DROP VIEW IF EXISTS v_member_attendance;
DROP TABLE IF EXISTS sys_operation_log;
DROP TABLE IF EXISTS finance_expense;
DROP TABLE IF EXISTS checkin_record;
DROP TABLE IF EXISTS booking;
DROP TABLE IF EXISTS equipment;
DROP TABLE IF EXISTS fitness_item;
DROP TABLE IF EXISTS payment_flow;
DROP TABLE IF EXISTS member_card;
DROP TABLE IF EXISTS payment_order;
DROP TABLE IF EXISTS member_card_type;
DROP TABLE IF EXISTS member;
DROP TABLE IF EXISTS coach;
DROP TABLE IF EXISTS venue;
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_user;
SET FOREIGN_KEY_CHECKS = 1;

-- (1) 系统用户表
CREATE TABLE sys_user (
  user_id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  username        VARCHAR(32)  NOT NULL COMMENT '登录账号',
  password        VARCHAR(100) NOT NULL COMMENT 'BCrypt 加盐哈希，不保存明文',
  real_name       VARCHAR(32)  NOT NULL COMMENT '真实姓名',
  phone           VARCHAR(20)  DEFAULT NULL COMMENT '联系方式',
  status          TINYINT      NOT NULL DEFAULT 1 COMMENT '1 启用，0 停用',
  last_login_time DATETIME     DEFAULT NULL COMMENT '最后登录时间',
  create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id),
  UNIQUE KEY uk_username (username),
  CONSTRAINT ck_sys_user_status CHECK (status IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- (2) 角色表
CREATE TABLE sys_role (
  role_id      BIGINT      NOT NULL AUTO_INCREMENT,
  role_code    VARCHAR(32) NOT NULL COMMENT 'ADMIN / MEMBER / COACH',
  role_name    VARCHAR(32) NOT NULL,
  description  VARCHAR(128) DEFAULT NULL,
  create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (role_id),
  UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- (3) 用户角色关联表
CREATE TABLE sys_user_role (
  user_id     BIGINT   NOT NULL,
  role_id     BIGINT   NOT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, role_id),
  CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES sys_user (user_id),
  CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES sys_role (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- (12) 健身场地表（先于项目/器械/教练外键）
CREATE TABLE venue (
  venue_id    BIGINT      NOT NULL AUTO_INCREMENT,
  venue_name  VARCHAR(64) NOT NULL,
  venue_type  VARCHAR(16) NOT NULL COMMENT 'CLASSROOM / GYM / STUDIO',
  location    VARCHAR(100) DEFAULT NULL,
  capacity    INT         NOT NULL COMMENT '容纳人数',
  status      TINYINT     NOT NULL DEFAULT 1 COMMENT '1 开放，0 停用',
  create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (venue_id),
  CONSTRAINT ck_venue_type CHECK (venue_type IN ('CLASSROOM','GYM','STUDIO')),
  CONSTRAINT ck_venue_capacity CHECK (capacity > 0),
  CONSTRAINT ck_venue_status CHECK (status IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健身场地表';

-- (5) 教练表
CREATE TABLE coach (
  coach_id    BIGINT       NOT NULL AUTO_INCREMENT,
  user_id     BIGINT       NOT NULL,
  coach_no    VARCHAR(20)  NOT NULL COMMENT '如 C2026001',
  name        VARCHAR(32)  NOT NULL,
  gender      CHAR(1)      NOT NULL COMMENT 'M / F',
  phone       VARCHAR(20)  DEFAULT NULL,
  specialty   VARCHAR(100) DEFAULT NULL,
  bio         VARCHAR(500) DEFAULT NULL,
  hire_date   DATE         NOT NULL,
  status      VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE / INACTIVE',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (coach_id),
  UNIQUE KEY uk_coach_user (user_id),
  UNIQUE KEY uk_coach_no (coach_no),
  CONSTRAINT fk_coach_user FOREIGN KEY (user_id) REFERENCES sys_user (user_id),
  CONSTRAINT ck_coach_gender CHECK (gender IN ('M','F')),
  CONSTRAINT ck_coach_status CHECK (status IN ('ACTIVE','INACTIVE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教练表';

-- (4) 会员表
CREATE TABLE member (
  member_id   BIGINT       NOT NULL AUTO_INCREMENT,
  user_id     BIGINT       NOT NULL,
  member_no   VARCHAR(20)  NOT NULL COMMENT '如 M20260001',
  name        VARCHAR(32)  NOT NULL,
  gender      CHAR(1)      NOT NULL COMMENT 'M / F',
  phone       VARCHAR(20)  NOT NULL,
  birth_date  DATE         DEFAULT NULL,
  coach_id    BIGINT       DEFAULT NULL COMMENT '专属教练',
  join_date   DATE         NOT NULL,
  status      VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE / DISABLED',
  remark      VARCHAR(200) DEFAULT NULL,
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (member_id),
  UNIQUE KEY uk_member_user (user_id),
  UNIQUE KEY uk_member_no (member_no),
  UNIQUE KEY uk_member_phone (phone),
  KEY idx_member_coach (coach_id),
  CONSTRAINT fk_member_user FOREIGN KEY (user_id) REFERENCES sys_user (user_id),
  CONSTRAINT fk_member_coach FOREIGN KEY (coach_id) REFERENCES coach (coach_id),
  CONSTRAINT ck_member_gender CHECK (gender IN ('M','F')),
  CONSTRAINT ck_member_status CHECK (status IN ('ACTIVE','DISABLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员表';

-- (6) 会员卡类型表
CREATE TABLE member_card_type (
  type_id        BIGINT       NOT NULL AUTO_INCREMENT,
  type_name      VARCHAR(50)  NOT NULL,
  card_type      VARCHAR(16)  NOT NULL COMMENT 'PERIOD / TIMES',
  duration_days  INT          DEFAULT NULL,
  total_times    INT          DEFAULT NULL,
  price          DECIMAL(10,2) NOT NULL,
  status         TINYINT      NOT NULL DEFAULT 1,
  description    VARCHAR(200) DEFAULT NULL,
  create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (type_id),
  UNIQUE KEY uk_type_name (type_name),
  CONSTRAINT ck_card_type CHECK (card_type IN ('PERIOD','TIMES')),
  CONSTRAINT ck_duration_days CHECK (duration_days IS NULL OR duration_days > 0),
  CONSTRAINT ck_total_times CHECK (total_times IS NULL OR total_times > 0),
  CONSTRAINT ck_type_price CHECK (price >= 0),
  CONSTRAINT ck_type_status CHECK (status IN (0, 1)),
  CONSTRAINT ck_type_rule CHECK ((card_type='PERIOD' AND duration_days IS NOT NULL) OR (card_type='TIMES' AND total_times IS NOT NULL))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员卡类型表';

-- (8) 缴费订单表
CREATE TABLE payment_order (
  order_id         BIGINT       NOT NULL AUTO_INCREMENT,
  order_no         VARCHAR(32)  NOT NULL,
  member_id        BIGINT       NOT NULL,
  card_type_id     BIGINT       NOT NULL,
  amount           DECIMAL(10,2) NOT NULL COMMENT '下单时由卡类型价格快照',
  pay_status       VARCHAR(16)  NOT NULL DEFAULT 'UNPAID' COMMENT 'UNPAID/PAYING/PAID/FAILED/CANCELLED',
  pay_channel      VARCHAR(16)  DEFAULT NULL COMMENT 'MOCK_WECHAT/MOCK_ALIPAY/CASH',
  idempotency_key  VARCHAR(64)  DEFAULT NULL,
  paid_time        DATETIME     DEFAULT NULL,
  create_by        BIGINT       DEFAULT NULL,
  create_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (order_id),
  UNIQUE KEY uk_order_no (order_no),
  UNIQUE KEY uk_idempotency (idempotency_key),
  KEY idx_order_member_status (member_id, pay_status),
  CONSTRAINT fk_order_member FOREIGN KEY (member_id) REFERENCES member (member_id),
  CONSTRAINT fk_order_type FOREIGN KEY (card_type_id) REFERENCES member_card_type (type_id),
  CONSTRAINT fk_order_creator FOREIGN KEY (create_by) REFERENCES sys_user (user_id),
  CONSTRAINT ck_order_amount CHECK (amount >= 0),
  CONSTRAINT ck_order_status CHECK (pay_status IN ('UNPAID','PAYING','PAID','FAILED','CANCELLED')),
  CONSTRAINT ck_order_channel CHECK (pay_channel IS NULL OR pay_channel IN ('MOCK_WECHAT','MOCK_ALIPAY','CASH'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='缴费订单表';

-- (7) 会员卡表
CREATE TABLE member_card (
  card_id       BIGINT       NOT NULL AUTO_INCREMENT,
  card_no       VARCHAR(24)  NOT NULL,
  member_id     BIGINT       NOT NULL,
  type_id       BIGINT       NOT NULL,
  order_id      BIGINT       DEFAULT NULL COMMENT '在线缴费自动开卡时关联；线下开卡为 NULL',
  start_date    DATE         NOT NULL,
  end_date      DATE         NOT NULL,
  remain_times  INT          DEFAULT NULL,
  status        VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE/FROZEN/EXPIRED/EXHAUSTED',
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (card_id),
  UNIQUE KEY uk_card_no (card_no),
  UNIQUE KEY uk_card_order (order_id),
  KEY idx_card_member (member_id, status, end_date),
  CONSTRAINT fk_card_member FOREIGN KEY (member_id) REFERENCES member (member_id),
  CONSTRAINT fk_card_type FOREIGN KEY (type_id) REFERENCES member_card_type (type_id),
  CONSTRAINT fk_card_order FOREIGN KEY (order_id) REFERENCES payment_order (order_id),
  CONSTRAINT ck_card_date CHECK (end_date >= start_date),
  CONSTRAINT ck_card_remain CHECK (remain_times IS NULL OR remain_times >= 0),
  CONSTRAINT ck_card_status CHECK (status IN ('ACTIVE','FROZEN','EXPIRED','EXHAUSTED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员卡表';

-- (9) 支付流水表
CREATE TABLE payment_flow (
  flow_id     BIGINT       NOT NULL AUTO_INCREMENT,
  order_id    BIGINT       NOT NULL,
  trade_no    VARCHAR(64)  NOT NULL,
  amount      DECIMAL(10,2) NOT NULL,
  pay_channel VARCHAR(16)  NOT NULL,
  status      VARCHAR(16)  NOT NULL DEFAULT 'SUCCESS',
  pay_time    DATETIME     NOT NULL,
  remark      VARCHAR(200) DEFAULT NULL,
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (flow_id),
  UNIQUE KEY uk_flow_order (order_id),
  UNIQUE KEY uk_trade_no (trade_no),
  CONSTRAINT fk_flow_order FOREIGN KEY (order_id) REFERENCES payment_order (order_id),
  CONSTRAINT ck_flow_amount CHECK (amount >= 0),
  CONSTRAINT ck_flow_channel CHECK (pay_channel IN ('MOCK_WECHAT','MOCK_ALIPAY','CASH')),
  CONSTRAINT ck_flow_status CHECK (status IN ('SUCCESS','FAILED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付流水表';

-- (10) 健身项目表
CREATE TABLE fitness_item (
  item_id       BIGINT       NOT NULL AUTO_INCREMENT,
  item_name     VARCHAR(64)  NOT NULL,
  category      VARCHAR(32)  NOT NULL COMMENT 'YOGA/STRENGTH/SPINNING/BOXING/PILATES/OTHER',
  difficulty    VARCHAR(12)  NOT NULL DEFAULT 'BEGINNER',
  duration_min  INT          NOT NULL,
  capacity      INT          NOT NULL,
  venue_id      BIGINT       NOT NULL,
  price         DECIMAL(10,2) NOT NULL DEFAULT 0,
  description   VARCHAR(500) DEFAULT NULL,
  status        TINYINT      NOT NULL DEFAULT 1,
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (item_id),
  KEY idx_item_venue (venue_id),
  CONSTRAINT fk_item_venue FOREIGN KEY (venue_id) REFERENCES venue (venue_id),
  CONSTRAINT ck_item_difficulty CHECK (difficulty IN ('BEGINNER','INTERMEDIATE','ADVANCED')),
  CONSTRAINT ck_item_duration CHECK (duration_min > 0),
  CONSTRAINT ck_item_capacity CHECK (capacity > 0),
  CONSTRAINT ck_item_price CHECK (price >= 0),
  CONSTRAINT ck_item_status CHECK (status IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健身项目表';

-- (11) 健身器械表
CREATE TABLE equipment (
  equipment_id  BIGINT       NOT NULL AUTO_INCREMENT,
  equipment_name VARCHAR(64) NOT NULL,
  model         VARCHAR(64)  DEFAULT NULL,
  venue_id      BIGINT       NOT NULL,
  quantity      INT          NOT NULL DEFAULT 1,
  status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1 正常，0 维护',
  purchase_date DATE         DEFAULT NULL,
  remark        VARCHAR(200) DEFAULT NULL,
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (equipment_id),
  KEY idx_equipment_venue (venue_id),
  CONSTRAINT fk_equipment_venue FOREIGN KEY (venue_id) REFERENCES venue (venue_id),
  CONSTRAINT ck_equipment_quantity CHECK (quantity > 0),
  CONSTRAINT ck_equipment_status CHECK (status IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健身器械表';

-- (13) 预约记录表
CREATE TABLE booking (
  booking_id     BIGINT       NOT NULL AUTO_INCREMENT,
  booking_no     VARCHAR(32)  NOT NULL,
  member_id      BIGINT       NOT NULL,
  booking_type   VARCHAR(8)   NOT NULL COMMENT 'ITEM / COACH',
  item_id        BIGINT       DEFAULT NULL,
  coach_id       BIGINT       DEFAULT NULL,
  booking_date   DATE         NOT NULL,
  start_time     TIME         NOT NULL,
  end_time       TIME         NOT NULL,
  status         VARCHAR(16)  NOT NULL DEFAULT 'BOOKED' COMMENT 'BOOKED/COMPLETED/CANCELLED/NO_SHOW',
  cancel_reason  VARCHAR(200) DEFAULT NULL,
  cancel_time    DATETIME     DEFAULT NULL,
  active_flag    TINYINT      GENERATED ALWAYS AS (IF(status IN ('BOOKED','COMPLETED'), 1, NULL)) STORED COMMENT '有效占位标记',
  create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (booking_id),
  UNIQUE KEY uk_booking_no (booking_no),
  UNIQUE KEY uk_coach_slot (coach_id, booking_date, start_time, active_flag),
  KEY idx_member_date (member_id, booking_date),
  KEY idx_item_date (item_id, booking_date),
  CONSTRAINT fk_booking_member FOREIGN KEY (member_id) REFERENCES member (member_id),
  CONSTRAINT fk_booking_item FOREIGN KEY (item_id) REFERENCES fitness_item (item_id),
  CONSTRAINT fk_booking_coach FOREIGN KEY (coach_id) REFERENCES coach (coach_id),
  CONSTRAINT ck_booking_type CHECK (booking_type IN ('ITEM','COACH')),
  CONSTRAINT ck_booking_time CHECK (end_time > start_time),
  CONSTRAINT ck_booking_status CHECK (status IN ('BOOKED','COMPLETED','CANCELLED','NO_SHOW')),
  CONSTRAINT ck_booking_resource CHECK (
    (booking_type='ITEM' AND item_id IS NOT NULL AND coach_id IS NULL) OR
    (booking_type='COACH' AND coach_id IS NOT NULL AND item_id IS NULL)
  )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约记录表';

-- (14) 打卡记录表
CREATE TABLE checkin_record (
  checkin_id    BIGINT       NOT NULL AUTO_INCREMENT,
  member_id     BIGINT       NOT NULL,
  booking_id    BIGINT       DEFAULT NULL,
  equipment_id  BIGINT       DEFAULT NULL,
  checkin_type  VARCHAR(16)  NOT NULL DEFAULT 'BOOKING' COMMENT 'BOOKING / WALK_IN',
  checkin_time  DATETIME     NOT NULL,
  duration_min  INT          NOT NULL,
  calories      INT          DEFAULT NULL,
  remark        VARCHAR(200) DEFAULT NULL,
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (checkin_id),
  UNIQUE KEY uk_checkin_booking (booking_id),
  KEY idx_checkin_member_time (member_id, checkin_time),
  KEY idx_checkin_equipment (equipment_id),
  CONSTRAINT fk_checkin_member FOREIGN KEY (member_id) REFERENCES member (member_id),
  CONSTRAINT fk_checkin_booking FOREIGN KEY (booking_id) REFERENCES booking (booking_id),
  CONSTRAINT fk_checkin_equipment FOREIGN KEY (equipment_id) REFERENCES equipment (equipment_id),
  CONSTRAINT ck_checkin_type CHECK (checkin_type IN ('BOOKING','WALK_IN')),
  CONSTRAINT ck_checkin_duration CHECK (duration_min > 0),
  CONSTRAINT ck_checkin_calories CHECK (calories IS NULL OR calories >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡记录表';

-- (15) 财务支出表
CREATE TABLE finance_expense (
  expense_id   BIGINT        NOT NULL AUTO_INCREMENT,
  expense_type VARCHAR(16)   NOT NULL COMMENT 'RENT/MAINTENANCE/COACH_FEE/OTHER',
  amount       DECIMAL(10,2) NOT NULL,
  expense_date DATE          NOT NULL,
  remark       VARCHAR(200)  DEFAULT NULL,
  create_by    BIGINT        DEFAULT NULL,
  create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (expense_id),
  CONSTRAINT fk_expense_creator FOREIGN KEY (create_by) REFERENCES sys_user (user_id),
  CONSTRAINT ck_expense_type CHECK (expense_type IN ('RENT','MAINTENANCE','COACH_FEE','OTHER')),
  CONSTRAINT ck_expense_amount CHECK (amount > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财务支出表';

-- (16) 操作日志表
CREATE TABLE sys_operation_log (
  log_id         BIGINT        NOT NULL AUTO_INCREMENT,
  user_id        BIGINT        DEFAULT NULL,
  username       VARCHAR(32)   DEFAULT NULL,
  module         VARCHAR(32)   NOT NULL,
  operation      VARCHAR(64)   NOT NULL,
  request_uri    VARCHAR(200)  DEFAULT NULL,
  http_method    VARCHAR(8)    DEFAULT NULL,
  request_params VARCHAR(1000) DEFAULT NULL,
  ip             VARCHAR(45)   DEFAULT NULL,
  status         SMALLINT      NOT NULL,
  cost_ms        INT           DEFAULT NULL,
  create_time    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (log_id),
  KEY idx_create_time (create_time),
  KEY idx_log_user (user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- =====================================================================
-- 4 个只读统计视图（对应《设计规格说明书》表 3-5）
-- =====================================================================

-- 视图 1：会员出勤统计视图
CREATE VIEW v_member_attendance AS
SELECT
  DATE_FORMAT(b.booking_date, '%Y-%m') AS stat_month,
  m.member_id,
  m.member_no,
  m.name AS member_name,
  COUNT(b.booking_id) AS booked_cnt,
  COUNT(c.checkin_id) AS checked_cnt,
  ROUND(COUNT(c.checkin_id) * 100.0 / NULLIF(COUNT(b.booking_id), 0), 2) AS attendance_rate
FROM member m
JOIN booking b ON b.member_id = m.member_id
  AND b.status IN ('BOOKED','COMPLETED','NO_SHOW')
LEFT JOIN checkin_record c ON c.booking_id = b.booking_id AND c.checkin_type = 'BOOKING'
GROUP BY DATE_FORMAT(b.booking_date, '%Y-%m'), m.member_id, m.member_no, m.name;

-- 视图 2：热门项目排行视图
CREATE VIEW v_hot_item_rank AS
SELECT
  DATE_FORMAT(b.booking_date, '%Y-%m') AS stat_month,
  i.item_id,
  i.item_name,
  i.category,
  COUNT(*) AS booking_cnt,
  SUM(CASE WHEN b.status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_cnt
FROM fitness_item i
JOIN booking b ON b.item_id = i.item_id
  AND b.booking_type = 'ITEM'
  AND b.status IN ('BOOKED','COMPLETED')
GROUP BY DATE_FORMAT(b.booking_date, '%Y-%m'), i.item_id, i.item_name, i.category;

-- 视图 3：月度收支视图
CREATE VIEW v_monthly_finance AS
SELECT
  d.stat_month,
  IFNULL(i.income, 0) AS income,
  IFNULL(e.expense, 0) AS expense,
  IFNULL(i.income, 0) - IFNULL(e.expense, 0) AS profit
FROM (
  SELECT DISTINCT DATE_FORMAT(paid_time, '%Y-%m') AS stat_month
  FROM payment_order WHERE pay_status = 'PAID'
  UNION
  SELECT DISTINCT DATE_FORMAT(expense_date, '%Y-%m') AS stat_month
  FROM finance_expense
) d
LEFT JOIN (
  SELECT DATE_FORMAT(paid_time, '%Y-%m') AS stat_month, SUM(amount) AS income
  FROM payment_order WHERE pay_status = 'PAID'
  GROUP BY DATE_FORMAT(paid_time, '%Y-%m')
) i ON d.stat_month = i.stat_month
LEFT JOIN (
  SELECT DATE_FORMAT(expense_date, '%Y-%m') AS stat_month, SUM(amount) AS expense
  FROM finance_expense
  GROUP BY DATE_FORMAT(expense_date, '%Y-%m')
) e ON d.stat_month = e.stat_month;

-- 视图 4：教练学员视图（应用层强制追加 coach_id 条件并脱敏手机号）
CREATE VIEW v_coach_student AS
SELECT
  c.coach_id,
  c.name AS coach_name,
  m.member_id,
  m.member_no,
  m.name AS member_name,
  m.phone,
  m.status AS member_status,
  m.join_date
FROM coach c
JOIN member m ON m.coach_id = c.coach_id;
