import { CACHE_KEY, useCache } from '@/hooks/web/useCache'
import { hasPermission } from '@/directives/permission/hasPermi'

/**
 * 字符权限校验。
 *
 * @param permission - 待校验的权限标识
 * @returns {Boolean}
 * @since 1.0.0
 */
export function checkPermi(permission: string[]) {
  return hasPermission(permission)
}

/**
 * 角色权限校验。
 *
 * @param value - 当前取值
 * @since 1.0.0
 */
export function checkRole(value: string[]) {
  if (value && value instanceof Array && value.length > 0) {
    const { wsCache } = useCache()
    const permissionRoles = value
    const super_admin = 'super_admin'
    const userInfo = wsCache.get(CACHE_KEY.USER)
    const roles = userInfo?.roles || []
    const hasRole = roles.some((role: string) => {
      return super_admin === role || permissionRoles.includes(role)
    })
    return !!hasRole
  } else {
    // 翻译在报错时再取：模块顶层获取可能早于 setupI18n，只能拿到原样返回 key 的函数（与 hasPermi / hasRole 指令一致）
    const { t } = useI18n()
    console.error(t('permission.hasRole'))
    return false
  }
}
