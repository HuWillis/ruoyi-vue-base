-- MySQL 8.0.16+，已有库在 20261214-tenant-ownership.sql 之后执行一次。新库跳过。
-- 先停写并完整备份。使用遇错即停的客户端，禁止 --force。DDL 隐式提交，失败时恢复备份。
-- 要求 52 张表均有旧主键，且两类菜单没有重号。若脚本已执行或前置条件不满足则在 DDL 前退出。
CREATE TEMPORARY TABLE snowflake_precheck (ok TINYINT NOT NULL CHECK (ok = 1));
INSERT INTO snowflake_precheck
SELECT COUNT(*) = 52 FROM information_schema.columns
WHERE table_schema = DATABASE() AND column_name = 'id' AND column_key = 'PRI'
  AND data_type = 'bigint' AND extra = 'auto_increment' AND table_name IN (
    'infra_api_access_log',
    'infra_api_error_log',
    'infra_codegen_column',
    'infra_codegen_table',
    'infra_config',
    'infra_data_source_config',
    'infra_file',
    'infra_file_config',
    'infra_file_content',
    'infra_job',
    'infra_job_log',
    'system_dept',
    'system_dict_data',
    'system_dict_type',
    'system_login_log',
    'system_mail_account',
    'system_mail_log',
    'system_mail_template',
    'system_menu',
    'system_tenant_menu',
    'system_tenant_menu_config',
    'system_notice',
    'system_notify_message',
    'system_notify_template',
    'system_oauth2_access_token',
    'system_oauth2_approve',
    'system_oauth2_client',
    'system_oauth2_code',
    'system_oauth2_refresh_token',
    'system_operate_log',
    'system_post',
    'system_role',
    'system_role_menu',
    'system_sms_channel',
    'system_sms_code',
    'system_sms_log',
    'system_sms_template',
    'system_social_client',
    'system_social_user',
    'system_social_user_bind',
    'system_tenant',
    'system_tenant_package',
    'system_user_post',
    'system_user_role',
    'system_users',
    'bpm_category',
    'bpm_form',
    'bpm_process_definition_info',
    'bpm_process_expression',
    'bpm_process_listener',
    'bpm_user_group',
    'bpm_process_instance_copy'
  );
INSERT INTO snowflake_precheck
SELECT NOT EXISTS (SELECT 1 FROM system_menu m JOIN system_tenant_menu tm ON tm.id = m.id);
DROP TEMPORARY TABLE snowflake_precheck;

-- 仅改列名和生成策略，保留历史主键值、关联列、索引和租户归属。
ALTER TABLE `infra_api_access_log` CHANGE COLUMN `id` `api_access_log_id` bigint NOT NULL COMMENT '日志主键';
ALTER TABLE `infra_api_error_log` CHANGE COLUMN `id` `api_error_log_id` bigint NOT NULL COMMENT '编号',
    MODIFY COLUMN `process_user_id` bigint NULL DEFAULT 0 COMMENT '处理用户编号';
ALTER TABLE `infra_codegen_column` CHANGE COLUMN `id` `codegen_column_id` bigint NOT NULL COMMENT '编号';
ALTER TABLE `infra_codegen_table` CHANGE COLUMN `id` `codegen_table_id` bigint NOT NULL COMMENT '编号';
ALTER TABLE `infra_config` CHANGE COLUMN `id` `config_id` bigint NOT NULL COMMENT '参数主键';
ALTER TABLE `infra_data_source_config` CHANGE COLUMN `id` `data_source_config_id` bigint NOT NULL COMMENT '主键编号';
ALTER TABLE `infra_file` CHANGE COLUMN `id` `file_id` bigint NOT NULL COMMENT '文件编号';
ALTER TABLE `infra_file_config` CHANGE COLUMN `id` `file_config_id` bigint NOT NULL COMMENT '编号';
ALTER TABLE `infra_file_content` CHANGE COLUMN `id` `file_content_id` bigint NOT NULL COMMENT '编号';
ALTER TABLE `infra_job` CHANGE COLUMN `id` `job_id` bigint NOT NULL COMMENT '任务编号';
ALTER TABLE `infra_job_log` CHANGE COLUMN `id` `job_log_id` bigint NOT NULL COMMENT '日志编号';
ALTER TABLE `system_dept` CHANGE COLUMN `id` `dept_id` bigint NOT NULL COMMENT '部门id';
ALTER TABLE `system_dict_data` CHANGE COLUMN `id` `dict_data_id` bigint NOT NULL COMMENT '字典编码';
ALTER TABLE `system_dict_type` CHANGE COLUMN `id` `dict_type_id` bigint NOT NULL COMMENT '字典主键';
ALTER TABLE `system_login_log` CHANGE COLUMN `id` `login_log_id` bigint NOT NULL COMMENT '访问ID';
ALTER TABLE `system_mail_account` CHANGE COLUMN `id` `mail_account_id` bigint NOT NULL COMMENT '主键';
ALTER TABLE `system_mail_log` CHANGE COLUMN `id` `mail_log_id` bigint NOT NULL COMMENT '编号';
ALTER TABLE `system_mail_template` CHANGE COLUMN `id` `mail_template_id` bigint NOT NULL COMMENT '编号';
ALTER TABLE `system_menu` CHANGE COLUMN `id` `menu_id` bigint NOT NULL COMMENT '菜单ID';
ALTER TABLE `system_tenant_menu` CHANGE COLUMN `id` `tenant_menu_id` bigint NOT NULL COMMENT '菜单ID';
ALTER TABLE `system_tenant_menu_config` CHANGE COLUMN `id` `tenant_menu_config_id` bigint NOT NULL COMMENT '菜单ID';
ALTER TABLE `system_notice` CHANGE COLUMN `id` `notice_id` bigint NOT NULL COMMENT '公告ID';
ALTER TABLE `system_notify_message` CHANGE COLUMN `id` `notify_message_id` bigint NOT NULL COMMENT '消息编号';
ALTER TABLE `system_notify_template` CHANGE COLUMN `id` `notify_template_id` bigint NOT NULL COMMENT '主键';
ALTER TABLE `system_oauth2_access_token` CHANGE COLUMN `id` `oauth2_access_token_id` bigint NOT NULL COMMENT '编号';
ALTER TABLE `system_oauth2_approve` CHANGE COLUMN `id` `oauth2_approve_id` bigint NOT NULL COMMENT '编号';
ALTER TABLE `system_oauth2_client` CHANGE COLUMN `id` `oauth2_client_id` bigint NOT NULL COMMENT '编号';
ALTER TABLE `system_oauth2_code` CHANGE COLUMN `id` `oauth2_code_id` bigint NOT NULL COMMENT '编号';
ALTER TABLE `system_oauth2_refresh_token` CHANGE COLUMN `id` `oauth2_refresh_token_id` bigint NOT NULL COMMENT '编号';
ALTER TABLE `system_operate_log` CHANGE COLUMN `id` `operate_log_id` bigint NOT NULL COMMENT '日志主键';
ALTER TABLE `system_post` CHANGE COLUMN `id` `post_id` bigint NOT NULL COMMENT '岗位ID';
ALTER TABLE `system_role` CHANGE COLUMN `id` `role_id` bigint NOT NULL COMMENT '角色ID',
    MODIFY COLUMN `data_scope_dept_ids` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT ('') COMMENT '数据范围(指定部门数组)';
