-- 1.0.0 既有 MySQL 8 安装，仅在 20261211 包迁移完成后停写并备份，先在副本验证。新库不执行。
-- 先核对所有目标列、索引均未添加，核对 0 和负数未用作实际租户。任一不符或任一步失败即停止。
-- DDL 会隐式提交，禁止整段重跑。恢复时停写并恢复同一时点的库与旧应用。
-- 原本全平台可见的字典与通知模板保留为 0 号只读基线，按租户复制。文件配置仅限已核实的平台存储。
-- 有私有模板或私有存储配置时先中止，单独确定归属。历史私有数据默认隔离在 -1，按已核实的映射另行迁移。
-- 邮件账号、模板与发送日志，文件配置、文件与内容需成组核对。旧文件路径单独迁移到租户目录后才可开放。
-- 先核对当前租户数和保留编号，实际租户必须全部为正数。
SELECT COUNT(*) AS tenants, COUNT(CASE WHEN id <= 0 THEN 1 END) AS invalid_ids FROM system_tenant;

-- 各表有效业务键冲突组数必须为 0。仅输出数量，遇到冲突先按归属处理，禁止自动删除重复行。
SELECT 'system_users' AS target, COUNT(*) AS conflicts FROM (SELECT 1 FROM system_users WHERE deleted = 0 GROUP BY tenant_id, `username` HAVING COUNT(*) > 1) AS duplicates;
SELECT 'system_role' AS target, COUNT(*) AS conflicts FROM (SELECT 1 FROM system_role WHERE deleted = 0 AND code <> '' GROUP BY tenant_id, `code` HAVING COUNT(*) > 1) AS duplicates;
SELECT 'system_post' AS target, COUNT(*) AS conflicts FROM (SELECT 1 FROM system_post WHERE deleted = 0 GROUP BY tenant_id, `code` HAVING COUNT(*) > 1) AS duplicates;
SELECT 'system_dict_type' AS target, COUNT(*) AS conflicts FROM (SELECT 1 FROM system_dict_type WHERE deleted = 0 GROUP BY `type` HAVING COUNT(*) > 1) AS duplicates;
SELECT 'system_dict_data' AS target, COUNT(*) AS conflicts FROM (SELECT 1 FROM system_dict_data WHERE deleted = 0 GROUP BY `dict_type`, `value` HAVING COUNT(*) > 1) AS duplicates;
SELECT 'system_user_post' AS target, COUNT(*) AS conflicts FROM (SELECT 1 FROM system_user_post WHERE deleted = 0 GROUP BY tenant_id, `user_id`, `post_id` HAVING COUNT(*) > 1) AS duplicates;
SELECT 'system_user_role' AS target, COUNT(*) AS conflicts FROM (SELECT 1 FROM system_user_role WHERE deleted = 0 GROUP BY tenant_id, `user_id`, `role_id` HAVING COUNT(*) > 1) AS duplicates;
SELECT 'system_role_menu' AS target, COUNT(*) AS conflicts FROM (SELECT 1 FROM system_role_menu WHERE deleted = 0 GROUP BY tenant_id, `role_id`, `menu_id` HAVING COUNT(*) > 1) AS duplicates;
SELECT 'system_mail_template' AS target, COUNT(*) AS conflicts FROM (SELECT 1 FROM system_mail_template WHERE deleted = 0 GROUP BY `code` HAVING COUNT(*) > 1) AS duplicates;
SELECT 'system_notify_template' AS target, COUNT(*) AS conflicts FROM (SELECT 1 FROM system_notify_template WHERE deleted = 0 GROUP BY `code` HAVING COUNT(*) > 1) AS duplicates;
SELECT 'infra_config' AS target, COUNT(*) AS conflicts FROM (SELECT 1 FROM infra_config WHERE deleted = 0 GROUP BY `config_key` HAVING COUNT(*) > 1) AS duplicates;
SELECT 'infra_file_config' AS target, COUNT(*) AS conflicts FROM (SELECT 1 FROM infra_file_config WHERE deleted = 0 AND master = 1 GROUP BY `master` HAVING COUNT(*) > 1) AS duplicates;

