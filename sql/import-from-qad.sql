-- 从本机 qad 库导入系统管理、科普宣传、动植物名录，写入 jyzc。
-- 先建空库和表，再由应用启动时的 create-table 补齐框架表。
-- 用法：mysql -uroot -p --default-character-set=utf8mb4 < import-from-qad.sql

CREATE DATABASE IF NOT EXISTS jyzc DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

DROP TABLE IF EXISTS qad._jyzc_keep_menu;
CREATE TABLE qad._jyzc_keep_menu (
    id varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL PRIMARY KEY
);

INSERT INTO qad._jyzc_keep_menu (id)
WITH RECURSIVE tree AS (
    SELECT id
    FROM qad.rm_menu2
    WHERE id IN (
        '186bf246f79b432690a75cf7ab86b818',
        '14d114e5dd6944028ad67298e2ca8bca',
        '38570937f32b451d9f4e5cd2e6af4f1c',
        'fe95c187b9804602bc8e00853e8f0c6c'
    )
    UNION ALL
    SELECT c.id
    FROM qad.rm_menu2 c
    INNER JOIN tree t ON c.parent_id = t.id
    WHERE t.id <> '186bf246f79b432690a75cf7ab86b818'
      AND c.id NOT IN (
        '2a510a1c193147f6a88c83350d19ce7b',
        '8d8d876991d64f33b11b19407e84c2d8',
        '95d46080f6a6497caed89d25b3eadc37',
        '7f06292002b143038522d30196a3ca25',
        '9aed127ba6e247c4b9404573952d97c2',
        '55406948c9654fefa62e106b19d65af5'
    )
)
SELECT DISTINCT id FROM tree;

DROP TABLE IF EXISTS jyzc.rm_menu2;
CREATE TABLE jyzc.rm_menu2 LIKE qad.rm_menu2;
INSERT INTO jyzc.rm_menu2
SELECT m.*
FROM qad.rm_menu2 m
INNER JOIN qad._jyzc_keep_menu k ON m.id = k.id;

UPDATE jyzc.rm_menu2
SET parent_id = '186bf246f79b432690a75cf7ab86b818',
    parent_path = '186bf246f79b432690a75cf7ab86b818'
WHERE id = 'fe95c187b9804602bc8e00853e8f0c6c';

UPDATE jyzc.rm_menu2
SET parent_path = REPLACE(parent_path, '186bf246f79b432690a75cf7ab86b818.cb4539f9837a438d89d00bc739e2bbad', '186bf246f79b432690a75cf7ab86b818')
WHERE parent_path LIKE '%cb4539f9837a438d89d00bc739e2bbad.fe95c187b9804602bc8e00853e8f0c6c%';

DROP TABLE IF EXISTS jyzc.rm_role_menu;
CREATE TABLE jyzc.rm_role_menu LIKE qad.rm_role_menu;
INSERT INTO jyzc.rm_role_menu
SELECT r.*
FROM qad.rm_role_menu r
INNER JOIN qad._jyzc_keep_menu k ON r.menu_id = k.id;

DROP TABLE IF EXISTS qad._jyzc_keep_menu;

DROP TABLE IF EXISTS jyzc.rm_role;
CREATE TABLE jyzc.rm_role LIKE qad.rm_role;
INSERT INTO jyzc.rm_role SELECT * FROM qad.rm_role;

DROP TABLE IF EXISTS jyzc.rm_menu_icon;
CREATE TABLE jyzc.rm_menu_icon LIKE qad.rm_menu_icon;
INSERT INTO jyzc.rm_menu_icon SELECT * FROM qad.rm_menu_icon;

DROP TABLE IF EXISTS jyzc.ou_org;
CREATE TABLE jyzc.ou_org LIKE qad.ou_org;
INSERT INTO jyzc.ou_org SELECT * FROM qad.ou_org;

DROP TABLE IF EXISTS jyzc.ou_org_manager;
CREATE TABLE jyzc.ou_org_manager LIKE qad.ou_org_manager;
INSERT INTO jyzc.ou_org_manager SELECT * FROM qad.ou_org_manager;

