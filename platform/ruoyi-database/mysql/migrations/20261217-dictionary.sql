-- RuoYi Vue Base 1.0.0，MySQL 8.0.16+，租户隔离及业务主键迁移之后、首次启用枚举字典之前执行一次。
-- 演练后停写、备份数据库和旧构建，使用同一连接，遇错即停，禁止 --force。临时表只在本次连接中存在。
-- 前置检查失败时核实自定义类型、编码或停用配置，不能直接覆盖。DDL 隐式提交，之后异常需恢复备份。
-- @since 1.0.0

-- 与原始初始化脚本保持相同字符集，避免默认客户端将中文快照转码。
SET NAMES utf8mb4;

-- 锁定旧版随包发布的类型名称和备注，不能把某个租户或已修改的平台数据当作标准值。
CREATE TEMPORARY TABLE old_dict_types (
    code varchar(100) PRIMARY KEY, title varchar(100), note varchar(500)
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 旧版有 33 个标准类型行，菜单类型和数据范围原来只有数据行。
INSERT INTO old_dict_types VALUES
('system_user_sex', '用户性别', NULL),
('infra_config_type', '参数类型', NULL),
('system_notice_type', '通知类型', NULL),
('infra_operate_type', '操作类型', NULL),
('common_status', '系统状态', NULL),
('infra_boolean_string', 'Boolean 是否类型', 'boolean 转是否'),
('system_login_result', '登陆结果', '登陆结果'),
('infra_codegen_template_type', '代码生成模板类型', NULL),
('infra_job_status', '定时任务状态', NULL),
('infra_job_log_status', '定时任务日志状态', NULL),
('infra_api_error_log_process_status', 'API 异常数据的处理状态', NULL),
('system_sms_channel_code', '短信渠道编码', NULL),
('system_sms_template_type', '短信模板的类型', NULL),
('system_sms_send_status', '短信发送状态', NULL),
('system_sms_receive_status', '短信接收状态', NULL),
('system_login_type', '登陆日志的类型', '登陆日志的类型'),
('bpm_process_instance_status', '流程实例的状态', '流程实例的状态'),
('bpm_task_status', '流程实例的结果', '流程实例的结果'),
('bpm_model_form_type', '流程的表单类型', '流程的表单类型'),
('bpm_task_candidate_strategy', '任务分配规则的类型', 'BPM 任务的候选人的策略'),
('infra_codegen_scene', '代码生成的场景枚举', '代码生成的场景枚举'),
('system_role_type', '角色类型', '角色类型'),
('infra_file_storage', '文件存储器', '文件存储器'),
('system_oauth2_grant_type', 'OAuth 2.0 授权类型', 'OAuth 2.0 授权类型（模式）'),
('system_mail_send_status', '邮件发送状态', '邮件发送状态'),
('system_notify_template_type', '站内信模版的类型', '站内信模版的类型'),
('infra_codegen_front_type', '代码生成的前端类型', ''),
('system_social_type', '社交类型', ''),
('bpm_process_listener_type', 'BPM 监听器类型', ''),
('bpm_process_listener_value_type', 'BPM 监听器值类型', ''),
('bpm_model_type', 'BPM 流程模型类型', ''),
('bpm_comment_type', '流程评论类型', 'Flowable 评论类型'),
('user_type', '用户类型', NULL),
('system_menu_type', NULL, NULL),
('system_data_scope', NULL, NULL);

-- 旧版 147 项标准数据快照，仅用于识别实际差异，流程紧急程度等动态字典不参与迁移。
CREATE TEMPORARY TABLE old_dict_items (
    code varchar(100), val varchar(100), title varchar(100), seq int, state tinyint,
    color varchar(100), css varchar(100), note varchar(500), PRIMARY KEY (code, val)
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 对照旧版原始标签、顺序、状态、颜色、样式和备注。
INSERT INTO old_dict_items VALUES
('system_user_sex', '1', '男', 1, 0, 'primary', 'A', '性别男'),
('system_user_sex', '2', '女', 2, 0, 'success', '', '性别女'),
('infra_job_status', '1', '正常', 1, 0, 'success', '', '正常状态'),
('infra_job_status', '2', '暂停', 2, 0, 'danger', '', '停用状态'),
('infra_config_type', '1', '系统内置', 1, 0, 'danger', '', '参数类型 - 系统内置'),
('infra_config_type', '2', '自定义', 2, 0, 'primary', '', '参数类型 - 自定义'),
('system_notice_type', '1', '通知', 1, 0, 'success', '', '通知'),
('system_notice_type', '2', '公告', 2, 0, 'info', '', '公告'),
('infra_operate_type', '0', '其它', 0, 0, 'default', '', '其它操作'),
('infra_operate_type', '1', '查询', 1, 0, 'info', '', '查询操作'),
('infra_operate_type', '2', '新增', 2, 0, 'primary', '', '新增操作'),
('infra_operate_type', '3', '修改', 3, 0, 'warning', '', '修改操作'),
('infra_operate_type', '4', '删除', 4, 0, 'danger', '', '删除操作'),
('infra_operate_type', '5', '导出', 5, 0, 'default', '', '导出操作'),
('infra_operate_type', '6', '导入', 6, 0, 'default', '', '导入操作'),
('common_status', '0', '开启', 1, 0, 'primary', '', '开启状态'),
('common_status', '1', '关闭', 2, 0, 'info', '', '关闭状态'),
('system_menu_type', '1', '目录', 1, 0, '', '', '目录'),
('system_menu_type', '2', '菜单', 2, 0, '', '', '菜单'),
('system_menu_type', '3', '按钮', 3, 0, '', '', '按钮'),
('system_role_type', '1', '内置', 1, 0, 'danger', '', '内置角色'),
('system_role_type', '2', '自定义', 2, 0, 'primary', '', '自定义角色'),
('system_data_scope', '1', '全部数据权限', 1, 0, '', '', '全部数据权限'),
('system_data_scope', '2', '指定部门数据权限', 2, 0, '', '', '指定部门数据权限'),
('system_data_scope', '3', '本部门数据权限', 3, 0, '', '', '本部门数据权限'),
('system_data_scope', '4', '本部门及以下数据权限', 4, 0, '', '', '本部门及以下数据权限'),
('system_data_scope', '5', '仅本人数据权限', 5, 0, '', '', '仅本人数据权限'),
('system_login_result', '0', '成功', 0, 0, 'success', '', '登陆结果 - 成功'),
('system_login_result', '10', '账号或密码不正确', 10, 0, 'primary', '', '登陆结果 - 账号或密码不正确'),
('system_login_result', '20', '用户被禁用', 20, 0, 'warning', '', '登陆结果 - 用户被禁用'),
('system_login_result', '30', '验证码不存在', 30, 0, 'info', '', '登陆结果 - 验证码不存在'),
('system_login_result', '31', '验证码不正确', 31, 0, 'info', '', '登陆结果 - 验证码不正确'),
('system_login_result', '100', '未知异常', 100, 0, 'danger', '', '登陆结果 - 未知异常'),
('infra_boolean_string', 'true', '是', 1, 0, 'danger', '', 'Boolean 是否类型 - 是'),
('infra_boolean_string', 'false', '否', 1, 0, 'info', '', 'Boolean 是否类型 - 否'),
('infra_codegen_template_type', '1', '单表（增删改查）', 1, 0, '', '', NULL),
('infra_codegen_template_type', '2', '树表（增删改查）', 2, 0, '', '', NULL),
('infra_job_status', '0', '初始化中', 0, 0, 'primary', '', NULL),
('infra_job_log_status', '0', '运行中', 0, 0, 'primary', '', 'RUNNING'),
('infra_job_log_status', '1', '成功', 1, 0, 'success', '', NULL),
('infra_job_log_status', '2', '失败', 2, 0, 'warning', '', '失败'),
('infra_api_error_log_process_status', '0', '未处理', 0, 0, 'primary', '', NULL),
('infra_api_error_log_process_status', '1', '已处理', 1, 0, 'success', '', NULL),
('infra_api_error_log_process_status', '2', '已忽略', 2, 0, 'danger', '', NULL),
('system_sms_channel_code', 'ALIYUN', '阿里云', 1, 0, 'primary', '', NULL),
('system_sms_template_type', '1', '验证码', 1, 0, 'warning', '', NULL),
('system_sms_template_type', '2', '通知', 2, 0, 'primary', '', NULL),
('system_sms_template_type', '3', '营销', 0, 0, 'danger', '', NULL),
('system_sms_send_status', '0', '初始化', 0, 0, 'primary', '', NULL),
('system_sms_send_status', '10', '发送成功', 1, 0, 'success', '', NULL),
('system_sms_send_status', '20', '发送失败', 2, 0, 'danger', '', NULL),
('system_sms_send_status', '30', '不发送', 3, 0, 'info', '', NULL),
('system_sms_receive_status', '0', '等待结果', 0, 0, 'primary', '', NULL),
('system_sms_receive_status', '10', '接收成功', 1, 0, 'success', '', NULL),
('system_sms_receive_status', '20', '接收失败', 2, 0, 'danger', '', NULL),
('system_sms_channel_code', 'DEBUG_DING_TALK', '调试(钉钉)', 0, 0, 'info', '', NULL),
('system_login_type', '100', '账号登录', 100, 0, 'primary', '', '账号登录'),
('system_login_type', '101', '社交登录', 101, 0, 'info', '', '社交登录'),
('system_login_type', '200', '主动登出', 200, 0, 'primary', '', '主动登出'),
('system_login_type', '202', '强制登出', 202, 0, 'danger', '', '强制退出'),
('bpm_process_instance_status', '1', '审批中', 1, 0, 'default', '', '流程实例的状态 - 进行中'),
('bpm_process_instance_status', '2', '审批通过', 2, 0, 'success', '', '流程实例的状态 - 已完成'),
('bpm_task_status', '1', '审批中', 1, 0, 'primary', '', '流程实例的结果 - 处理中'),
('bpm_task_status', '2', '审批通过', 2, 0, 'success', '', '流程实例的结果 - 通过'),
('bpm_task_status', '3', '审批不通过', 3, 0, 'danger', '', '流程实例的结果 - 不通过'),
('bpm_task_status', '4', '已取消', 4, 0, 'info', '', '流程实例的结果 - 撤销'),
('bpm_model_form_type', '10', '流程表单', 10, 0, '', '', '流程的表单类型 - 流程表单'),
('bpm_model_form_type', '20', '业务表单', 20, 0, '', '', '流程的表单类型 - 业务表单'),
('bpm_task_candidate_strategy', '10', '角色', 10, 0, 'info', '', '任务分配规则的类型 - 角色'),
('bpm_task_candidate_strategy', '20', '部门的成员', 20, 0, 'primary', '', '任务分配规则的类型 - 部门的成员'),
('bpm_task_candidate_strategy', '21', '部门的负责人', 21, 0, 'primary', '', '任务分配规则的类型 - 部门的负责人'),
('bpm_task_candidate_strategy', '30', '用户', 30, 0, 'info', '', '任务分配规则的类型 - 用户'),
('bpm_task_candidate_strategy', '40', '用户组', 40, 0, 'warning', '', '任务分配规则的类型 - 用户组'),
('bpm_task_candidate_strategy', '60', '流程表达式', 60, 0, 'danger', '', '任务分配规则的类型 - 流程表达式'),
('bpm_task_candidate_strategy', '22', '岗位', 22, 0, 'success', '', '任务分配规则的类型 - 岗位'),
('infra_codegen_scene', '1', '管理后台', 1, 0, '', '', '代码生成的场景枚举 - 管理后台'),
('infra_codegen_scene', '2', '用户 APP', 2, 0, '', '', '代码生成的场景枚举 - 用户 APP'),
('infra_file_storage', '1', '数据库', 1, 0, 'default', '', NULL),
('infra_file_storage', '10', '本地磁盘', 10, 0, 'default', '', NULL),
('infra_file_storage', '11', 'FTP 服务器', 11, 0, 'default', '', NULL),
('infra_file_storage', '12', 'SFTP 服务器', 12, 0, 'default', '', NULL),
('infra_file_storage', '20', 'S3 对象存储', 20, 0, 'default', '', NULL),
('system_login_type', '103', '短信登录', 103, 0, 'default', '', NULL),
('system_oauth2_grant_type', 'password', 'password', 1, 0, 'default', '', '密码模式'),
('system_oauth2_grant_type', 'authorization_code', 'authorization_code', 2, 0, 'primary', '', '授权码模式'),
('system_oauth2_grant_type', 'implicit', 'implicit', 3, 0, 'success', '', '简化模式'),
('system_oauth2_grant_type', 'client_credentials', 'client_credentials', 4, 0, 'default', '', '客户端模式'),
('system_oauth2_grant_type', 'refresh_token', 'refresh_token', 5, 0, 'info', '', '刷新模式'),
('system_mail_send_status', '0', '初始化', 0, 0, 'primary', '', '邮件发送状态 - 初始化\n'),
('system_mail_send_status', '10', '发送成功', 10, 0, 'success', '', '邮件发送状态 - 发送成功'),
('system_mail_send_status', '20', '发送失败', 20, 0, 'danger', '', '邮件发送状态 - 发送失败'),
('system_mail_send_status', '30', '不发送', 30, 0, 'info', '', '邮件发送状态 -  不发送'),
('system_notify_template_type', '1', '通知公告', 1, 0, 'primary', '', '站内信模版的类型 - 通知公告'),
('system_notify_template_type', '2', '系统消息', 2, 0, 'success', '', '站内信模版的类型 - 系统消息'),
('infra_codegen_front_type', '10', 'Vue2 Element UI 标准模版', 10, 0, '', '', ''),
('infra_codegen_front_type', '20', 'Vue3 Element Plus 标准模版', 20, 0, '', '', ''),
('infra_codegen_front_type', '30', 'Vben2.0 Ant Design Schema 模版', 30, 1, '', '', ''),
('system_social_type', '10', 'Gitee', 10, 0, '', '', ''),
('system_social_type', '20', '钉钉', 20, 0, '', '', ''),
('system_social_type', '30', '企业微信', 30, 0, '', '', ''),
('system_social_type', '31', '微信公众平台', 31, 0, '', '', ''),
('system_social_type', '32', '微信开放平台', 32, 0, '', '', ''),
('system_social_type', '34', '微信小程序', 34, 0, '', '', ''),
('infra_codegen_template_type', '15', '子表', 15, 0, 'default', '', ''),
('infra_codegen_template_type', '10', '主表（标准模式）', 10, 0, 'default', '', ''),
('infra_codegen_template_type', '11', '主表（ERP 模式）', 11, 0, 'default', '', ''),
('infra_codegen_template_type', '12', '主表（内嵌模式）', 12, 0, '', '', ''),
('bpm_process_instance_status', '3', '审批不通过', 3, 0, 'danger', '', ''),
('bpm_process_instance_status', '4', '已取消', 4, 0, 'warning', '', ''),
('bpm_task_status', '5', '已退回', 5, 0, 'warning', '', ''),
('bpm_task_status', '6', '委派中', 6, 0, 'primary', '', ''),
('bpm_task_status', '7', '审批通过中', 7, 0, 'success', '', ''),
('bpm_task_status', '0', '待审批', 0, 0, 'info', '', ''),
('bpm_task_candidate_strategy', '35', '发起人自选', 35, 0, '', '', ''),
('bpm_process_listener_type', 'execution', '执行监听器', 1, 0, 'primary', '', ''),
('bpm_process_listener_type', 'task', '任务监听器', 1, 0, 'success', '', ''),
('bpm_process_listener_value_type', 'class', 'Java 类', 1, 0, 'primary', '', ''),
('bpm_process_listener_value_type', 'expression', '表达式', 2, 0, 'success', '', ''),
('bpm_process_listener_value_type', 'delegateExpression', '代理表达式', 3, 0, 'info', '', ''),
('system_sms_channel_code', 'TENCENT', '腾讯云', 2, 0, '', '', ''),
('system_sms_channel_code', 'HUAWEI', '华为云', 3, 0, '', '', ''),
('bpm_model_type', '10', 'BPMN 设计器', 10, 0, 'primary', '', ''),
('bpm_model_type', '20', 'SIMPLE 设计器', 20, 0, 'success', '', ''),
('system_sms_channel_code', 'QINIU', '七牛云', 4, 0, '', '', ''),
('infra_codegen_front_type', '40', 'Vben5.0 Ant Design Schema 模版', 40, 0, '', '', NULL),
('infra_codegen_front_type', '41', 'Vben5.0 Ant Design 标准模版', 41, 0, '', '', ''),
('infra_codegen_front_type', '50', 'Vben5.0 Element Plus Schema 模版', 50, 0, '', '', ''),
('infra_codegen_front_type', '51', 'Vben5.0 Element Plus 标准模版', 51, 0, '', '', ''),
('system_social_type', '40', '支付宝小程序', 40, 0, '', '', ''),
('infra_codegen_front_type', '60', 'Admin Uniapp 移动端', 60, 0, '', '', NULL),
('infra_codegen_front_type', '42', 'Vben5.0 Antdv Next Schema 模版', 42, 0, '', '', ''),
('infra_codegen_front_type', '43', 'Vben5.0 Antdv Next 标准模版', 43, 0, '', '', ''),
('bpm_comment_type', '0', '评论', 0, 0, 'primary', '', '流程评论类型 - 评论'),
('bpm_comment_type', '1', '审批通过', 1, 0, 'success', '', '流程评论类型 - 审批通过'),
('bpm_comment_type', '2', '不通过', 2, 0, 'danger', '', '流程评论类型 - 不通过'),
('bpm_comment_type', '3', '已取消', 3, 0, 'info', '', '流程评论类型 - 已取消'),
('bpm_comment_type', '4', '退回', 4, 0, 'warning', '', '流程评论类型 - 退回'),
('bpm_comment_type', '5', '委派发起', 5, 0, 'primary', '', '流程评论类型 - 委派发起'),
('bpm_comment_type', '6', '委派完成', 6, 0, 'primary', '', '流程评论类型 - 委派完成'),
('bpm_comment_type', '7', '转派', 7, 0, 'warning', '', '流程评论类型 - 转派'),
('bpm_comment_type', '8', '加签', 8, 0, 'primary', '', '流程评论类型 - 加签'),
('bpm_comment_type', '9', '减签', 9, 0, 'info', '', '流程评论类型 - 减签'),
('bpm_task_status', '-2', '跳过', 8, 0, 'info', '', NULL),
('system_login_type', '105', '扫码登录', 105, 0, 'primary', '', NULL),
('system_social_type', '50', 'QQ', 50, 0, '', '', 'QQ 社交登录'),
('system_social_type', '60', '微博', 60, 0, '', '', '微博社交登录'),
('user_type', '2', '管理员', 1, 0, 'success', '', '后台管理用户');

-- 下列条件必须全部满足。重复执行、未升级主键、标准类型曾被修改或有编码大小写冲突时中止。
CREATE TEMPORARY TABLE dict_preflight (reason varchar(100), conflicts bigint CHECK (conflicts = 0));

-- 只允许从旧的非空结构开始迁移。
INSERT INTO dict_preflight
SELECT 'unexpected_schema', 3 - COUNT(*) FROM information_schema.columns
WHERE table_schema = DATABASE() AND is_nullable = 'NO' AND
      ((table_name = 'system_dict_data' AND column_name IN ('dict_data_id', 'label'))
       OR (table_name = 'system_dict_type' AND column_name = 'dict_type_id'));

-- 标准类型改名、停用、修改备注或与动态类型重名时，先人工核实归属。
INSERT INTO dict_preflight
SELECT 'type_conflict', COUNT(*) FROM system_dict_type t JOIN old_dict_types b ON t.type = b.code
WHERE t.deleted = 0 AND (BINARY t.type <> BINARY b.code OR b.title IS NULL OR BINARY t.name <> BINARY b.title
      OR t.status <> 0 OR NOT (BINARY t.remark <=> BINARY b.note));

-- 不允许数据库大小写折叠后相同、Java 编码却不同的记录静默合并。
INSERT INTO dict_preflight
SELECT 'code_conflict', COUNT(*) FROM system_dict_data d JOIN old_dict_types t ON d.dict_type = t.code
LEFT JOIN old_dict_items b ON d.dict_type = b.code AND d.value = b.val
WHERE d.deleted = 0 AND (BINARY d.dict_type <> BINARY t.code OR BINARY d.value <> BINARY b.val);

-- 新版枚举补齐的编码即使曾被本地使用后删除，也必须人工比对语义，避免重新解释历史数据。
INSERT INTO dict_preflight
SELECT 'new_enum_code_conflict', COUNT(*) FROM system_dict_data
WHERE (
    (dict_type = 'system_user_sex' AND value = '0')
    OR (dict_type = 'user_type' AND value = '1')
    OR (dict_type = 'system_login_type' AND value = '104')
    OR (dict_type = 'bpm_process_instance_status' AND value = '-1')
    OR (dict_type = 'bpm_task_status' AND value IN ('-1', '8'))
    OR (dict_type = 'bpm_task_candidate_strategy' AND value IN ('1', '23', '34', '36', '37', '38', '50', '51'))
    OR (dict_type = 'bpm_comment_type' AND value = '10'));

-- 曾主动删除且没有有效替代记录的标准项应先确认是否需保留停用，避免切换后意外恢复选择。
INSERT INTO dict_preflight
SELECT 'deleted_standard_item', COUNT(*) FROM system_dict_data d JOIN old_dict_items b
ON d.dict_type = b.code AND d.value = b.val
WHERE d.deleted = 1 AND NOT EXISTS (
    SELECT 1 FROM system_dict_data live WHERE live.tenant_id = d.tenant_id
    AND live.dict_type = d.dict_type AND live.value = d.value AND live.deleted = 0);

-- 核对标准类型下旧版未登记的历史数据。原行保留，只允许回显，不自动分配新语义。
SELECT d.dict_type, COUNT(*) AS extra_rows FROM system_dict_data d JOIN old_dict_types t ON d.dict_type = t.code
LEFT JOIN old_dict_items b ON d.dict_type = b.code AND d.value = b.val
WHERE d.deleted = 0 AND b.code IS NULL GROUP BY d.dict_type;

-- 核对预计处理行数。标准类型和未定制项逻辑删除，定制项仅保留差异。
SELECT COUNT(*) AS expected_types FROM system_dict_type t JOIN old_dict_types b ON t.type = b.code WHERE t.deleted = 0;
-- 按租户核对命中旧版快照的有效项总数。
SELECT tenant_id, COUNT(*) AS expected_items FROM system_dict_data d JOIN old_dict_items b
ON d.dict_type = b.code AND d.value = b.val WHERE d.deleted = 0 GROUP BY d.tenant_id;

-- NULL 代表继承标准展示，空字符串仍代表明确清空样式。动态项继续由接口校验非空。
ALTER TABLE system_dict_data
    MODIFY COLUMN `sort` int NULL DEFAULT NULL COMMENT '字典排序，NULL 继承标准配置',
    MODIFY COLUMN `label` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '字典标签，NULL 继承标准配置',
    MODIFY COLUMN `color_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '颜色类型，NULL 继承标准配置',
    MODIFY COLUMN `css_class` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'css 样式，NULL 继承标准配置';

-- 停写期间以同一事务切换字典来源。
START TRANSACTION;

-- 对匹配旧快照的有效记录逐字段比较，保留所有实际修改和原主键，停用状态继续生效。
UPDATE system_dict_data d JOIN old_dict_items b ON d.dict_type = b.code AND d.value = b.val
SET d.label = IF(BINARY d.label <=> BINARY b.title, NULL, d.label),
    d.sort = IF(d.sort = b.seq, NULL, d.sort),
    d.color_type = IF(BINARY d.color_type <=> BINARY b.color, NULL, COALESCE(d.color_type, '')),
    d.css_class = IF(BINARY d.css_class <=> BINARY b.css, NULL, COALESCE(d.css_class, '')),
    d.remark = IF(BINARY d.remark <=> BINARY b.note, NULL, d.remark)
WHERE d.deleted = 0;

-- 清理完全重复的副本，实际行数为命中快照且无任何差异的记录数。
UPDATE system_dict_data d JOIN old_dict_items b ON d.dict_type = b.code AND d.value = b.val
SET d.deleted = 1
WHERE d.deleted = 0 AND d.label IS NULL AND d.sort IS NULL AND d.color_type IS NULL
      AND d.css_class IS NULL AND d.remark IS NULL AND d.status = b.state;

-- 标准类型改由模块声明，预期为 expected_types 行。
UPDATE system_dict_type t JOIN old_dict_types b ON t.type = b.code
SET t.deleted = 1, t.deleted_time = CURRENT_TIMESTAMP WHERE t.deleted = 0;

-- 提交前确保没有有效的标准类型副本。
INSERT INTO dict_preflight
SELECT 'remaining_types', COUNT(*) FROM system_dict_type t JOIN old_dict_types b ON t.type = b.code WHERE t.deleted = 0;

-- 两张表同时生效。
COMMIT;

-- 核对剩余的定制项，按租户与升级前差异清单比对。动态项应保持原值。
SELECT d.tenant_id, COUNT(*) AS display_rows FROM system_dict_data d JOIN old_dict_items b
ON d.dict_type = b.code AND d.value = b.val WHERE d.deleted = 0 GROUP BY d.tenant_id;

-- 释放本次连接使用的旧版本快照。
DROP TEMPORARY TABLE old_dict_items, old_dict_types, dict_preflight;
