-- 台球社预约管理系统数据库脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS billiard_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE billiard_db;

-- 用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `role` VARCHAR(20) NOT NULL DEFAULT 'user' COMMENT '角色: boss-老板, admin-管理员, user-普通用户',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `status` INT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 台球桌表
DROP TABLE IF EXISTS `billiard_table`;
CREATE TABLE `billiard_table` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `table_no` VARCHAR(20) NOT NULL COMMENT '桌号',
  `type` VARCHAR(50) DEFAULT '中式台球' COMMENT '台球桌类型',
  `status` INT NOT NULL DEFAULT 1 COMMENT '状态: 0-维护中, 1-空闲, 2-使用中',
  `hourly_rate` DECIMAL(10,2) NOT NULL DEFAULT 30.00 COMMENT '时租价格(元/小时)',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_table_no` (`table_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='台球桌表';

-- 预约表
DROP TABLE IF EXISTS `reservation`;
CREATE TABLE `reservation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `table_id` BIGINT NOT NULL COMMENT '台球桌ID',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NOT NULL COMMENT '结束时间',
  `status` INT NOT NULL DEFAULT 0 COMMENT '状态: 0-待确认, 1-已确认, 2-已完成, 3-已取消',
  `total_fee` DECIMAL(10,2) DEFAULT 0.00 COMMENT '总费用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_table_id` (`table_id`),
  KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 消费记录表
DROP TABLE IF EXISTS `consumption`;
CREATE TABLE `consumption` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `table_id` BIGINT DEFAULT NULL COMMENT '台球桌ID',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '消费金额',
  `type` VARCHAR(50) NOT NULL COMMENT '消费类型: table-台球桌费, coach-教练费, drink-饮品, snack-零食, other-其他',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '消费描述',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消费记录表';

-- 教练表
DROP TABLE IF EXISTS `coach`;
CREATE TABLE `coach` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(50) NOT NULL COMMENT '教练姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `specialty` VARCHAR(100) DEFAULT NULL COMMENT '专长',
  `level` VARCHAR(20) DEFAULT '初级' COMMENT '级别: 初级, 中级, 高级, 国家一级, 国家健将',
  `hourly_rate` DECIMAL(10,2) NOT NULL DEFAULT 100.00 COMMENT '时薪(元/小时)',
  `status` INT NOT NULL DEFAULT 1 COMMENT '状态: 0-休息中, 1-可预约',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教练表';

-- 公告表
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
  `content` TEXT COMMENT '公告内容',
  `publisher` VARCHAR(50) DEFAULT '管理员' COMMENT '发布人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ==================== 初始数据 ====================

-- 插入用户数据
INSERT INTO `sys_user` (`username`, `password`, `role`, `phone`, `nickname`, `status`) VALUES
('boss', '123456', 'boss', '13800138000', '老板张三', 1),
('admin', '123456', 'admin', '13800138001', '管理员李四', 1),
('admin2', '123456', 'admin', '13800138002', '管理员王五', 1),
('user1', '123456', 'user', '13900139001', '会员小明', 1),
('user2', '123456', 'user', '13900139002', '会员小红', 1),
('user3', '123456', 'user', '13900139003', '会员小刚', 1),
('user4', '123456', 'user', '13900139004', '会员小丽', 1),
('user5', '123456', 'user', '13900139005', '会员小华', 1);

-- 插入台球桌数据
INSERT INTO `billiard_table` (`table_no`, `type`, `status`, `hourly_rate`, `description`) VALUES
('A01', '中式台球', 1, 30.00, '标准中式台球桌，环境优雅'),
('A02', '中式台球', 1, 30.00, '标准中式台球桌，靠窗位置'),
('A03', '中式台球', 1, 35.00, 'VIP中式台球桌，空间宽敞'),
('B01', '美式台球', 1, 40.00, '标准美式台球桌'),
('B02', '美式台球', 1, 40.00, '标准美式台球桌'),
('C01', '斯诺克', 1, 60.00, '标准斯诺克台球桌，专业比赛级别'),
('C02', '斯诺克', 1, 60.00, '标准斯诺克台球桌'),
('D01', '花式台球', 1, 45.00, '花式台球桌，适合表演');

-- 插入预约数据
INSERT INTO `reservation` (`user_id`, `table_id`, `start_time`, `end_time`, `status`, `total_fee`) VALUES
(4, 1, DATE_ADD(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 3 HOUR), 1, 60.00),
(5, 2, DATE_ADD(NOW(), INTERVAL 2 HOUR), DATE_ADD(NOW(), INTERVAL 4 HOUR), 1, 60.00),
(6, 4, DATE_ADD(NOW(), INTERVAL 0 HOUR), DATE_ADD(NOW(), INTERVAL 2 HOUR), 2, 80.00),
(7, 6, DATE_ADD(NOW(), INTERVAL 4 HOUR), DATE_ADD(NOW(), INTERVAL 7 HOUR), 1, 180.00),
(4, 3, DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY) + INTERVAL 2 HOUR, 0, 70.00),
(5, 1, DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY) + INTERVAL 3 HOUR, 0, 90.00);

-- 插入消费记录
INSERT INTO `consumption` (`user_id`, `table_id`, `amount`, `type`, `description`) VALUES
(6, 4, 80.00, 'table', '美式台球2小时'),
(7, 6, 180.00, 'table', '斯诺克3小时'),
(4, 1, 60.00, 'table', '中式台球2小时'),
(4, NULL, 15.00, 'drink', '可乐2瓶'),
(5, 2, 30.00, 'table', '中式台球1小时'),
(5, NULL, 25.00, 'snack', '薯片、瓜子'),
(6, NULL, 150.00, 'coach', '教练教学费'),
(7, NULL, 20.00, 'drink', '矿泉水4瓶');

-- 插入教练数据
INSERT INTO `coach` (`name`, `phone`, `specialty`, `level`, `hourly_rate`, `status`) VALUES
('张教练', '13700137001', '中式台球', '国家健将', 200.00, 1),
('李教练', '13700137002', '美式台球、斯诺克', '高级', 150.00, 1),
('王教练', '13700137003', '花式台球', '中级', 120.00, 1),
('赵教练', '13700137004', '基础教学', '初级', 80.00, 0);

-- 插入公告数据
INSERT INTO `notice` (`title`, `content`, `publisher`) VALUES
('🎱 台球社营业时间调整通知', '自本周起，我们的营业时间调整为：周一至周五 10:00-24:00，周六周日 09:00-02:00。欢迎各位球友前来切磋！', '管理员'),
('🏆 首届台球友谊赛报名中', '为增进球友之间的交流与友谊，我社将于下月举办首届台球友谊赛，设有丰厚奖品，欢迎踊跃报名参加！', '老板张三'),
('💰 新会员优惠活动', '新会员首次充值满500元，赠送100元；满1000元，赠送250元。优惠限时一个月，欲购从速！', '管理员'),
('🎓 台球技巧培训班开课', '我社现推出台球技巧培训班，由国家健将级教练亲自指导，报名请致电前台咨询。', '管理员');

-- 验证数据
SELECT '用户数据验证:' as '';
SELECT id, username, role, nickname, status FROM sys_user;

SELECT '台球桌数据验证:' as '';
SELECT id, table_no, type, status, hourly_rate FROM billiard_table;

SELECT '预约数据验证:' as '';
SELECT r.id, r.user_id, r.table_id, r.start_time, r.end_time, r.status, r.total_fee FROM reservation r;

SELECT '教练数据验证:' as '';
SELECT id, name, specialty, level, hourly_rate, status FROM coach;