ALTER TABLE `system_role_menu` CHANGE COLUMN `id` `role_menu_id` bigint NOT NULL COMMENT '关联编号';
ALTER TABLE `system_sms_channel` CHANGE COLUMN `id` `sms_channel_id` bigint NOT NULL COMMENT '编号';
ALTER TABLE `system_sms_code` CHANGE COLUMN `id` `sms_code_id` bigint NOT NULL COMMENT '编号';
ALTER TABLE `system_sms_log` CHANGE COLUMN `id` `sms_log_id` bigint NOT NULL COMMENT '编号';
ALTER TABLE `system_sms_template` CHANGE COLUMN `id` `sms_template_id` bigint NOT NULL COMMENT '编号';
ALTER TABLE `system_social_client` CHANGE COLUMN `id` `social_client_id` bigint NOT NULL COMMENT '编号';
ALTER TABLE `system_social_user` CHANGE COLUMN `id` `social_user_id` bigint UNSIGNED NOT NULL COMMENT '主键';
ALTER TABLE `system_social_user_bind` CHANGE COLUMN `id` `social_user_bind_id` bigint UNSIGNED NOT NULL COMMENT '主键';
ALTER TABLE `system_tenant` CHANGE COLUMN `id` `tenant_id` bigint NOT NULL COMMENT '租户编号';
ALTER TABLE `system_tenant_package` CHANGE COLUMN `id` `tenant_package_id` bigint NOT NULL COMMENT '套餐编号';
ALTER TABLE `system_user_post` CHANGE COLUMN `id` `user_post_id` bigint NOT NULL COMMENT 'id';
ALTER TABLE `system_user_role` CHANGE COLUMN `id` `user_role_id` bigint NOT NULL COMMENT '关联编号';
ALTER TABLE `system_users` CHANGE COLUMN `id` `user_id` bigint NOT NULL COMMENT '用户ID',
    MODIFY COLUMN `post_ids` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '岗位编号数组';
ALTER TABLE `bpm_category` CHANGE COLUMN `id` `category_id` bigint NOT NULL COMMENT '主键编号';
ALTER TABLE `bpm_form` CHANGE COLUMN `id` `form_id` bigint NOT NULL COMMENT '主键编号';
ALTER TABLE `bpm_process_definition_info` CHANGE COLUMN `id` `process_definition_info_id` bigint NOT NULL COMMENT '主键编号';
ALTER TABLE `bpm_process_expression` CHANGE COLUMN `id` `process_expression_id` bigint NOT NULL COMMENT '主键编号';
ALTER TABLE `bpm_process_listener` CHANGE COLUMN `id` `process_listener_id` bigint NOT NULL COMMENT '主键编号';
ALTER TABLE `bpm_user_group` CHANGE COLUMN `id` `user_group_id` bigint NOT NULL COMMENT '主键编号';
ALTER TABLE `bpm_process_instance_copy` CHANGE COLUMN `id` `process_instance_copy_id` bigint NOT NULL COMMENT '主键编号';