-- infra_config 增加租户边界，待核实归属的历史记录使用 -1。
ALTER TABLE infra_config ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT -1 COMMENT '租户编号';

-- infra_config 后续写入恢复与新库一致的默认值，已隔离的历史行保持 -1。
ALTER TABLE infra_config ALTER COLUMN tenant_id SET DEFAULT 0;

-- infra_file_config 增加租户边界，平台基线使用 0。
ALTER TABLE infra_file_config ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号';

-- infra_file_content 增加租户边界，待核实归属的历史记录使用 -1。
ALTER TABLE infra_file_content ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT -1 COMMENT '租户编号', ADD INDEX `idx_tenant_config_id` (`tenant_id`, `config_id`);

-- infra_file_content 后续写入恢复与新库一致的默认值，已隔离的历史行保持 -1。
ALTER TABLE infra_file_content ALTER COLUMN tenant_id SET DEFAULT 0;

-- infra_file 增加租户边界，待核实归属的历史记录使用 -1。
ALTER TABLE infra_file ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT -1 COMMENT '租户编号', ADD INDEX `idx_tenant_config_id` (`tenant_id`, `config_id`);

-- infra_file 后续写入恢复与新库一致的默认值，已隔离的历史行保持 -1。
ALTER TABLE infra_file ALTER COLUMN tenant_id SET DEFAULT 0;

-- system_dict_type 增加租户边界，平台基线使用 0。
ALTER TABLE system_dict_type ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号';

-- system_dict_data 增加租户边界，平台基线使用 0。
ALTER TABLE system_dict_data ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号';

-- system_notify_template 增加租户边界，平台基线使用 0。
ALTER TABLE system_notify_template ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号';

-- system_sms_log 增加租户边界，待核实归属的历史记录使用 -1。
ALTER TABLE system_sms_log ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT -1 COMMENT '租户编号', ADD INDEX `idx_tenant_create_time` (`tenant_id`, `create_time`);

-- system_sms_log 后续写入恢复与新库一致的默认值，已隔离的历史行保持 -1。
ALTER TABLE system_sms_log ALTER COLUMN tenant_id SET DEFAULT 0;

-- system_mail_log 增加租户边界，待核实归属的历史记录使用 -1。
ALTER TABLE system_mail_log ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT -1 COMMENT '租户编号', ADD INDEX `idx_tenant_create_time` (`tenant_id`, `create_time`);

-- system_mail_log 后续写入恢复与新库一致的默认值，已隔离的历史行保持 -1。
ALTER TABLE system_mail_log ALTER COLUMN tenant_id SET DEFAULT 0;

-- system_mail_account 增加租户边界，待核实归属的历史记录使用 -1。
ALTER TABLE system_mail_account ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT -1 COMMENT '租户编号', ADD INDEX `idx_tenant_id` (`tenant_id`, `id`);

-- system_mail_account 后续写入恢复与新库一致的默认值，已隔离的历史行保持 -1。
ALTER TABLE system_mail_account ALTER COLUMN tenant_id SET DEFAULT 0;

-- system_mail_template 增加租户边界，待核实归属的历史记录使用 -1。
ALTER TABLE system_mail_template ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT -1 COMMENT '租户编号';

-- system_mail_template 后续写入恢复与新库一致的默认值，已隔离的历史行保持 -1。
ALTER TABLE system_mail_template ALTER COLUMN tenant_id SET DEFAULT 0;

-- system_sms_code 按租户和查询字段定位，历史 0 号验证码不在真实租户中复用。
ALTER TABLE system_sms_code ADD INDEX idx_tenant_mobile (tenant_id, mobile, scene);

