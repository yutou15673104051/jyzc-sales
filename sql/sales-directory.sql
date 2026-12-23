-- 销售学习：人员名录、楼盘名录、成交业务。旧动植物表不再使用。

DROP TABLE IF EXISTS bio_animal;
DROP TABLE IF EXISTS bio_plant;

CREATE TABLE IF NOT EXISTS sales_staff (
    id varchar(32) NOT NULL COMMENT '主键',
    version int NULL COMMENT '乐观锁',
    delete_flag char(1) NULL COMMENT '删除标志',
    delete_time datetime NULL COMMENT '删除时间',
    tenant_code varchar(50) NULL COMMENT '租户code',
    name varchar(50) NULL COMMENT '姓名',
    mobile varchar(20) NULL COMMENT '手机',
    job_title varchar(50) NULL COMMENT '岗位',
    store_name varchar(100) NULL COMMENT '所属门店',
    work_status varchar(20) NULL COMMENT '在职状态',
    skills varchar(100) NULL COMMENT '擅长业务',
    summary text NULL COMMENT '简介',
    photo varchar(64) NULL COMMENT '照片附件id',
    create_time datetime NULL COMMENT '创建时间',
    create_user_name varchar(32) NULL COMMENT '创建用户',
    last_modify_time datetime NULL COMMENT '最后更新时间',
    last_modify_user_name varchar(32) NULL COMMENT '最后更新用户',
    PRIMARY KEY (id)
) COMMENT='销售人员名录';

CREATE TABLE IF NOT EXISTS sales_estate (
    id varchar(32) NOT NULL COMMENT '主键',
    version int NULL COMMENT '乐观锁',
    delete_flag char(1) NULL COMMENT '删除标志',
    delete_time datetime NULL COMMENT '删除时间',
    tenant_code varchar(50) NULL COMMENT '租户code',
    name varchar(100) NULL COMMENT '楼盘名称',
    district varchar(50) NULL COMMENT '区域',
    address varchar(200) NULL COMMENT '地址',
    property_type varchar(30) NULL COMMENT '物业类型',
    layout varchar(50) NULL COMMENT '户型',
    area_size varchar(50) NULL COMMENT '建筑面积',
    list_price varchar(50) NULL COMMENT '挂牌价',
    biz_mode varchar(20) NULL COMMENT '业务模式',
    status varchar(20) NULL COMMENT '状态',
    cover_file varchar(64) NULL COMMENT '封面附件id',
    summary text NULL COMMENT '简介',
    create_time datetime NULL COMMENT '创建时间',
    create_user_name varchar(32) NULL COMMENT '创建用户',
    last_modify_time datetime NULL COMMENT '最后更新时间',
    last_modify_user_name varchar(32) NULL COMMENT '最后更新用户',
    PRIMARY KEY (id)
) COMMENT='楼盘名录';

CREATE TABLE IF NOT EXISTS sales_deal (
    id varchar(32) NOT NULL COMMENT '主键',
    version int NULL COMMENT '乐观锁',
    delete_flag char(1) NULL COMMENT '删除标志',
    delete_time datetime NULL COMMENT '删除时间',
    tenant_code varchar(50) NULL COMMENT '租户code',
    estate_id varchar(32) NULL COMMENT '关联楼盘',
    estate_name varchar(100) NULL COMMENT '楼盘名称',
    deal_date varchar(20) NULL COMMENT '成交日期',
    deal_price varchar(50) NULL COMMENT '成交价',
    biz_mode varchar(20) NULL COMMENT '业务模式',
    title varchar(200) NULL COMMENT '标题',
    content text NULL COMMENT '正文',
    cover_file varchar(64) NULL COMMENT '封面附件id',
    status varchar(20) NULL COMMENT '状态',
    create_time datetime NULL COMMENT '创建时间',
    create_user_name varchar(32) NULL COMMENT '创建用户',
    last_modify_time datetime NULL COMMENT '最后更新时间',
    last_modify_user_name varchar(32) NULL COMMENT '最后更新用户',
    PRIMARY KEY (id)
) COMMENT='成交业务';

UPDATE rm_menu2
SET name = '销售学习', last_modify_time = NOW()
WHERE id = '14d114e5dd6944028ad67298e2ca8bca';