DROP TABLE IF EXISTS jyzc.ou_user;
CREATE TABLE jyzc.ou_user LIKE qad.ou_user;
INSERT INTO jyzc.ou_user SELECT * FROM qad.ou_user;

DROP TABLE IF EXISTS jyzc.ou_job;
CREATE TABLE jyzc.ou_job LIKE qad.ou_job;
INSERT INTO jyzc.ou_job SELECT * FROM qad.ou_job;

DROP TABLE IF EXISTS jyzc.ou_position;
CREATE TABLE jyzc.ou_position LIKE qad.ou_position;
INSERT INTO jyzc.ou_position SELECT * FROM qad.ou_position;

DROP TABLE IF EXISTS jyzc.user_role;
CREATE TABLE jyzc.user_role LIKE qad.user_role;
INSERT INTO jyzc.user_role SELECT * FROM qad.user_role;

DROP TABLE IF EXISTS jyzc.org_role;
CREATE TABLE jyzc.org_role LIKE qad.org_role;
INSERT INTO jyzc.org_role SELECT * FROM qad.org_role;

DROP TABLE IF EXISTS jyzc.job_role;
CREATE TABLE jyzc.job_role LIKE qad.job_role;
INSERT INTO jyzc.job_role SELECT * FROM qad.job_role;

DROP TABLE IF EXISTS jyzc.sys_param;
CREATE TABLE jyzc.sys_param LIKE qad.sys_param;
INSERT INTO jyzc.sys_param SELECT * FROM qad.sys_param;

DROP TABLE IF EXISTS jyzc.sys_code_module;
CREATE TABLE jyzc.sys_code_module LIKE qad.sys_code_module;
INSERT INTO jyzc.sys_code_module SELECT * FROM qad.sys_code_module;

DROP TABLE IF EXISTS jyzc.sys_code;
CREATE TABLE jyzc.sys_code LIKE qad.sys_code;
INSERT INTO jyzc.sys_code SELECT * FROM qad.sys_code;

DROP TABLE IF EXISTS jyzc.sys_region;
CREATE TABLE jyzc.sys_region LIKE qad.sys_region;
INSERT INTO jyzc.sys_region SELECT * FROM qad.sys_region;

DROP TABLE IF EXISTS jyzc.sys_i18n2;
CREATE TABLE jyzc.sys_i18n2 LIKE qad.sys_i18n2;
INSERT INTO jyzc.sys_i18n2 SELECT * FROM qad.sys_i18n2;

DROP TABLE IF EXISTS jyzc.science_promo;
CREATE TABLE jyzc.science_promo LIKE qad.science_promo;
INSERT INTO jyzc.science_promo SELECT * FROM qad.science_promo;

DROP TABLE IF EXISTS jyzc.science_question;
CREATE TABLE jyzc.science_question LIKE qad.science_question;
INSERT INTO jyzc.science_question SELECT * FROM qad.science_question;

-- 动植物名录已停用，不再从 qad 导入。人员、楼盘、成交业务见 sales-directory.sql。
DROP TABLE IF EXISTS jyzc.bio_animal;
DROP TABLE IF EXISTS jyzc.bio_plant;

DROP TABLE IF EXISTS jyzc.sys_attachment;
CREATE TABLE jyzc.sys_attachment LIKE qad.sys_attachment;
INSERT INTO jyzc.sys_attachment SELECT * FROM qad.sys_attachment;

DROP TABLE IF EXISTS jyzc.hy_message;
CREATE TABLE jyzc.hy_message LIKE qad.hy_message;
INSERT INTO jyzc.hy_message SELECT * FROM qad.hy_message;
-- 消息框架实体已增加岗位字段，旧库结构里没有这两列
ALTER TABLE jyzc.hy_message
    ADD COLUMN send_job_id varchar(32) NULL COMMENT '发送岗位标识' AFTER send_user_id,
    ADD COLUMN receive_job_ids varchar(1000) NULL COMMENT '接收人jobIds' AFTER receive_user_ids;

DROP TABLE IF EXISTS jyzc.hy_message_read;
CREATE TABLE jyzc.hy_message_read LIKE qad.hy_message_read;
INSERT INTO jyzc.hy_message_read SELECT * FROM qad.hy_message_read;
