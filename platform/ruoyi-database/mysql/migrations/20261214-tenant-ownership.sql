-- MySQL 8，已有库在 20261214-tenant-isolation.sql 之后执行，新库跳过。
-- 停止应用与 Quartz 调度并备份。以下两项必须分别为 1 和 0。禁止在冲突时继续，DDL 不能事务回滚。
-- 只有核实为平台登录客户端的 default 可进入 0 号基线。其他旧数据先保留在 -1 隔离区。
SELECT COUNT(*) AS builtin_clients FROM system_oauth2_client WHERE client_id = 'default' AND deleted = 0;
SELECT COUNT(*) AS invalid_menu_ids FROM system_menu WHERE id >= 1000000000000;

-- 同一租户的模板编码、客户端编号、处理器名称不能重复。下列有效记录冲突组均应为 0。
SELECT 'system_sms_template' AS target, COUNT(*) AS conflicts FROM (SELECT 1 FROM system_sms_template WHERE deleted = 0 GROUP BY code HAVING COUNT(*) > 1) AS duplicates;
SELECT 'system_oauth2_client' AS target, COUNT(*) AS conflicts FROM (SELECT 1 FROM system_oauth2_client WHERE deleted = 0 GROUP BY client_id HAVING COUNT(*) > 1) AS duplicates;
SELECT 'infra_job' AS target, COUNT(*) AS conflicts FROM (SELECT 1 FROM infra_job WHERE deleted = 0 GROUP BY handler_name HAVING COUNT(*) > 1) AS duplicates;

-- 先记录原有 Quartz 任务与处理器的对应关系。由管理员通过 Quartz API 暂停并移除旧处理器名调度。
-- 依照已核实映射成组恢复渠道与模板、连接与生成表和列、任务与日志。只将已确认的任务交给相应租户重新同步。
-- 平台及逐租户任务的管理归属为系统租户，实际执行日志属于各个执行租户。未确认任务保持隔离。

ALTER TABLE system_sms_channel ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT -1 COMMENT '租户编号', ADD INDEX idx_tenant_system_sms_channel (tenant_id, code);
ALTER TABLE system_sms_channel ALTER COLUMN tenant_id SET DEFAULT 0;

ALTER TABLE system_sms_template ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT -1 COMMENT '租户编号', ADD UNIQUE INDEX uk_tenant_system_sms_template_active (tenant_id, code, (IF(deleted = 0, 1, NULL)));
ALTER TABLE system_sms_template ALTER COLUMN tenant_id SET DEFAULT 0;

ALTER TABLE system_oauth2_client ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT -1 COMMENT '租户编号', ADD UNIQUE INDEX uk_tenant_system_oauth2_client_active (tenant_id, client_id, (IF(deleted = 0, 1, NULL)));
ALTER TABLE system_oauth2_client ALTER COLUMN tenant_id SET DEFAULT 0;
UPDATE system_oauth2_client SET tenant_id = 0 WHERE client_id = 'default' AND deleted = 0 AND tenant_id = -1;

ALTER TABLE infra_data_source_config ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT -1 COMMENT '租户编号', ADD INDEX idx_tenant_infra_data_source_config (tenant_id, name);
ALTER TABLE infra_data_source_config ALTER COLUMN tenant_id SET DEFAULT 0;

ALTER TABLE infra_codegen_table ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT -1 COMMENT '租户编号', ADD INDEX idx_tenant_infra_codegen_table (tenant_id, data_source_config_id);
ALTER TABLE infra_codegen_table ALTER COLUMN tenant_id SET DEFAULT 0;

ALTER TABLE infra_codegen_column ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT -1 COMMENT '租户编号', ADD INDEX idx_tenant_infra_codegen_column (tenant_id, table_id);
ALTER TABLE infra_codegen_column ALTER COLUMN tenant_id SET DEFAULT 0;

ALTER TABLE infra_job ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT -1 COMMENT '租户编号', ADD COLUMN `job_type` tinyint NOT NULL DEFAULT 3 COMMENT '调度范围 1平台 2逐租户 3本租户', ADD UNIQUE INDEX uk_tenant_infra_job_active (tenant_id, handler_name, (IF(deleted = 0, 1, NULL)));
ALTER TABLE infra_job ALTER COLUMN tenant_id SET DEFAULT 0;

ALTER TABLE infra_job_log ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT -1 COMMENT '租户编号', ADD INDEX idx_tenant_infra_job_log (tenant_id, job_id);
ALTER TABLE infra_job_log ALTER COLUMN tenant_id SET DEFAULT 0;


CREATE TABLE `system_tenant_menu`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '菜单名称',
  `type` tinyint NOT NULL COMMENT '菜单类型',
  `sort` int NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `parent_id` bigint NOT NULL DEFAULT 0 COMMENT '父菜单ID',
  `path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '路由地址',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '#' COMMENT '菜单图标',
  `component` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '组件路径',
  `component_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '组件名',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '菜单状态',
  `visible` bit(1) NOT NULL DEFAULT b'1' COMMENT '是否可见',
  `keep_alive` bit(1) NOT NULL DEFAULT b'1' COMMENT '是否缓存',
  `always_show` bit(1) NOT NULL DEFAULT b'1' COMMENT '是否总是显示',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  UNIQUE INDEX uk_tenant_navigation_active (tenant_id, parent_id, name, (IF(deleted = 0, 1, NULL))),
  PRIMARY KEY (`id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1000000000000 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '租户自定义导航';

CREATE TABLE `system_tenant_menu_config`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '菜单名称',
  `sort` int NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '#' COMMENT '菜单图标',
  `visible` bit(1) NOT NULL DEFAULT b'1' COMMENT '是否可见',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `menu_id` bigint NOT NULL COMMENT '平台菜单编号',
  UNIQUE INDEX uk_tenant_menu_config_active (tenant_id, menu_id, (IF(deleted = 0, 1, NULL))),
  PRIMARY KEY (`id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '租户菜单显示配置';

-- 后验核对。未确认数据不得开放。回退时停写，恢复同一备份和旧版应用及调度。
SELECT tenant_id, job_type, COUNT(*) AS jobs FROM infra_job GROUP BY tenant_id, job_type;
SELECT tenant_id, COUNT(*) AS clients FROM system_oauth2_client GROUP BY tenant_id;