INSERT INTO rm_menu2 (id, name, code, parent_id, parent_path, sort_no, type, properties, create_time, create_user_name)
SELECT 'c3f1a0e24b6d4f0a9c2e7d8b1a6f5501', '成交业务', 'sjhz-cjyw',
       'fe95c187b9804602bc8e00853e8f0c6c',
       '186bf246f79b432690a75cf7ab86b818.fe95c187b9804602bc8e00853e8f0c6c',
       3, 'MENU',
       '{"active":true,"url":"SALES_DEAL","openType":"IFRAME","urlType":"RELATIVE","usePermission":false}',
       NOW(), 'yutou'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM rm_menu2 WHERE id = 'c3f1a0e24b6d4f0a9c2e7d8b1a6f5501');

INSERT INTO rm_role_menu (role_menu_id, role_id, menu_id)
SELECT REPLACE(UUID(), '-', ''), role_id, 'c3f1a0e24b6d4f0a9c2e7d8b1a6f5501'
FROM (
    SELECT DISTINCT role_id
    FROM rm_role_menu
    WHERE menu_id = '95f429e1ca714dfd9a7990e3ba0dd4b4'
) roles
WHERE NOT EXISTS (
    SELECT 1 FROM rm_role_menu
    WHERE menu_id = 'c3f1a0e24b6d4f0a9c2e7d8b1a6f5501' AND role_id = roles.role_id
);

CREATE TABLE IF NOT EXISTS xhs_note (
    id varchar(32) NOT NULL COMMENT '主键',
    version int NULL COMMENT '乐观锁',
    delete_flag char(1) NULL COMMENT '删除标志',
    delete_time datetime NULL COMMENT '删除时间',
    tenant_code varchar(50) NULL COMMENT '租户code',
    note_id varchar(64) NOT NULL COMMENT '小红书笔记id',
    title varchar(500) NULL COMMENT '标题',
    publish_time_text varchar(50) NULL COMMENT '发布时间原文',
    publish_time datetime NULL COMMENT '发布时间',
    keyword varchar(100) NULL COMMENT '搜索关键词',
    publisher_name varchar(100) NULL COMMENT '发帖人名称',
    publisher_location varchar(50) NULL COMMENT '发布人位置',
    note_url varchar(800) NULL COMMENT '笔记链接',
    status varchar(20) NULL DEFAULT '未联系' COMMENT '状态：未联系、联系中、已联系、已加微信、已到访、已成交、已失效',
    fetch_time datetime NULL COMMENT '抓取时间',
    create_time datetime NULL COMMENT '创建时间',
    create_user_name varchar(32) NULL COMMENT '创建用户',
    last_modify_time datetime NULL COMMENT '最后更新时间',
    last_modify_user_name varchar(32) NULL COMMENT '最后更新用户',
    PRIMARY KEY (id),
    UNIQUE KEY uk_xhs_note_id (note_id)
) COMMENT='小红书笔记';

ALTER TABLE xhs_note MODIFY note_url varchar(800) NULL COMMENT '笔记链接';
SET @xhs_status_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'xhs_note' AND COLUMN_NAME = 'status'
);
SET @xhs_status_sql := IF(@xhs_status_exists = 0,
    'ALTER TABLE xhs_note ADD COLUMN status varchar(20) NULL DEFAULT ''未联系'' COMMENT ''状态：未联系、联系中、已联系、已加微信、已到访、已成交、已失效''',
    'SELECT 1');
PREPARE xhs_status_stmt FROM @xhs_status_sql;
EXECUTE xhs_status_stmt;
DEALLOCATE PREPARE xhs_status_stmt;
UPDATE xhs_note SET status = '未联系' WHERE status IS NULL OR status = '';
SET @xhs_publisher_name_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'xhs_note' AND COLUMN_NAME = 'publisher_name'
);
SET @xhs_publisher_name_sql := IF(@xhs_publisher_name_exists = 0,
    'ALTER TABLE xhs_note ADD COLUMN publisher_name varchar(100) NULL COMMENT ''发帖人名称'' AFTER keyword',
    'SELECT 1');
PREPARE xhs_publisher_name_stmt FROM @xhs_publisher_name_sql;
EXECUTE xhs_publisher_name_stmt;
DEALLOCATE PREPARE xhs_publisher_name_stmt;

