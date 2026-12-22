import { SYSTEM_DICT } from './system'
import { INFRA_DICT } from './infra'
import { WORKFLOW_DICT } from './workflow'

/**
 * 管理端标准字典入口。租户动态字典直接传入实际类型编码。
 *
 * @since 1.0.0
 */
export const DICT_TYPE = { ...SYSTEM_DICT, ...INFRA_DICT, ...WORKFLOW_DICT } as const

/**
 * 保留原有 DICT_TYPE 类型引用，业务新增类型仍可直接传字符串。
 *
 * @since 1.0.0
 */
export type DICT_TYPE = (typeof DICT_TYPE)[keyof typeof DICT_TYPE]
