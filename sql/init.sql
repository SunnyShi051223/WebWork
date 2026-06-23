-- ============================================================
-- 高校实验室设备预约管理系统 - MySQL 8.0 建表脚本
-- ============================================================

-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库
CREATE DATABASE IF NOT EXISTS lab_equipment_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE lab_equipment_db;

-- 禁用外键检查
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 1. 用户表 sys_user
-- ============================================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL                COMMENT '用户名（登录账号）',
    password    VARCHAR(100) NOT NULL                COMMENT '密码（BCrypt加密存储）',
    real_name   VARCHAR(100) DEFAULT NULL            COMMENT '真实姓名',
    role        TINYINT      NOT NULL DEFAULT 0      COMMENT '角色：0-学生，1-教师，2-管理员',
    status      TINYINT      NOT NULL DEFAULT 1      COMMENT '状态：0-禁用，1-正常',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================================
-- 2. 实验室表 lab_room
-- ============================================================
DROP TABLE IF EXISTS lab_room;
CREATE TABLE lab_room (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '实验室ID',
    room_name   VARCHAR(100) NOT NULL                COMMENT '实验室名称',
    location    VARCHAR(200) DEFAULT NULL            COMMENT '位置描述',
    capacity    INT          NOT NULL DEFAULT 0      COMMENT '容纳人数',
    manager_id  BIGINT       DEFAULT NULL            COMMENT '管理员ID（关联sys_user）',
    status      TINYINT      NOT NULL DEFAULT 1      COMMENT '状态：0-关闭，1-开放',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_manager_id (manager_id),
    CONSTRAINT fk_room_manager FOREIGN KEY (manager_id) REFERENCES sys_user(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验室表';

-- ============================================================
-- 3. 设备表 lab_equipment
-- ============================================================
DROP TABLE IF EXISTS lab_equipment;
CREATE TABLE lab_equipment (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '设备ID',
    room_id     BIGINT       NOT NULL                COMMENT '所属实验室ID',
    equip_name  VARCHAR(100) NOT NULL                COMMENT '设备名称',
    equip_no    VARCHAR(50)  NOT NULL                COMMENT '设备完整编号（如EQ-2024-001-1）',
    base_no     VARCHAR(50)  NOT NULL                COMMENT '设备基础编号（如EQ-2024-001）',
    instance_no INT          NOT NULL DEFAULT 1      COMMENT '实例序号（1, 2, 3...）',
    brand       VARCHAR(50)  DEFAULT NULL            COMMENT '品牌',
    model       VARCHAR(50)  DEFAULT NULL            COMMENT '型号',
    status      TINYINT      NOT NULL DEFAULT 0      COMMENT '状态：0-可用，1-占用，2-维修中，3-报废',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_equip_no (equip_no),
    UNIQUE KEY uk_base_instance (base_no, instance_no),
    KEY idx_room_id (room_id),
    KEY idx_base_no (base_no),
    KEY idx_status (status),
    CONSTRAINT fk_equip_room FOREIGN KEY (room_id) REFERENCES lab_room(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验室设备表';

-- ============================================================
-- 4. 预约记录表 equip_reservation
-- ============================================================
DROP TABLE IF EXISTS equip_reservation;
CREATE TABLE equip_reservation (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '预约ID',
    user_id     BIGINT       NOT NULL                COMMENT '预约用户ID',
    equip_id    BIGINT       NOT NULL                COMMENT '预约设备ID',
    start_time  DATETIME     NOT NULL                COMMENT '预约开始时间',
    end_time    DATETIME     NOT NULL                COMMENT '预约结束时间',
    purpose     VARCHAR(200) DEFAULT NULL            COMMENT '使用目的',
    status      TINYINT      NOT NULL DEFAULT 0      COMMENT '状态：0-待审核，1-预约成功，2-已取消，3-已完成，4-超时违约',
    checkin_time DATETIME    DEFAULT NULL            COMMENT '签到时间',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_equip_id (equip_id),
    KEY idx_status (status),
    KEY idx_start_end (equip_id, start_time, end_time),
    CONSTRAINT fk_resv_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    CONSTRAINT fk_resv_equip FOREIGN KEY (equip_id) REFERENCES lab_equipment(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备预约记录表';

-- ============================================================
-- 5. 故障报修表 equip_maintenance
-- ============================================================
DROP TABLE IF EXISTS equip_maintenance;
CREATE TABLE equip_maintenance (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '报修ID',
    equip_id     BIGINT       NOT NULL                COMMENT '设备ID',
    reporter_id  BIGINT       NOT NULL                COMMENT '报修人ID',
    report_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报修时间',
    issue_desc   VARCHAR(500) NOT NULL                COMMENT '故障描述',
    repair_desc  VARCHAR(500) DEFAULT NULL            COMMENT '维修说明',
    status       TINYINT      NOT NULL DEFAULT 0      COMMENT '状态：0-待处理，1-维修中，2-已修复',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_equip_id (equip_id),
    KEY idx_reporter_id (reporter_id),
    KEY idx_status (status),
    CONSTRAINT fk_maint_equip FOREIGN KEY (equip_id) REFERENCES lab_equipment(id) ON DELETE CASCADE,
    CONSTRAINT fk_maint_reporter FOREIGN KEY (reporter_id) REFERENCES sys_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备故障报修表';


-- ============================================================
-- 初始化测试数据 DML
-- ============================================================

-- 用户数据（密码均为 123456 的 BCrypt 加密值）
INSERT INTO sys_user (username, password, real_name, role, status) VALUES
('admin',    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 2, 1),
('teacher01','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张教授',   1, 1),
('teacher02','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李教授',   1, 1),
('student01','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王同学',   0, 1),
('student02','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '赵同学',   0, 1),
('student03','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '刘同学',   0, 1);

-- 实验室数据
INSERT INTO lab_room (room_name, location, capacity, manager_id, status) VALUES
('电子电路实验室',   '理工楼A栋301', 40, 2, 1),
('计算机网络实验室', '理工楼A栋302', 50, 2, 1),
('嵌入式系统实验室', '理工楼B栋201', 35, 3, 1),
('物联网创新实验室', '理工楼B栋202', 30, 3, 1);

-- 设备数据（支持多实例：每个基础编号可对应多个实例）
INSERT INTO lab_equipment (room_id, equip_name, equip_no, base_no, instance_no, brand, model, status) VALUES
-- 电子电路实验室设备
(1, '数字示波器',     'EQ-2024-001-1', 'EQ-2024-001', 1, '泰克',   'TBS1104',  0),
(1, '数字示波器',     'EQ-2024-001-2', 'EQ-2024-001', 2, '泰克',   'TBS1104',  0),
(1, '函数信号发生器', 'EQ-2024-002-1', 'EQ-2024-002', 1, '鼎阳',   'SDG1032X', 0),
(1, '直流稳压电源',   'EQ-2024-003-1', 'EQ-2024-003', 1, '固纬',   'GPD-3303S',0),
-- 计算机网络实验室设备
(2, '高性能工作站',   'EQ-2024-004-1', 'EQ-2024-004', 1, '戴尔',   'Precision 5820', 0),
(2, '高性能工作站',   'EQ-2024-004-2', 'EQ-2024-004', 2, '戴尔',   'Precision 5820', 0),
(2, '交换机',         'EQ-2024-005-1', 'EQ-2024-005', 1, '华为',   'S5720-52X', 0),
(2, '路由器',         'EQ-2024-006-1', 'EQ-2024-006', 1, '华为',   'AR2240',   0),
-- 嵌入式系统实验室设备
(3, 'ARM开发板',      'EQ-2024-007-1', 'EQ-2024-007', 1, '正点原子','STM32F407',0),
(3, 'ARM开发板',      'EQ-2024-007-2', 'EQ-2024-007', 2, '正点原子','STM32F407',0),
(3, 'FPGA开发板',     'EQ-2024-008-1', 'EQ-2024-008', 1, 'Xilinx', 'Artix-7',  0),
-- 物联网创新实验室设备
(4, '传感器套件',     'EQ-2024-009-1', 'EQ-2024-009', 1, '自制',   'IoT-Kit-V3',0),
(4, '树莓派',         'EQ-2024-010-1', 'EQ-2024-010', 1, 'Raspberry','4B-8G',   0),
(4, '树莓派',         'EQ-2024-010-2', 'EQ-2024-010', 2, 'Raspberry','4B-8G',   0);

-- 预约记录（含不同状态，覆盖各种业务场景）
INSERT INTO equip_reservation (user_id, equip_id, start_time, end_time, purpose, status, checkin_time) VALUES
-- 待审核的预约
(4, 1, '2026-06-25 09:00:00', '2026-06-25 11:00:00', '电路实验课设计',           0, NULL),
(5, 7, '2026-06-25 14:00:00', '2026-06-25 17:00:00', '嵌入式课程作业调试',       0, NULL),
(6, 10,'2026-06-26 09:00:00', '2026-06-26 12:00:00', '物联网项目开发',           0, NULL),
-- 预约成功（待签到）
(4, 4, '2026-06-24 14:00:00', '2026-06-24 17:00:00', '深度学习模型训练',         1, NULL),
(5, 5, '2026-06-24 09:00:00', '2026-06-24 12:00:00', '网络实验',                 1, NULL),
-- 预约成功（已签到）
(6, 1, '2026-06-16 09:00:00', '2026-06-16 11:00:00', '示波器使用练习',           1, '2026-06-16 09:05:00'),
-- 已完成的预约
(4, 2, '2026-06-10 09:00:00', '2026-06-10 11:00:00', '信号发生器实验',           3, '2026-06-10 09:02:00'),
(5, 8, '2026-06-11 14:00:00', '2026-06-11 17:00:00', 'FPGA开发板调试',           3, '2026-06-11 14:05:00'),
(6, 9, '2026-06-12 09:00:00', '2026-06-12 12:00:00', '传感器数据采集',           3, '2026-06-12 09:10:00'),
-- 已取消的预约
(4, 6, '2026-06-13 14:00:00', '2026-06-13 17:00:00', '路由器配置实验',           2, NULL),
-- 超时违约的预约
(5, 3, '2026-06-14 09:00:00', '2026-06-14 11:00:00', '电源测试',                 4, NULL);

-- 故障报修记录（覆盖各种状态）
INSERT INTO equip_maintenance (equip_id, reporter_id, report_time, issue_desc, repair_desc, status) VALUES
-- 待处理的报修
(3,  4, '2026-06-15 10:30:00', '电源输出电压不稳定，波动超过±0.5V', NULL, 0),
(6,  5, '2026-06-16 09:00:00', '路由器无法正常启动，指示灯异常', NULL, 0),
-- 维修中的报修
(7,  6, '2026-06-14 14:00:00', 'ARM开发板USB接口松动，无法连接电脑', '正在更换USB接口', 1),
-- 已修复的报修
(8,  5, '2026-06-10 14:00:00', 'FPGA下载器无法识别，JTAG连接失败',  '更换下载线缆后恢复正常', 2),
(4,  4, '2026-06-08 10:00:00', '工作站运行缓慢，频繁卡顿', '清理灰尘并增加内存后恢复正常', 2);

-- 启用外键检查
SET FOREIGN_KEY_CHECKS = 1;