INSERT INTO rm_menu2 (id, name, code, parent_id, parent_path, sort_no, type, properties, create_time, create_user_name)
SELECT 'a7c2e91b4d5f4e18b6a0c3d27f8e4412', '小红书笔记', 'sjhz-xhs',
       'fe95c187b9804602bc8e00853e8f0c6c',
       '186bf246f79b432690a75cf7ab86b818.fe95c187b9804602bc8e00853e8f0c6c',
       4, 'MENU',
       '{"active":true,"url":"XHS_NOTE","openType":"IFRAME","urlType":"RELATIVE","usePermission":false}',
       NOW(), 'yutou'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM rm_menu2 WHERE id = 'a7c2e91b4d5f4e18b6a0c3d27f8e4412');

INSERT INTO rm_role_menu (role_menu_id, role_id, menu_id)
SELECT REPLACE(UUID(), '-', ''), role_id, 'a7c2e91b4d5f4e18b6a0c3d27f8e4412'
FROM (
    SELECT DISTINCT role_id
    FROM rm_role_menu
    WHERE menu_id = 'c3f1a0e24b6d4f0a9c2e7d8b1a6f5501'
) roles
WHERE NOT EXISTS (
    SELECT 1 FROM rm_role_menu
    WHERE menu_id = 'a7c2e91b4d5f4e18b6a0c3d27f8e4412' AND role_id = roles.role_id
);

CREATE TABLE IF NOT EXISTS dy_video (
    id varchar(32) NOT NULL COMMENT '主键',
    version int NULL COMMENT '乐观锁',
    delete_flag char(1) NULL COMMENT '删除标志',
    delete_time datetime NULL COMMENT '删除时间',
    tenant_code varchar(50) NULL COMMENT '租户code',
    video_id varchar(64) NOT NULL COMMENT '抖音视频id',
    title varchar(500) NULL COMMENT '标题',
    publish_time_text varchar(50) NULL COMMENT '发布时间原文',
    publish_time datetime NULL COMMENT '发布时间',
    keyword varchar(100) NULL COMMENT '搜索关键词',
    publisher_name varchar(100) NULL COMMENT '发帖人名称',
    publisher_location varchar(50) NULL COMMENT 'IP属地',
    video_url varchar(800) NULL COMMENT '视频链接',
    status varchar(20) NULL DEFAULT '未联系' COMMENT '状态：未联系、联系中、已联系、已加微信、已到访、已成交、已失效',
    fetch_time datetime NULL COMMENT '抓取时间',
    create_time datetime NULL COMMENT '创建时间',
    create_user_name varchar(32) NULL COMMENT '创建用户',
    last_modify_time datetime NULL COMMENT '最后更新时间',
    last_modify_user_name varchar(32) NULL COMMENT '最后更新用户',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dy_video_id (video_id)
) COMMENT='抖音视频';

INSERT INTO rm_menu2 (id, name, code, parent_id, parent_path, sort_no, type, properties, create_time, create_user_name)
SELECT 'd4e8a17c6b2f4a09e5c3b8d71f0a6634', '抖音视频', 'sjhz-dy',
       'fe95c187b9804602bc8e00853e8f0c6c',
       '186bf246f79b432690a75cf7ab86b818.fe95c187b9804602bc8e00853e8f0c6c',
       5, 'MENU',
       '{"active":true,"url":"DY_VIDEO","openType":"IFRAME","urlType":"RELATIVE","usePermission":false}',
       NOW(), 'yutou'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM rm_menu2 WHERE id = 'd4e8a17c6b2f4a09e5c3b8d71f0a6634');

INSERT INTO rm_role_menu (role_menu_id, role_id, menu_id)
SELECT REPLACE(UUID(), '-', ''), role_id, 'd4e8a17c6b2f4a09e5c3b8d71f0a6634'
FROM (
    SELECT DISTINCT role_id
    FROM rm_role_menu
    WHERE menu_id = 'c3f1a0e24b6d4f0a9c2e7d8b1a6f5501'
) roles
WHERE NOT EXISTS (
    SELECT 1 FROM rm_role_menu
    WHERE menu_id = 'd4e8a17c6b2f4a09e5c3b8d71f0a6634' AND role_id = roles.role_id
);