-- 为现有租户复制 system_dict_type 有效默认值，预期行数为有效基线行数乘以有效租户数。
INSERT INTO system_dict_type (tenant_id, `name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `deleted_time`)
SELECT t.id, d.`name`, d.`type`, d.`status`, d.`remark`, d.`creator`, d.`create_time`, d.`updater`, d.`update_time`, d.`deleted`, d.`deleted_time`
FROM system_dict_type d CROSS JOIN system_tenant t
WHERE d.tenant_id = 0 AND d.deleted = 0 AND t.deleted = 0 AND t.id > 0;

-- 为现有租户复制 system_dict_data 有效默认值，预期行数为有效基线行数乘以有效租户数。
INSERT INTO system_dict_data (tenant_id, `sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT t.id, d.`sort`, d.`label`, d.`value`, d.`dict_type`, d.`status`, d.`color_type`, d.`css_class`, d.`remark`, d.`creator`, d.`create_time`, d.`updater`, d.`update_time`, d.`deleted`
FROM system_dict_data d CROSS JOIN system_tenant t
WHERE d.tenant_id = 0 AND d.deleted = 0 AND t.deleted = 0 AND t.id > 0;

-- 为现有租户复制 system_notify_template 有效默认值，预期行数为有效基线行数乘以有效租户数。
INSERT INTO system_notify_template (tenant_id, `name`, `code`, `nickname`, `content`, `type`, `params`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT t.id, d.`name`, d.`code`, d.`nickname`, d.`content`, d.`type`, d.`params`, d.`status`, d.`remark`, d.`creator`, d.`create_time`, d.`updater`, d.`update_time`, d.`deleted`
FROM system_notify_template d CROSS JOIN system_tenant t
WHERE d.tenant_id = 0 AND d.deleted = 0 AND t.deleted = 0 AND t.id > 0;

-- 只约束有效行。逻辑删除后的历史行使用 NULL，允许同一业务键反复创建和删除。
ALTER TABLE system_users ADD UNIQUE INDEX uk_tenant_users_active (tenant_id, `username`, (IF(deleted = 0, 1, NULL)));
ALTER TABLE system_role ADD UNIQUE INDEX uk_tenant_role_active (tenant_id, `code`, (IF(deleted = 0 AND code <> '', 1, NULL)));
ALTER TABLE system_post ADD UNIQUE INDEX uk_tenant_post_active (tenant_id, `code`, (IF(deleted = 0, 1, NULL)));
ALTER TABLE system_dict_type ADD UNIQUE INDEX uk_tenant_dict_type_active (tenant_id, `type`, (IF(deleted = 0, 1, NULL)));
ALTER TABLE system_dict_data ADD UNIQUE INDEX uk_tenant_dict_data_active (tenant_id, `dict_type`, `value`, (IF(deleted = 0, 1, NULL)));
ALTER TABLE system_user_post ADD UNIQUE INDEX uk_tenant_user_post_active (tenant_id, `user_id`, `post_id`, (IF(deleted = 0, 1, NULL)));
ALTER TABLE system_user_role ADD UNIQUE INDEX uk_tenant_user_role_active (tenant_id, `user_id`, `role_id`, (IF(deleted = 0, 1, NULL)));
ALTER TABLE system_role_menu ADD UNIQUE INDEX uk_tenant_role_menu_active (tenant_id, `role_id`, `menu_id`, (IF(deleted = 0, 1, NULL)));
ALTER TABLE system_mail_template ADD UNIQUE INDEX uk_tenant_mail_template_active (tenant_id, `code`, (IF(deleted = 0, 1, NULL)));
ALTER TABLE system_notify_template ADD UNIQUE INDEX uk_tenant_notify_template_active (tenant_id, `code`, (IF(deleted = 0, 1, NULL)));
ALTER TABLE infra_config ADD UNIQUE INDEX uk_tenant_config_active (tenant_id, `config_key`, (IF(deleted = 0, 1, NULL)));
ALTER TABLE infra_file_config ADD UNIQUE INDEX uk_tenant_file_config_active (tenant_id, `master`, (IF(deleted = 0 AND master = 1, 1, NULL)));
