-- ImgHub 数据库初始化脚本
-- 数据库: img_hub
-- MySQL 8.0

CREATE DATABASE IF NOT EXISTS img_hub DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE img_hub;

-- 分类表
CREATE TABLE IF NOT EXISTS t_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    name_en VARCHAR(50) COMMENT '英文名(Pexels搜索词)',
    icon VARCHAR(100) COMMENT '图标',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '0禁用1启用',
    created_at DATETIME DEFAULT NOW()
);

-- 图片表
CREATE TABLE IF NOT EXISTS t_image (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    pexels_id VARCHAR(50) UNIQUE NOT NULL COMMENT 'Pexels图片ID',
    title VARCHAR(255) COMMENT '标题',
    photographer VARCHAR(100) COMMENT '摄影师',
    photographer_url VARCHAR(500) COMMENT '摄影师主页',
    width INT COMMENT '原始宽度',
    height INT COMMENT '原始高度',
    url_original TEXT COMMENT '原图URL',
    url_large TEXT COMMENT '大图URL',
    url_medium TEXT COMMENT '中图URL',
    url_small TEXT COMMENT '缩略图URL',
    avg_color VARCHAR(10) COMMENT '主色调',
    category_id BIGINT COMMENT '分类ID',
    tags VARCHAR(500) COMMENT '标签,逗号分隔',
    download_count INT DEFAULT 0 COMMENT '下载次数',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    status TINYINT DEFAULT 1 COMMENT '0禁用1启用',
    source TINYINT DEFAULT 1 COMMENT '1Pexels 2本地',
    created_at DATETIME DEFAULT NOW(),
    updated_at DATETIME DEFAULT NOW() ON UPDATE NOW(),
    INDEX idx_category_id (category_id),
    INDEX idx_status (status),
    INDEX idx_status_created (status, created_at),
    INDEX idx_created_at (created_at),
    INDEX idx_download_count (download_count)
);

-- 下载记录表
CREATE TABLE IF NOT EXISTS t_download_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    image_id BIGINT NOT NULL,
    user_id BIGINT COMMENT '下载用户ID',
    ip VARCHAR(50) COMMENT '下载IP',
    quality VARCHAR(20) COMMENT 'original/large/medium',
    created_at DATETIME DEFAULT NOW(),
    INDEX idx_image_id (image_id),
    INDEX idx_created_at (created_at)
);

-- 前台用户表
CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL COMMENT 'BCrypt加密',
    email VARCHAR(100),
    avatar VARCHAR(500),
    status TINYINT DEFAULT 1 COMMENT '0禁用1正常',
    download_count INT DEFAULT 0,
    created_at DATETIME DEFAULT NOW(),
    updated_at DATETIME DEFAULT NOW() ON UPDATE NOW(),
    last_login_at DATETIME
);

-- 管理员表
CREATE TABLE IF NOT EXISTS t_admin (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL COMMENT 'BCrypt加密',
    created_at DATETIME DEFAULT NOW()
);

-- 同步配置表
CREATE TABLE IF NOT EXISTS t_sync_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_id BIGINT COMMENT '对应分类ID',
    query VARCHAR(100) NOT NULL COMMENT 'Pexels搜索词',
    per_page INT DEFAULT 20 COMMENT '每次抓取数量',
    last_page INT NOT NULL DEFAULT 0 COMMENT '上次抓到第几页，下次从下一页继续抓',
    enabled TINYINT DEFAULT 1 COMMENT '是否启用',
    last_sync_at DATETIME COMMENT '上次同步时间'
);

-- 初始管理员数据（password 为 BCrypt 哈希，对应明文 admin123）
-- 用户名 somni：取自「眠眠」的英文名（拉丁语 somnus，睡）
-- 默认管理员：somni / admin123（BCrypt，首次登录后请立刻改密码）
INSERT INTO t_admin(username, password)
VALUES('somni', '$2a$10$jtFXhs7zg9fKsJLIzJ54Bu.0vlFc9XDCVZT/wmkZfAx/EPiUd/3Ii')
ON DUPLICATE KEY UPDATE username = username;

-- 初始分类数据（9 类，与线上库一致）
INSERT INTO t_category(name, name_en, icon, sort, status) VALUES
('自然风光', 'nature',               'PictureFilled',  1, 1),
('建筑城市', 'architecture',         'OfficeBuilding', 2, 1),
('人物肖像', 'people portrait',      'User',           3, 1),
('动物野生', 'wildlife animals',     'Star',           4, 1),
('美食饮料', 'food beverage',        'Coffee',         5, 1),
('旅行探险', 'travel adventure',     'Location',       6, 1),
('科技商业', 'technology business',  'Monitor',        7, 1),
('艺术创意', 'art creative',         'Brush',          8, 1),
('人物COS',  'cosplay',              'MagicStick',     9, 1);

-- 初始同步配置
INSERT INTO t_sync_config(category_id, query, per_page, enabled)
SELECT id, name_en, 30, 1 FROM t_category;