CREATE TABLE IF NOT EXISTS dy_monitor (
    id varchar(32) NOT NULL COMMENT '主键',
    version int NULL COMMENT '乐观锁',
    delete_flag char(1) NULL COMMENT '删除标志',
    delete_time datetime NULL COMMENT '删除时间',
    tenant_code varchar(50) NULL COMMENT '租户code',
    video_id varchar(64) NOT NULL COMMENT '抖音视频id',
    source_id varchar(32) NULL COMMENT '来源视频主键',
    title varchar(500) NULL COMMENT '视频标题',
    video_url varchar(800) NULL COMMENT '视频链接',
    publisher_name varchar(100) NULL COMMENT '发帖人名称',
    added_time datetime NULL COMMENT '加入时间',
    last_refresh_time datetime NULL COMMENT '最近刷新时间',
    new_comment_count int NULL COMMENT '加入监控池后累计监控到的评论数',
    create_time datetime NULL COMMENT '创建时间',
    create_user_name varchar(32) NULL COMMENT '创建用户',
    last_modify_time datetime NULL COMMENT '最后更新时间',
    last_modify_user_name varchar(32) NULL COMMENT '最后更新用户',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dy_monitor_video (video_id)
) COMMENT='抖音监控池';

SET @dy_monitor_new_comment_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'dy_monitor' AND COLUMN_NAME = 'new_comment_count'
);
SET @dy_monitor_new_comment_sql := IF(@dy_monitor_new_comment_exists = 0,
    'ALTER TABLE dy_monitor ADD COLUMN new_comment_count int NULL COMMENT ''加入监控池后累计监控到的评论数'' AFTER last_refresh_time',
    'SELECT 1');
PREPARE dy_monitor_new_comment_stmt FROM @dy_monitor_new_comment_sql;
EXECUTE dy_monitor_new_comment_stmt;
DEALLOCATE PREPARE dy_monitor_new_comment_stmt;
UPDATE dy_monitor m
LEFT JOIN (
    SELECT video_id, COUNT(*) AS cnt
    FROM dy_comment
    WHERE delete_flag = 'N'
    GROUP BY video_id
) c ON c.video_id = m.video_id
SET m.new_comment_count = IFNULL(c.cnt, 0)
WHERE m.new_comment_count IS NULL;

CREATE TABLE IF NOT EXISTS dy_comment (
    id varchar(32) NOT NULL COMMENT '主键',
    version int NULL COMMENT '乐观锁',
    delete_flag char(1) NULL COMMENT '删除标志',
    delete_time datetime NULL COMMENT '删除时间',
    tenant_code varchar(50) NULL COMMENT '租户code',
    comment_id varchar(64) NOT NULL COMMENT '抖音评论id',
    video_id varchar(64) NULL COMMENT '抖音视频id',
    video_title varchar(500) NULL COMMENT '视频标题',
    video_url varchar(800) NULL COMMENT '视频链接',
    content varchar(2000) NULL COMMENT '评论内容',
    nickname varchar(100) NULL COMMENT '评论人昵称',
    comment_time datetime NULL COMMENT '评论时间',
    ip_location varchar(50) NULL COMMENT 'IP属地',
    status varchar(20) NULL DEFAULT '未读' COMMENT '状态：未读、已读、已联系',
    fetch_time datetime NULL COMMENT '抓取时间',
    create_time datetime NULL COMMENT '创建时间',
    create_user_name varchar(32) NULL COMMENT '创建用户',
    last_modify_time datetime NULL COMMENT '最后更新时间',
    last_modify_user_name varchar(32) NULL COMMENT '最后更新用户',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dy_comment_id (comment_id),
    KEY idx_dy_comment_video (video_id)
) COMMENT='抖音评论';

CREATE TABLE IF NOT EXISTS dy_comment_config (
    id varchar(32) NOT NULL COMMENT '主键',
    version int NULL COMMENT '乐观锁',
    delete_flag char(1) NULL COMMENT '删除标志',
    delete_time datetime NULL COMMENT '删除时间',
    tenant_code varchar(50) NULL COMMENT '租户code',
    curl_text mediumtext NULL COMMENT '评论接口 curl',
    aweme_id varchar(64) NULL COMMENT 'curl 里的视频id',
    save_time datetime NULL COMMENT '保存时间',
    create_time datetime NULL COMMENT '创建时间',
    create_user_name varchar(32) NULL COMMENT '创建用户',
    last_modify_time datetime NULL COMMENT '最后更新时间',
    last_modify_user_name varchar(32) NULL COMMENT '最后更新用户',
    PRIMARY KEY (id)
) COMMENT='抖音评论接口配置';

