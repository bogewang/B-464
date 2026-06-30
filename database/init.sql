-- 项目文件管理系统数据库初始化脚本
-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库（如不存在）
CREATE DATABASE IF NOT EXISTS pms CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE pms;

-- =====================================================
-- 系统表
-- =====================================================

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    code VARCHAR(50) COMMENT '编码',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像URL',
    status INT DEFAULT 1 COMMENT '状态 0-禁用 1-启用',
    remark VARCHAR(500) COMMENT '备注',
    creator VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    modifier VARCHAR(50) COMMENT '修改人',
    modify_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    ts TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '时间戳',
    deleted INT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    INDEX idx_username (username),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    name VARCHAR(50) NOT NULL COMMENT '角色名称',
    description VARCHAR(200) COMMENT '角色描述',
    sort INT DEFAULT 0 COMMENT '排序',
    status INT DEFAULT 1 COMMENT '状态 0-禁用 1-启用',
    creator VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    modifier VARCHAR(50) COMMENT '修改人',
    modify_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    ts TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '时间戳',
    deleted INT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    INDEX idx_code (code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 权限表
CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    code VARCHAR(50) COMMENT '权限编码',
    name VARCHAR(50) NOT NULL COMMENT '权限名称',
    type VARCHAR(20) NOT NULL COMMENT '权限类型 menu-菜单 button-按钮 api-接口',
    path VARCHAR(255) COMMENT '路径/URL',
    icon VARCHAR(50) COMMENT '图标',
    parent_id BIGINT DEFAULT 0 COMMENT '父级ID',
    sort INT DEFAULT 0 COMMENT '排序',
    status INT DEFAULT 1 COMMENT '状态 0-禁用 1-启用',
    creator VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    modifier VARCHAR(50) COMMENT '修改人',
    modify_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    ts TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '时间戳',
    deleted INT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    INDEX idx_code (code),
    INDEX idx_parent_id (parent_id),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    UNIQUE KEY uk_user_role (user_id, role_id),
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS sys_role_permission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    UNIQUE KEY uk_role_permission (role_id, permission_id),
    INDEX idx_role_id (role_id),
    INDEX idx_permission_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- =====================================================
-- 业务表
-- =====================================================

-- 项目表
CREATE TABLE IF NOT EXISTS pms_project (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '项目编码',
    name VARCHAR(100) NOT NULL COMMENT '项目名称',
    company VARCHAR(100) NOT NULL COMMENT '所属公司',
    manager VARCHAR(50) NOT NULL COMMENT '负责人',
    type VARCHAR(50) NOT NULL COMMENT '项目类型',
    description VARCHAR(500) COMMENT '项目描述',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    budget DECIMAL(15,2) COMMENT '项目预算',
    location VARCHAR(200) COMMENT '项目地点',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    priority INT DEFAULT 2 COMMENT '优先级 1-低 2-中 3-高',
    status INT DEFAULT 0 COMMENT '项目状态 0-草稿 1-进行中 2-已完成 3-已归档',
    remark VARCHAR(500) COMMENT '备注',
    creator VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    modifier VARCHAR(50) COMMENT '修改人',
    modify_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    ts TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '时间戳',
    deleted INT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    INDEX idx_code (code),
    INDEX idx_name (name),
    INDEX idx_company (company),
    INDEX idx_manager (manager),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='项目表';

-- 文件记录表
CREATE TABLE IF NOT EXISTS pms_file (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '文件编码',
    original_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
    storage_name VARCHAR(255) NOT NULL COMMENT '存储文件名',
    storage_path VARCHAR(500) NOT NULL COMMENT '存储路径',
    storage_type VARCHAR(20) DEFAULT 'local' COMMENT '存储类型 local-本地 remote-远程',
    file_size BIGINT COMMENT '文件大小（字节）',
    content_type VARCHAR(100) COMMENT '内容类型',
    extension VARCHAR(20) COMMENT '文件扩展名',
    project_id BIGINT COMMENT '所属项目ID',
    uploader VARCHAR(50) COMMENT '上传者',
    upload_time DATETIME COMMENT '上传时间',
    download_count INT DEFAULT 0 COMMENT '下载次数',
    description VARCHAR(500) COMMENT '文件描述',
    md5 VARCHAR(32) COMMENT '文件MD5（用于溯源）',
    status INT DEFAULT 1 COMMENT '状态 0-删除 1-正常',
    creator VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    modifier VARCHAR(50) COMMENT '修改人',
    modify_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    ts TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '时间戳',
    deleted INT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    INDEX idx_code (code),
    INDEX idx_project_id (project_id),
    INDEX idx_original_name (original_name),
    INDEX idx_md5 (md5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文件记录表';

-- =====================================================
-- 初始数据
-- =====================================================

-- 初始化管理员用户 (密码: 123456)
INSERT INTO sys_user (code, username, password, nickname, email, phone, status, creator, modifier) VALUES
('USR000001', 'admin', '123456', '系统管理员', 'admin@pms.com', '13800138000', 1, 'system', 'system');

-- 初始化普通用户
INSERT INTO sys_user (code, username, password, nickname, email, phone, status, creator, modifier) VALUES
('USR000002', 'zhangsan', '123456', '张三', 'zhangsan@pms.com', '13800138001', 1, 'system', 'system'),
('USR000003', 'lisi', '123456', '李四', 'lisi@pms.com', '13800138002', 1, 'system', 'system'),
('USR000004', 'wangwu', '123456', '王五', 'wangwu@pms.com', '13800138003', 1, 'system', 'system');

-- 初始化角色
INSERT INTO sys_role (code, name, description, sort, status, creator, modifier) VALUES
('admin', '管理员', '系统管理员，拥有所有权限', 1, 1, 'system', 'system'),
('manager', '项目经理', '项目经理，负责项目管理', 2, 1, 'system', 'system'),
('member', '项目成员', '普通项目成员', 3, 1, 'system', 'system');

-- 初始化权限
INSERT INTO sys_permission (code, name, type, path, icon, parent_id, sort, status, creator, modifier) VALUES
-- 一级菜单
('dashboard', '仪表盘', 'menu', '/dashboard', 'Dashboard', 0, 1, 1, 'system', 'system'),
('project', '项目管理', 'menu', '/project', 'Folder', 0, 2, 1, 'system', 'system'),
('file', '文件管理', 'menu', '/file', 'Document', 0, 3, 1, 'system', 'system'),
('system', '系统管理', 'menu', '/system', 'Setting', 0, 4, 1, 'system', 'system');

-- 系统管理子菜单
INSERT INTO sys_permission (code, name, type, path, icon, parent_id, sort, status, creator, modifier) VALUES
('user', '用户管理', 'menu', '/system/user', 'User', 4, 1, 1, 'system', 'system'),
('role', '角色管理', 'menu', '/system/role', 'UserFilled', 4, 2, 1, 'system', 'system'),
('permission', '权限管理', 'menu', '/system/permission', 'Lock', 4, 3, 1, 'system', 'system');

-- 初始化用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),  -- admin -> 管理员
(2, 2),  -- zhangsan -> 项目经理
(3, 3),  -- lisi -> 项目成员
(4, 3);  -- wangwu -> 项目成员

-- 初始化角色权限关联（管理员拥有所有权限）
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7),  -- 管理员
(2, 1), (2, 2), (2, 3),  -- 项目经理
(3, 1), (3, 2), (3, 3);  -- 项目成员

-- 初始化示例项目数据
INSERT INTO pms_project (code, name, company, manager, type, description, start_date, end_date, budget, location, contact_phone, contact_email, priority, status, creator, modifier) VALUES
('PRJ202601260001', '智慧城市建设项目', '北京科技有限公司', '张三', 'construction', '智慧城市基础设施建设，包括智能交通、智能安防等系统', '2026-01-01', '2026-12-31', 5000000.00, '北京市朝阳区', '010-12345678', 'project1@example.com', 3, 1, 'system', 'system'),
('PRJ202601260002', '企业数字化转型项目', '上海信息科技公司', '李四', 'research', '企业信息化系统升级，包括ERP、CRM等系统', '2026-02-01', '2026-08-31', 2000000.00, '上海市浦东新区', '021-87654321', 'project2@example.com', 2, 1, 'system', 'system'),
('PRJ202601260003', '新能源研发项目', '深圳新能源技术公司', '王五', 'research', '新一代锂电池技术研发', '2026-03-01', '2027-03-01', 8000000.00, '深圳市南山区', '0755-1234567', 'project3@example.com', 3, 0, 'system', 'system'),
('PRJ202601260004', '软件系统咨询项目', '广州咨询服务公司', '张三', 'consulting', '为客户提供软件系统选型和实施咨询服务', '2026-01-15', '2026-04-15', 500000.00, '广州市天河区', '020-11111111', 'project4@example.com', 1, 2, 'system', 'system'),
('PRJ202601260005', '产品设计研发项目', '杭州创新科技公司', '李四', 'research', '新产品设计与研发', '2026-04-01', '2026-10-31', 3000000.00, '杭州市西湖区', '0571-2222222', 'project5@example.com', 2, 0, 'system', 'system');

-- 完成
SELECT '数据库初始化完成！' AS message;
