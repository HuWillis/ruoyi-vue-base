package com.ruoyi.system.common.constants;

import com.ruoyi.common.exception.ErrorCode;

/**
 * System 错误码枚举类。
 * <p>
 * system 系统，使用 1-002-000-000 段
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface ErrorCodeConstants {

    // ========== AUTH 模块 1-002-000-000 ==========
    /**
     * 错误码，表示登录失败，账号密码不正确。
     *
     * @since 1.0.0
     */
    ErrorCode AUTH_LOGIN_BAD_CREDENTIALS = new ErrorCode(1_002_000_000, "登录失败，账号密码不正确");
    /**
     * 错误码，表示登录失败，账号被禁用。
     *
     * @since 1.0.0
     */
    ErrorCode AUTH_LOGIN_USER_DISABLED = new ErrorCode(1_002_000_001, "登录失败，账号被禁用");
    /**
     * 错误码，表示验证码不正确，原因：…。
     *
     * @since 1.0.0
     */
    ErrorCode AUTH_LOGIN_CAPTCHA_CODE_ERROR = new ErrorCode(1_002_000_004, "验证码不正确，原因：{}");
    /**
     * 错误码，表示未绑定账号，需要进行绑定。
     *
     * @since 1.0.0
     */
    ErrorCode AUTH_THIRD_LOGIN_NOT_BIND = new ErrorCode(1_002_000_005, "未绑定账号，需要进行绑定");
    /**
     * 错误码，表示手机号不存在。
     *
     * @since 1.0.0
     */
    ErrorCode AUTH_MOBILE_NOT_EXISTS = new ErrorCode(1_002_000_007, "手机号不存在");
    /**
     * 错误码，表示验证码不正确，原因：…。
     *
     * @since 1.0.0
     */
    ErrorCode AUTH_REGISTER_CAPTCHA_CODE_ERROR = new ErrorCode(1_002_000_008, "验证码不正确，原因：{}");
    /**
     * 错误码，表示二维码已失效或领取凭证不正确，请重新扫码。
     *
     * @since 1.0.0
     */
    ErrorCode AUTH_QRCODE_INVALID = new ErrorCode(1_002_000_009, "二维码已失效或领取凭证不正确，请重新扫码");
    /**
     * 错误码，表示二维码已被其他用户确认，请重新扫码。
     *
     * @since 1.0.0
     */
    ErrorCode AUTH_QRCODE_ALREADY_CONFIRMED = new ErrorCode(1_002_000_010, "二维码已被其他用户确认，请重新扫码");

    // ========== 菜单模块 1-002-001-000 ==========
    /**
     * 错误码，表示已经存在该名字的菜单。
     *
     * @since 1.0.0
     */
    ErrorCode MENU_NAME_DUPLICATE = new ErrorCode(1_002_001_000, "已经存在该名字的菜单");
    /**
     * 错误码，表示父菜单不存在。
     *
     * @since 1.0.0
     */
    ErrorCode MENU_PARENT_NOT_EXISTS = new ErrorCode(1_002_001_001, "父菜单不存在");
    /**
     * 错误码，表示不能设置自己为父菜单。
     *
     * @since 1.0.0
     */
    ErrorCode MENU_PARENT_ERROR = new ErrorCode(1_002_001_002, "上级菜单不能选择自身或下级菜单");
    /**
     * 错误码，表示菜单不存在。
     *
     * @since 1.0.0
     */
    ErrorCode MENU_NOT_EXISTS = new ErrorCode(1_002_001_003, "菜单不存在");
    /**
     * 错误码，表示存在子菜单，无法删除。
     *
     * @since 1.0.0
     */
    ErrorCode MENU_EXISTS_CHILDREN = new ErrorCode(1_002_001_004, "存在子菜单，无法删除");
    /**
     * 错误码，表示父菜单的类型必须是目录或者菜单。
     *
     * @since 1.0.0
     */
    ErrorCode MENU_PARENT_NOT_DIR_OR_MENU = new ErrorCode(1_002_001_005, "父菜单的类型必须是目录或者菜单");
    /**
     * 错误码，表示已经存在该组件名的菜单。
     *
     * @since 1.0.0
     */
    ErrorCode MENU_COMPONENT_NAME_DUPLICATE = new ErrorCode(1_002_001_006, "已经存在该组件名的菜单");

    // ========== 角色模块 1-002-002-000 ==========
    /**
     * 错误码，表示角色不存在。
     *
     * @since 1.0.0
     */
    ErrorCode ROLE_NOT_EXISTS = new ErrorCode(1_002_002_000, "角色不存在");
    /**
     * 错误码，表示已经存在名为【…】的角色。
     *
     * @since 1.0.0
     */
    ErrorCode ROLE_NAME_DUPLICATE = new ErrorCode(1_002_002_001, "已经存在名为【{}】的角色");
    /**
     * 错误码，表示已经存在标识为【…】的角色。
     *
     * @since 1.0.0
     */
    ErrorCode ROLE_CODE_DUPLICATE = new ErrorCode(1_002_002_002, "已经存在标识为【{}】的角色");
    /**
     * 错误码，表示不能操作类型为系统内置的角色。
     *
     * @since 1.0.0
     */
    ErrorCode ROLE_CAN_NOT_UPDATE_SYSTEM_TYPE_ROLE = new ErrorCode(1_002_002_003, "不能操作类型为系统内置的角色");
    /**
     * 错误码，表示名字为【…】的角色已被禁用。
     *
     * @since 1.0.0
     */
    ErrorCode ROLE_IS_DISABLE = new ErrorCode(1_002_002_004, "名字为【{}】的角色已被禁用");
    /**
     * 错误码，表示标识【…】不能使用。
     *
     * @since 1.0.0
     */
    ErrorCode ROLE_ADMIN_CODE_ERROR = new ErrorCode(1_002_002_005, "标识【{}】不能使用");

    // ========== 用户模块 1-002-003-000 ==========
    /**
     * 错误码，表示用户账号已经存在。
     *
     * @since 1.0.0
     */
    ErrorCode USER_USERNAME_EXISTS = new ErrorCode(1_002_003_000, "用户账号已经存在");
    /**
     * 错误码，表示手机号已经存在。
     *
     * @since 1.0.0
     */
    ErrorCode USER_MOBILE_EXISTS = new ErrorCode(1_002_003_001, "手机号已经存在");
    /**
     * 错误码，表示邮箱已经存在。
     *
     * @since 1.0.0
     */
    ErrorCode USER_EMAIL_EXISTS = new ErrorCode(1_002_003_002, "邮箱已经存在");
    /**
     * 错误码，表示用户不存在。
     *
     * @since 1.0.0
     */
    ErrorCode USER_NOT_EXISTS = new ErrorCode(1_002_003_003, "用户不存在");
    /**
     * 错误码，表示导入用户数据不能为空！
     *
     * @since 1.0.0
     */
    ErrorCode USER_IMPORT_LIST_IS_EMPTY = new ErrorCode(1_002_003_004, "导入用户数据不能为空！");
    /**
     * 错误码，表示用户密码校验失败。
     *
     * @since 1.0.0
     */
    ErrorCode USER_PASSWORD_FAILED = new ErrorCode(1_002_003_005, "用户密码校验失败");
    /**
     * 错误码，表示名字为【…】的用户已被禁用。
     *
     * @since 1.0.0
     */
    ErrorCode USER_IS_DISABLE = new ErrorCode(1_002_003_006, "名字为【{}】的用户已被禁用");
    /**
     * 错误码，表示创建用户失败，原因：超过租户最大租户配额(…)！
     *
     * @since 1.0.0
     */
    ErrorCode USER_COUNT_MAX = new ErrorCode(1_002_003_008, "创建用户失败，原因：超过租户最大租户配额({})！");
    /**
     * 错误码，表示初始密码不能为空。
     *
     * @since 1.0.0
     */
    ErrorCode USER_IMPORT_INIT_PASSWORD = new ErrorCode(1_002_003_009, "请先在配置管理中设置用户导入初始密码（system.user.init-password）");
    /**
     * 错误码，表示该手机号尚未注册。
     *
     * @since 1.0.0
     */
    ErrorCode USER_MOBILE_NOT_EXISTS = new ErrorCode(1_002_003_010, "该手机号尚未注册");
    /**
     * 错误码，表示注册功能已关闭。
     *
     * @since 1.0.0
     */
    ErrorCode USER_REGISTER_DISABLED = new ErrorCode(1_002_003_011, "注册功能已关闭");
    /**
     * 错误码，表示超级管理员或租户管理员账号不能禁用。
     *
     * @since 1.0.0
     */
    ErrorCode USER_ADMIN_NOT_ALLOW_DISABLE = new ErrorCode(1_002_003_012, "超级管理员或租户管理员账号不能禁用");
    /**
     * 错误码，表示超级管理员或租户管理员账号不能删除。
     *
     * @since 1.0.0
     */
    ErrorCode USER_ADMIN_NOT_ALLOW_DELETE = new ErrorCode(1_002_003_013, "超级管理员或租户管理员账号不能删除");

    // ========== 部门模块 1-002-004-000 ==========
    /**
     * 错误码，表示已经存在该名字的部门。
     *
     * @since 1.0.0
     */
    ErrorCode DEPT_NAME_DUPLICATE = new ErrorCode(1_002_004_000, "已经存在该名字的部门");
    /**
     * 错误码，表示父级部门不存在。
     *
     * @since 1.0.0
     */
    ErrorCode DEPT_PARENT_NOT_EXITS = new ErrorCode(1_002_004_001,"父级部门不存在");
    /**
     * 错误码，表示当前部门不存在。
     *
     * @since 1.0.0
     */
    ErrorCode DEPT_NOT_FOUND = new ErrorCode(1_002_004_002, "当前部门不存在");
    /**
     * 错误码，表示存在子部门，无法删除。
     *
     * @since 1.0.0
     */
    ErrorCode DEPT_EXITS_CHILDREN = new ErrorCode(1_002_004_003, "存在子部门，无法删除");
    /**
     * 错误码，表示不能设置自己为父部门。
     *
     * @since 1.0.0
     */
    ErrorCode DEPT_PARENT_ERROR = new ErrorCode(1_002_004_004, "不能设置自己为父部门");
    /**
     * 错误码，表示部门(…)不处于开启状态，不允许选择。
     *
     * @since 1.0.0
     */
    ErrorCode DEPT_NOT_ENABLE = new ErrorCode(1_002_004_006, "部门({})不处于开启状态，不允许选择");
    /**
     * 错误码，表示不能设置自己的子部门为父部门。
     *
     * @since 1.0.0
     */
    ErrorCode DEPT_PARENT_IS_CHILD = new ErrorCode(1_002_004_007, "不能设置自己的子部门为父部门");
    /**
     * 错误码，表示部门(…)不在数据权限范围内，禁止操作。
     *
     * @since 1.0.0
     */
    ErrorCode DEPT_NOT_IN_SCOPE = new ErrorCode(1_002_004_008, "部门({})不在数据权限范围内，禁止操作");

    // ========== 岗位模块 1-002-005-000 ==========
    /**
     * 错误码，表示当前岗位不存在。
     *
     * @since 1.0.0
     */
    ErrorCode POST_NOT_FOUND = new ErrorCode(1_002_005_000, "当前岗位不存在");
    /**
     * 错误码，表示岗位(…) 不处于开启状态，不允许选择。
     *
     * @since 1.0.0
     */
    ErrorCode POST_NOT_ENABLE = new ErrorCode(1_002_005_001, "岗位({}) 不处于开启状态，不允许选择");
    /**
     * 错误码，表示已经存在该名字的岗位。
     *
     * @since 1.0.0
     */
    ErrorCode POST_NAME_DUPLICATE = new ErrorCode(1_002_005_002, "已经存在该名字的岗位");
    /**
     * 错误码，表示已经存在该标识的岗位。
     *
     * @since 1.0.0
     */
    ErrorCode POST_CODE_DUPLICATE = new ErrorCode(1_002_005_003, "已经存在该标识的岗位");

    // ========== 字典类型 1-002-006-000 ==========
    /**
     * 错误码，表示当前字典类型不存在。
     *
     * @since 1.0.0
     */
    ErrorCode DICT_TYPE_NOT_EXISTS = new ErrorCode(1_002_006_001, "当前字典类型不存在");
    /**
     * 错误码，表示字典类型不处于开启状态，不允许选择。
     *
     * @since 1.0.0
     */
    ErrorCode DICT_TYPE_NOT_ENABLE = new ErrorCode(1_002_006_002, "字典类型不处于开启状态，不允许选择");
    /**
     * 错误码，表示已经存在该名字的字典类型。
     *
     * @since 1.0.0
     */
    ErrorCode DICT_TYPE_NAME_DUPLICATE = new ErrorCode(1_002_006_003, "已经存在该名字的字典类型");
    /**
     * 错误码，表示已经存在该类型的字典类型。
     *
     * @since 1.0.0
     */
    ErrorCode DICT_TYPE_TYPE_DUPLICATE = new ErrorCode(1_002_006_004, "已经存在该类型的字典类型");
    /**
     * 错误码，表示无法删除，该字典类型还有字典数据。
     *
     * @since 1.0.0
     */
    ErrorCode DICT_TYPE_HAS_CHILDREN = new ErrorCode(1_002_006_005, "无法删除，该字典类型还有字典数据");

    // ========== 字典数据 1-002-007-000 ==========
    /**
     * 错误码，表示当前字典数据不存在。
     *
     * @since 1.0.0
     */
    ErrorCode DICT_DATA_NOT_EXISTS = new ErrorCode(1_002_007_001, "当前字典数据不存在");
    /**
     * 错误码，表示字典数据(…)不处于开启状态，不允许选择。
     *
     * @since 1.0.0
     */
    ErrorCode DICT_DATA_NOT_ENABLE = new ErrorCode(1_002_007_002, "字典数据({})不处于开启状态，不允许选择");
    /**
     * 错误码，表示已经存在该值的字典数据。
     *
     * @since 1.0.0
     */
    /** 保护字典类型及字典键值的原有语义。 */
    ErrorCode DICT_CODE_READ_ONLY = new ErrorCode(1_002_007_004, "不可变更字典编码，内置项仅支持调整展示");
    /** 导入时同名标签无法确定唯一编码。 */
    ErrorCode DICT_LABEL_AMBIGUOUS = new ErrorCode(1_002_007_005, "字典标签对应多个编码，请检查启用项和历史项");
    /** 同一标准项的展示设置被另一个请求新建或恢复。 */
    ErrorCode DICT_DISPLAY_CONFLICT = new ErrorCode(1_002_007_006, "字典展示设置已变化，请刷新后重试");
    ErrorCode DICT_DATA_VALUE_DUPLICATE = new ErrorCode(1_002_007_003, "已经存在该值的字典数据");

    // ========== 通知公告 1-002-008-000 ==========
    /**
     * 错误码，表示当前通知公告不存在。
     *
     * @since 1.0.0
     */
    ErrorCode NOTICE_NOT_FOUND = new ErrorCode(1_002_008_001, "当前通知公告不存在");

    // ========== 短信渠道 1-002-011-000 ==========
    /**
     * 错误码，表示短信渠道不存在。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_CHANNEL_NOT_EXISTS = new ErrorCode(1_002_011_000, "短信渠道不存在");
    /**
     * 错误码，表示短信渠道不处于开启状态，不允许选择。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_CHANNEL_DISABLE = new ErrorCode(1_002_011_001, "短信渠道不处于开启状态，不允许选择");
    /**
     * 错误码，表示无法删除，该短信渠道还有短信模板。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_CHANNEL_HAS_CHILDREN = new ErrorCode(1_002_011_002, "无法删除，该短信渠道还有短信模板");

    // ========== 短信模板 1-002-012-000 ==========
    /**
     * 错误码，表示短信模板不存在。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_TEMPLATE_NOT_EXISTS = new ErrorCode(1_002_012_000, "短信模板不存在");
    /**
     * 错误码，表示已经存在编码为【…】的短信模板。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_TEMPLATE_CODE_DUPLICATE = new ErrorCode(1_002_012_001, "已经存在编码为【{}】的短信模板");
    /**
     * 错误码，表示短信 API 模板调用失败，原因是：…。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_TEMPLATE_API_ERROR = new ErrorCode(1_002_012_002, "短信 API 模板调用失败，原因是：{}");
    /**
     * 错误码，表示短信 API 模版无法使用，原因：审批中。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_TEMPLATE_API_AUDIT_CHECKING = new ErrorCode(1_002_012_003, "短信 API 模版无法使用，原因：审批中");
    /**
     * 错误码，表示短信 API 模版无法使用，原因：审批不通过，…。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_TEMPLATE_API_AUDIT_FAIL = new ErrorCode(1_002_012_004, "短信 API 模版无法使用，原因：审批不通过，{}");
    /**
     * 错误码，表示短信 API 模版无法使用，原因：模版不存在。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_TEMPLATE_API_NOT_FOUND = new ErrorCode(1_002_012_005, "短信 API 模版无法使用，原因：模版不存在");

    // ========== 短信发送 1-002-013-000 ==========
    /**
     * 错误码，表示手机号不存在。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_SEND_MOBILE_NOT_EXISTS = new ErrorCode(1_002_013_000, "手机号不存在");
    /**
     * 错误码，表示模板参数(…)缺失。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_SEND_MOBILE_TEMPLATE_PARAM_MISS = new ErrorCode(1_002_013_001, "模板参数({})缺失");
    /**
     * 错误码，表示短信模板不存在。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_SEND_TEMPLATE_NOT_EXISTS = new ErrorCode(1_002_013_002, "短信模板不存在");

    // ========== 短信验证码 1-002-014-000 ==========
    /**
     * 错误码，表示验证码不存在。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_CODE_NOT_FOUND = new ErrorCode(1_002_014_000, "验证码不存在");
    /**
     * 错误码，表示验证码已过期。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_CODE_EXPIRED = new ErrorCode(1_002_014_001, "验证码已过期");
    /**
     * 错误码，表示验证码已使用。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_CODE_USED = new ErrorCode(1_002_014_002, "验证码已使用");
    /**
     * 错误码，表示超过每日短信发送数量。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_CODE_EXCEED_SEND_MAXIMUM_QUANTITY_PER_DAY = new ErrorCode(1_002_014_004, "超过每日短信发送数量");
    /**
     * 错误码，表示短信发送过于频繁。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_CODE_SEND_TOO_FAST = new ErrorCode(1_002_014_005, "短信发送过于频繁");
    /**
     * 错误码，表示验证码错误次数过多，请重新获取。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_CODE_EXCEED_VALIDATE_MAXIMUM_QUANTITY = new ErrorCode(1_002_014_006, "验证码错误次数过多，请重新获取");
    /**
     * 错误码，表示超过当前 IP 每日短信发送数量。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_CODE_EXCEED_SEND_MAXIMUM_QUANTITY_PER_IP_PER_DAY = new ErrorCode(1_002_014_007, "超过当前 IP 每日短信发送数量");
    /**
     * 错误码，表示超过当前 IP 每小时短信发送数量。
     *
     * @since 1.0.0
     */
    ErrorCode SMS_CODE_EXCEED_SEND_MAXIMUM_QUANTITY_PER_IP_PER_HOUR = new ErrorCode(1_002_014_008, "超过当前 IP 每小时短信发送数量");

    // ========== 租户信息 1-002-015-000 ==========
    /**
     * 错误码，表示租户不存在。
     *
     * @since 1.0.0
     */
    ErrorCode TENANT_NOT_EXISTS = new ErrorCode(1_002_015_000, "租户不存在");
    /**
     * 错误码，表示名字为【…】的租户已被禁用。
     *
     * @since 1.0.0
     */
    ErrorCode TENANT_DISABLE = new ErrorCode(1_002_015_001, "名字为【{}】的租户已被禁用");
    /**
     * 错误码，表示名字为【…】的租户已过期。
     *
     * @since 1.0.0
     */
    ErrorCode TENANT_EXPIRE = new ErrorCode(1_002_015_002, "名字为【{}】的租户已过期");
    /**
     * 错误码，表示系统租户不能进行修改、删除等操作！
     *
     * @since 1.0.0
     */
    ErrorCode TENANT_CAN_NOT_UPDATE_SYSTEM = new ErrorCode(1_002_015_003, "系统租户不能进行修改、删除等操作！");
    /**
     * 错误码，表示名字为【…】的租户已存在。
     *
     * @since 1.0.0
     */
    ErrorCode TENANT_NAME_DUPLICATE = new ErrorCode(1_002_015_004, "名字为【{}】的租户已存在");
    /**
     * 错误码，表示域名为【…】的租户已存在。
     *
     * @since 1.0.0
     */
    ErrorCode TENANT_WEBSITE_DUPLICATE = new ErrorCode(1_002_015_005, "域名为【{}】的租户已存在");

    // ========== 租户套餐 1-002-016-000 ==========
    /**
     * 错误码，表示租户套餐不存在。
     *
     * @since 1.0.0
     */
    ErrorCode TENANT_PACKAGE_NOT_EXISTS = new ErrorCode(1_002_016_000, "租户套餐不存在");
    /**
     * 错误码，表示租户正在使用该套餐，请给租户重新设置套餐后再尝试删除。
     *
     * @since 1.0.0
     */
    ErrorCode TENANT_PACKAGE_USED = new ErrorCode(1_002_016_001, "租户正在使用该套餐，请给租户重新设置套餐后再尝试删除");
    /**
     * 错误码，表示名字为【…】的租户套餐已被禁用。
     *
     * @since 1.0.0
     */
    ErrorCode TENANT_PACKAGE_DISABLE = new ErrorCode(1_002_016_002, "名字为【{}】的租户套餐已被禁用");
    /**
     * 错误码，表示已经存在该名字的租户套餐。
     *
     * @since 1.0.0
     */
    ErrorCode TENANT_PACKAGE_NAME_DUPLICATE = new ErrorCode(1_002_016_003, "已经存在该名字的租户套餐");

    // ========== 社交用户 1-002-018-000 ==========
    /**
     * 错误码，表示社交授权失败，原因是：…。
     *
     * @since 1.0.0
     */
    ErrorCode SOCIAL_USER_AUTH_FAILURE = new ErrorCode(1_002_018_000, "社交授权失败，原因是：{}");
    /**
     * 错误码，表示社交授权失败，找不到对应的用户。
     *
     * @since 1.0.0
     */
    ErrorCode SOCIAL_USER_NOT_FOUND = new ErrorCode(1_002_018_001, "社交授权失败，找不到对应的用户");

    /**
     * 错误码，表示获得手机号失败。
     *
     * @since 1.0.0
     */
    ErrorCode SOCIAL_CLIENT_WEIXIN_MINI_APP_PHONE_CODE_ERROR = new ErrorCode(1_002_018_200, "获得手机号失败");
    /**
     * 错误码，表示获得小程序码失败。
     *
     * @since 1.0.0
     */
    ErrorCode SOCIAL_CLIENT_WEIXIN_MINI_APP_QRCODE_ERROR = new ErrorCode(1_002_018_201, "获得小程序码失败");
    /**
     * 错误码，表示获得小程序订阅消息模版失败。
     *
     * @since 1.0.0
     */
    ErrorCode SOCIAL_CLIENT_WEIXIN_MINI_APP_SUBSCRIBE_TEMPLATE_ERROR = new ErrorCode(1_002_018_202, "获得小程序订阅消息模版失败");
    /**
     * 错误码，表示发送小程序订阅消息失败。
     *
     * @since 1.0.0
     */
    ErrorCode SOCIAL_CLIENT_WEIXIN_MINI_APP_SUBSCRIBE_MESSAGE_ERROR = new ErrorCode(1_002_018_203, "发送小程序订阅消息失败");
    /**
     * 错误码，表示社交客户端不存在。
     *
     * @since 1.0.0
     */
    ErrorCode SOCIAL_CLIENT_NOT_EXISTS = new ErrorCode(1_002_018_210, "社交客户端不存在");
    /**
     * 错误码，表示社交客户端已存在配置。
     *
     * @since 1.0.0
     */
    ErrorCode SOCIAL_CLIENT_UNIQUE = new ErrorCode(1_002_018_211, "社交客户端已存在配置");

    // ========== OAuth2 客户端 1-002-020-000 =========
    /**
     * 错误码，表示OAuth2 客户端不存在。
     *
     * @since 1.0.0
     */
    ErrorCode OAUTH2_CLIENT_NOT_EXISTS = new ErrorCode(1_002_020_000, "OAuth2 客户端不存在");
    /**
     * 错误码，表示OAuth2 客户端编号已存在。
     *
     * @since 1.0.0
     */
    ErrorCode OAUTH2_CLIENT_EXISTS = new ErrorCode(1_002_020_001, "OAuth2 客户端编号已存在");
    /**
     * 错误码，表示OAuth2 客户端已禁用。
     *
     * @since 1.0.0
     */
    ErrorCode OAUTH2_CLIENT_DISABLE = new ErrorCode(1_002_020_002, "OAuth2 客户端已禁用");
    /**
     * 错误码，表示不支持该授权类型。
     *
     * @since 1.0.0
     */
    ErrorCode OAUTH2_CLIENT_AUTHORIZED_GRANT_TYPE_NOT_EXISTS = new ErrorCode(1_002_020_003, "不支持该授权类型");
    /**
     * 错误码，表示授权范围过大。
     *
     * @since 1.0.0
     */
    ErrorCode OAUTH2_CLIENT_SCOPE_OVER = new ErrorCode(1_002_020_004, "授权范围过大");
    /**
     * 错误码，表示无效 redirect_uri: …。
     *
     * @since 1.0.0
     */
    ErrorCode OAUTH2_CLIENT_REDIRECT_URI_NOT_MATCH = new ErrorCode(1_002_020_005, "无效 redirect_uri: {}");
    /**
     * 错误码，表示无效 client_secret: …。
     *
     * @since 1.0.0
     */
    ErrorCode OAUTH2_CLIENT_CLIENT_SECRET_ERROR = new ErrorCode(1_002_020_006, "无效 client_secret: {}");

    // ========== OAuth2 授权 1-002-021-000 =========
    /**
     * 错误码，表示client_id 不匹配。
     *
     * @since 1.0.0
     */
    ErrorCode OAUTH2_GRANT_CLIENT_ID_MISMATCH = new ErrorCode(1_002_021_000, "client_id 不匹配");
    /**
     * 错误码，表示redirect_uri 不匹配。
     *
     * @since 1.0.0
     */
    ErrorCode OAUTH2_GRANT_REDIRECT_URI_MISMATCH = new ErrorCode(1_002_021_001, "redirect_uri 不匹配");
    /**
     * 错误码，表示state 不匹配。
     *
     * @since 1.0.0
     */
    ErrorCode OAUTH2_GRANT_STATE_MISMATCH = new ErrorCode(1_002_021_002, "state 不匹配");

    // ========== OAuth2 授权 1-002-022-000 =========
    /**
     * 错误码，表示code 不存在。
     *
     * @since 1.0.0
     */
    ErrorCode OAUTH2_CODE_NOT_EXISTS = new ErrorCode(1_002_022_000, "code 不存在");
    /**
     * 错误码，表示code 已过期。
     *
     * @since 1.0.0
     */
    ErrorCode OAUTH2_CODE_EXPIRE = new ErrorCode(1_002_022_001, "code 已过期");

    // ========== 邮箱账号 1-002-023-000 ==========
    /**
     * 错误码，表示邮箱账号不存在。
     *
     * @since 1.0.0
     */
    ErrorCode MAIL_ACCOUNT_NOT_EXISTS = new ErrorCode(1_002_023_000, "邮箱账号不存在");
    /**
     * 错误码，表示无法删除，该邮箱账号还有邮件模板。
     *
     * @since 1.0.0
     */
    ErrorCode MAIL_ACCOUNT_RELATE_TEMPLATE_EXISTS = new ErrorCode(1_002_023_001, "无法删除，该邮箱账号还有邮件模板");

    // ========== 邮件模版 1-002-024-000 ==========
    /**
     * 错误码，表示邮件模版不存在。
     *
     * @since 1.0.0
     */
    ErrorCode MAIL_TEMPLATE_NOT_EXISTS = new ErrorCode(1_002_024_000, "邮件模版不存在");
    /**
     * 错误码，表示邮件模版 code(…) 已存在。
     *
     * @since 1.0.0
     */
    ErrorCode MAIL_TEMPLATE_CODE_EXISTS = new ErrorCode(1_002_024_001, "邮件模版 code({}) 已存在");

    // ========== 邮件发送 1-002-025-000 ==========
    /**
     * 错误码，表示模板参数(…)缺失。
     *
     * @since 1.0.0
     */
    ErrorCode MAIL_SEND_TEMPLATE_PARAM_MISS = new ErrorCode(1_002_025_000, "模板参数({})缺失");
    /**
     * 错误码，表示邮箱不存在。
     *
     * @since 1.0.0
     */
    ErrorCode MAIL_SEND_MAIL_NOT_EXISTS = new ErrorCode(1_002_025_001, "邮箱不存在");

    // ========== 站内信模版 1-002-026-000 ==========
    /**
     * 错误码，表示站内信模版不存在。
     *
     * @since 1.0.0
     */
    ErrorCode NOTIFY_TEMPLATE_NOT_EXISTS = new ErrorCode(1_002_026_000, "站内信模版不存在");
    /**
     * 错误码，表示已经存在编码为【…】的站内信模板。
     *
     * @since 1.0.0
     */
    ErrorCode NOTIFY_TEMPLATE_CODE_DUPLICATE = new ErrorCode(1_002_026_001, "已经存在编码为【{}】的站内信模板");

    // ========== 站内信模版 1-002-027-000 ==========

    // ========== 站内信发送 1-002-028-000 ==========
    /**
     * 错误码，表示模板参数(…)缺失。
     *
     * @since 1.0.0
     */
    ErrorCode NOTIFY_SEND_TEMPLATE_PARAM_MISS = new ErrorCode(1_002_028_000, "模板参数({})缺失");

}