CREATE TABLE IF NOT EXISTS dy_comment_refresh_log (
    id varchar(32) NOT NULL COMMENT '主键',
    version int NULL COMMENT '乐观锁',
    delete_flag char(1) NULL COMMENT '删除标志',
    delete_time datetime NULL COMMENT '删除时间',
    tenant_code varchar(50) NULL COMMENT '租户code',
    execute_time datetime NULL COMMENT '执行时间',
    day_seq int NULL COMMENT '当天第几次执行',
    inserted_count int NULL COMMENT '本次新增评论数',
    success char(1) NULL COMMENT '是否成功',
    error_message varchar(500) NULL COMMENT '失败原因',
    create_time datetime NULL COMMENT '创建时间',
    create_user_name varchar(32) NULL COMMENT '创建用户',
    last_modify_time datetime NULL COMMENT '最后更新时间',
    last_modify_user_name varchar(32) NULL COMMENT '最后更新用户',
    PRIMARY KEY (id),
    KEY idx_dy_comment_refresh_time (execute_time)
) COMMENT='抖音评论刷新记录';

INSERT INTO rm_menu2 (id, name, code, parent_id, parent_path, sort_no, type, properties, create_time, create_user_name)
SELECT 'e5f9b28d7c3a4b10f6d4c9e82a1b7745', '监控池管理', 'sjhz-dypool',
       'fe95c187b9804602bc8e00853e8f0c6c',
       '186bf246f79b432690a75cf7ab86b818.fe95c187b9804602bc8e00853e8f0c6c',
       6, 'MENU',
       '{"active":true,"url":"DY_MONITOR","openType":"IFRAME","urlType":"RELATIVE","usePermission":false}',
       NOW(), 'yutou'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM rm_menu2 WHERE id = 'e5f9b28d7c3a4b10f6d4c9e82a1b7745');

INSERT INTO rm_role_menu (role_menu_id, role_id, menu_id)
SELECT REPLACE(UUID(), '-', ''), role_id, 'e5f9b28d7c3a4b10f6d4c9e82a1b7745'
FROM (
    SELECT DISTINCT role_id
    FROM rm_role_menu
    WHERE menu_id = 'c3f1a0e24b6d4f0a9c2e7d8b1a6f5501'
) roles
WHERE NOT EXISTS (
    SELECT 1 FROM rm_role_menu
    WHERE menu_id = 'e5f9b28d7c3a4b10f6d4c9e82a1b7745' AND role_id = roles.role_id
);

INSERT INTO rm_menu2 (id, name, code, parent_id, parent_path, sort_no, type, properties, create_time, create_user_name)
SELECT 'f6a0c39e8d4b4c21a7e5d0f93b2c8856', '抖音评论监控', 'sjhz-dycmt',
       'fe95c187b9804602bc8e00853e8f0c6c',
       '186bf246f79b432690a75cf7ab86b818.fe95c187b9804602bc8e00853e8f0c6c',
       7, 'MENU',
       '{"active":true,"url":"DY_COMMENT","openType":"IFRAME","urlType":"RELATIVE","usePermission":false}',
       NOW(), 'yutou'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM rm_menu2 WHERE id = 'f6a0c39e8d4b4c21a7e5d0f93b2c8856');

INSERT INTO rm_role_menu (role_menu_id, role_id, menu_id)
SELECT REPLACE(UUID(), '-', ''), role_id, 'f6a0c39e8d4b4c21a7e5d0f93b2c8856'
FROM (
    SELECT DISTINCT role_id
    FROM rm_role_menu
    WHERE menu_id = 'c3f1a0e24b6d4f0a9c2e7d8b1a6f5501'
) roles
WHERE NOT EXISTS (
    SELECT 1 FROM rm_role_menu
    WHERE menu_id = 'f6a0c39e8d4b4c21a7e5d0f93b2c8856' AND role_id = roles.role_id
);
