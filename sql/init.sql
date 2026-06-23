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
-- 2.5. 设备种类表 equipment_type
-- ============================================================
DROP TABLE IF EXISTS equipment_type;
CREATE TABLE equipment_type (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '设备种类ID',
    room_id     BIGINT       NOT NULL                COMMENT '所属实验室ID',
    type_code   VARCHAR(10)  NOT NULL                COMMENT '设备种类编号（如A、B、C...Z、AA、AB...）',
    equip_name  VARCHAR(100) NOT NULL                COMMENT '设备名称',
    brand       VARCHAR(50)  DEFAULT NULL            COMMENT '品牌',
    model       VARCHAR(50)  DEFAULT NULL            COMMENT '型号',
    description VARCHAR(500) DEFAULT NULL            COMMENT '设备描述',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_room_type_code (room_id, type_code),
    KEY idx_room_id (room_id),
    CONSTRAINT fk_type_room FOREIGN KEY (room_id) REFERENCES lab_room(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备种类表';

-- ============================================================
-- 3. 设备表 lab_equipment
-- ============================================================
DROP TABLE IF EXISTS lab_equipment;
CREATE TABLE lab_equipment (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '设备实例ID',
    type_id     BIGINT       NOT NULL                COMMENT '设备种类ID',
    instance_no INT          NOT NULL DEFAULT 1      COMMENT '实例序号（1, 2, 3...）',
    status      TINYINT      NOT NULL DEFAULT 0      COMMENT '状态：0-可用，1-占用，2-维修中，3-报废',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_type_instance (type_id, instance_no),
    KEY idx_type_id (type_id),
    KEY idx_status (status),
    CONSTRAINT fk_equip_type FOREIGN KEY (type_id) REFERENCES equipment_type(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备实例表';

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

-- 设备数据
-- （由于采用种类-实例分层结构，初始化数据暂为空，由系统通过管理界面添加）

-- 预约记录和故障报修记录暂为空（由系统通过应用管理）

-- 启用外键检查
SET FOREIGN_KEY_CHECKS = 1;
