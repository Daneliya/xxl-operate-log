-- 创建数据库
CREATE DATABASE IF NOT EXISTS x_operate_log CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE x_operate_log;

-- 创建用户表
CREATE TABLE IF NOT EXISTS x_user (
    user_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    user_name VARCHAR(255) NOT NULL COMMENT '用户名称',
    age INT COMMENT '年龄',
    phone VARCHAR(20) COMMENT '手机号码',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0-未删除，1-已删除',
    PRIMARY KEY (user_id),
    INDEX idx_user_name (user_name),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 插入测试数据
INSERT INTO x_user (user_name, age, phone) VALUES
('张三', 20, '13800138001'),
('李四', 25, '13800138002'),
('王五', 30, '13800138003'),
('赵六', 35, '13800138004'),
('孙七', 40, '13800138005');

-- 创建订单表
CREATE TABLE IF NOT EXISTS x_order (
    order_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_name VARCHAR(255) NOT NULL COMMENT '产品名称',
    price DOUBLE NOT NULL COMMENT '价格',
    number BIGINT NOT NULL DEFAULT 1 COMMENT '数量',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0-未删除，1-已删除',
    PRIMARY KEY (order_id),
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time),
    FOREIGN KEY (user_id) REFERENCES x_user(user_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 创建操作日志表
-- CREATE TABLE IF NOT EXISTS x_operate_log (
--     id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
--     tenant VARCHAR(255) NOT NULL COMMENT '租户',
--     type VARCHAR(255) NOT NULL COMMENT '操作日志的类型',
--     sub_type VARCHAR(255) NOT NULL COMMENT '日志的子类型',
--     biz_no VARCHAR(255) NOT NULL COMMENT '日志绑定的业务标识',
--     operator_name VARCHAR(255) NOT NULL COMMENT '操作人名称',
--     action VARCHAR(255) NOT NULL COMMENT '日志内容',
--     fail INT NOT NULL COMMENT '记录是否是操作失败的日志',
--     create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
--     extra VARCHAR(1000) NOT NULL COMMENT '日志的额外信息',
--     code_variable VARCHAR(255) NOT NULL COMMENT '打印日志的代码信息',
--     PRIMARY KEY (id),
--     INDEX idx_type (type),
--     INDEX idx_sub_type (sub_type),
--     INDEX idx_create_time (create_time)
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- 插入测试订单数据
INSERT INTO x_order (user_id, product_name, price, number) VALUES
(1, '苹果手机', 5999.00, 1),
(1, '华为平板', 3999.00, 1),
(2, '小米笔记本', 4999.00, 1),
(3, '联想台式机', 5999.00, 1),
(4, '戴尔显示器', 1999.00, 2);
