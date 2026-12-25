/**
 * 树形数据的编号、父级和子节点字段映射。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface TreeHelperConfig {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: string
  /**
   * 下级节点列表。
   *
   * @since 1.0.0
   */
  children: string
  /**
   * 父节点编号。
   *
   * @since 1.0.0
   */
  pid: string
}

const DEFAULT_CONFIG: TreeHelperConfig = {
  id: 'id',
  children: 'children',
  pid: 'pid'
}
export const defaultProps = {
  children: 'children',
  label: 'name',
  value: 'id',
  isLeaf: 'leaf',
  emitPath: false // 用于 cascader 组件：在选中节点改变时，是否返回由该节点所在的各级菜单的值所组成的数组，若设置 false，则只返回该节点的值
}

/**
 * 获取配置选项。
 *
 * @param config - 配置选项
 * @returns 配置选项
 * @since 1.0.0
 */
const getConfig = (config: Partial<TreeHelperConfig>) => Object.assign({}, DEFAULT_CONFIG, config)

/**
 * 按父子关系将列表转换为树形结构。
 *
 * @typeParam T - 输入数据的类型
 * @param list - 记录列表
 * @param config - 配置选项
 * @returns 类型为 `T[]` 的结果
 * @since 1.0.0
 */
export const listToTree = <T = any>(list: any[], config: Partial<TreeHelperConfig> = {}): T[] => {
  const conf = getConfig(config) as TreeHelperConfig
  const nodeMap = new Map()
  const result: T[] = []
  const { id, children, pid } = conf

  for (const node of list) {
    node[children] = node[children] || []
    nodeMap.set(node[id], node)
  }
  for (const node of list) {
    const parent = nodeMap.get(node[pid])
    ;(parent ? parent.children : result).push(node)
  }
  return result
}

/**
 * 展开树形数据并保留节点顺序。
 *
 * @typeParam T - 输入数据的类型
 * @param tree - 树形数据
 * @param config - 配置选项
 * @returns 按遍历顺序排列的扁平节点列表
 * @since 1.0.0
 */
export const treeToList = <T = any>(tree: any, config: Partial<TreeHelperConfig> = {}): T => {
  config = getConfig(config)
  const { children } = config
  const result: any = [...tree]
  for (let i = 0; i < result.length; i++) {
    if (!result[i][children!]) continue
    result.splice(i + 1, 0, ...result[i][children!])
  }
  return result
}

/**
 * 查找当前节点。
 *
 * @typeParam T - 输入数据的类型
 * @param tree - 树形数据
 * @param func - 处理函数
 * @param config - 配置选项
 * @returns 空值
 * @since 1.0.0
 */
export const findNode = <T = any>(
  tree: any,
  func: Fn,
  config: Partial<TreeHelperConfig> = {}
): T | null => {
  config = getConfig(config)
  const { children } = config
  const list = [...tree]
  for (const node of list) {
    if (func(node)) return node
    node[children!] && list.push(...node[children!])
  }
  return null
}

/**
 * 查找全部符合条件的树节点。
 *
 * @typeParam T - 输入数据的类型
 * @param tree - 树形数据
 * @param func - 处理函数
 * @param config - 配置选项
 * @returns 处理结果
 * @since 1.0.0
 */
export const findNodeAll = <T = any>(
  tree: any,
  func: Fn,
  config: Partial<TreeHelperConfig> = {}
): T[] => {
  config = getConfig(config)
  const { children } = config
  const list = [...tree]
  const result: T[] = []
  for (const node of list) {
    func(node) && result.push(node)
    node[children!] && list.push(...node[children!])
  }
  return result
}

/**
 * 查找访问路径。
 *
 * @typeParam T - 输入数据的类型
 * @param tree - 树形数据
 * @param func - 处理函数
 * @param config - 配置选项
 * @returns 类型为 `T | T[] | null` 的结果
 * @since 1.0.0
 */
export const findPath = <T = any>(
  tree: any,
  func: Fn,
  config: Partial<TreeHelperConfig> = {}
): T | T[] | null => {
  config = getConfig(config)
  const path: T[] = []
  const list = [...tree]
  const visitedSet = new Set()
  const { children } = config
  while (list.length) {
    const node = list[0]
    if (visitedSet.has(node)) {
      path.pop()
      list.shift()
    } else {
      visitedSet.add(node)
      node[children!] && list.unshift(...node[children!])
      path.push(node)
      if (func(node)) {
        return path
      }
    }
  }
  return null
}

/**
 * 收集全部匹配节点的路径。
 *
 * @param tree - 树形数据
 * @param func - 处理函数
 * @param config - 配置选项
 * @returns 收集全部匹配节点的路径的结果
 * @since 1.0.0
 */
export const findPathAll = (tree: any, func: Fn, config: Partial<TreeHelperConfig> = {}) => {
  config = getConfig(config)
  const path: any[] = []
  const list = [...tree]
  const result: any[] = []
  const visitedSet = new Set(),
    { children } = config
  while (list.length) {
    const node = list[0]
    if (visitedSet.has(node)) {
      path.pop()
      list.shift()
    } else {
      visitedSet.add(node)
      node[children!] && list.unshift(...node[children!])
      path.push(node)
      func(node) && result.push([...path])
    }
  }
  return result
}

/**
 * 筛选匹配的节点。
 *
 * @typeParam T - 输入数据的类型
 * @param tree - 树形数据
 * @param func - 处理函数
 * @param config - 配置选项
 * @returns 记录列表
 * @since 1.0.0
 */
export const filter = <T = any>(
  tree: T[],
  func: (n: T) => boolean,
  config: Partial<TreeHelperConfig> = {}
): T[] => {
  config = getConfig(config)
  const children = config.children as string

  /**
   * 列出过滤条件。
   *
   * @param list - 记录列表
   * @returns 记录列表
   * @since 1.0.0
   */
  function listFilter(list: T[]) {
    return list
      .map((node: any) => ({ ...node }))
      .filter((node) => {
        node[children] = node[children] && listFilter(node[children])
        return func(node) || (node[children] && node[children].length)
      })
  }

  return listFilter(tree)
}

/**
 * 逐个遍历节点并调用回调。
 *
 * @typeParam T - 输入数据的类型
 * @param tree - 树形数据
 * @param func - 处理函数
 * @param config - 配置选项
 * @since 1.0.0
 */
export const forEach = <T = any>(
  tree: T[],
  func: (n: T) => any,
  config: Partial<TreeHelperConfig> = {}
): void => {
  config = getConfig(config)
  const list: any[] = [...tree]
  const { children } = config
  for (let i = 0; i < list.length; i++) {
    // func 返回true就终止遍历，避免大量节点场景下无意义循环，引起浏览器卡顿
    if (func(list[i])) {
      return
    }
    children && list[i][children] && list.splice(i + 1, 0, ...list[i][children])
  }
}

/**
 * 逐层转换树节点并保留层级关系。
 *
 * @typeParam T - 输入数据的类型
 * @param treeData - 树数据
 * @param opt - 可选配置
 * @returns 保留原层级的转换结果
 * @since 1.0.0
 */
export const treeMap = <T = any>(
  treeData: T[],
  opt: {
    /**
     * 下级节点列表。
     *
     * @since 1.0.0
     */
    children?: string
    /**
     * 转换。
     *
     * @since 1.0.0
     */
    conversion: Fn
  }
): T[] => {
  return treeData.map((item) => treeMapEach(item, opt))
}

/**
 * 转换当前节点及其下级数据。
 *
 * @param data - 当前数据项
 * @since 1.0.0
 */
export const treeMapEach = (
  data: any,
  {
    children = 'children',
    conversion
  }: {
    /**
     * 下级节点列表。
     *
     * @since 1.0.0
     */
    children?: string
    /**
     * 转换。
     *
     * @since 1.0.0
     */
    conversion: Fn
  }
) => {
  const haveChildren = Array.isArray(data[children]) && data[children].length > 0
  const conversionData = conversion(data) || {}
  if (haveChildren) {
    return {
      ...conversionData,
      [children]: data[children].map((i: number) =>
        treeMapEach(i, {
          children,
          conversion
        })
      )
    }
  } else {
    return {
      ...conversionData
    }
  }
}

/**
 * 递归遍历树结构。
 *
 * @param treeDatas - 树
 * @param callBack - 回调
 * @param parentNode - 父节点
 * @since 1.0.0
 */
export const eachTree = (treeDatas: any[], callBack: Fn, parentNode = {}) => {
  treeDatas.forEach((element) => {
    const newNode = callBack(element, parentNode) || element
    if (element.children) {
      eachTree(element.children, callBack, newNode)
    }
  })
}

/**
 * 将扁平记录组装成树。父节点未出现在当前可见范围时，子节点作为根展示。
 *
 * @param data - 已按业务顺序排列的记录
 * @param id - 编号字段名
 * @param parentId - 父编号字段名
 * @param children - 子节点字段名
 * @returns 不修改原始记录的树
 * @since 1.0.0
 */
export const handleTree = (data: any[], id?: string, parentId?: string, children?: string) =>
  buildTree(data, { id, parentId, children })

/**
 * 上级选择器保留原始节点字段。手工添加的根选项只需编号和名称。
 *
 * @typeParam T - 接口返回的节点类型
 * @since 1.0.0
 */
export type ParentOption<T = { id: EntityId; name: string }> = T & {
  /** 叶子节点不创建空数组，避免选择器显示多余的展开按钮。 */
  children?: ParentOption<T>[]
}

/**
 * 编辑菜单或部门时，父级选项排除当前节点及可见的下级分支。
 *
 * @typeParam T - 含编号和上级编号的菜单或部门
 * @param data - 接口返回的可见节点
 * @param currentId - 当前节点编号，新增时省略
 * @returns 可作为上级的节点树
 * @since 1.0.0
 */
export const parentOptions = <T extends { id: EntityId; parentId: EntityId | null }>(
  data: readonly T[],
  currentId?: EntityId
): ParentOption<T>[] => buildTree(data, { currentId })

/**
 * 两次扫描分别创建节点和连接父子关系，层级深度不占用调用栈。
 *
 * @typeParam T - 原始记录类型
 * @param data - 扁平记录
 * @param options - 字段映射和需要排除的当前节点
 * @returns 保持接口顺序的节点树
 * @since 1.0.0
 */
function buildTree<T extends object>(
  data: readonly T[],
  options: { id?: string; parentId?: string; children?: string; currentId?: EntityId }
): T[] {
  if (!Array.isArray(data)) return []
  const { id = 'id', parentId = 'parentId', children = 'children', currentId } = options
  // 仅用字符串关联父子键，保留原始长编号和小编号的类型。
  const excluded = currentId == null ? undefined : String(currentId)
  const nodes = new Map<string, T & Record<string, unknown>>()
  for (const row of data) {
    nodes.set(String(row[id]), { ...row, [children]: undefined })
  }

  const roots: T[] = []
  for (const [key, node] of nodes) {
    // 精简列表会过滤停用节点。即使当前节点缺席，也不能把它的直接下级提升为可选根。
    const parentKey = String(node[parentId])
    if (key === excluded || parentKey === excluded) continue
    const parent: Record<string, unknown> | undefined = nodes.get(parentKey)
    if (!parent) {
      roots.push(node)
      continue
    }
    const siblings = parent[children]
    if (Array.isArray(siblings)) siblings.push(node)
    else parent[children] = [node]
  }
  return roots
}

/**
 * 复制扁平记录后按父级编号组装树，子节点固定写入 children。
 *
 * @param data - 包含节点和父级编号的记录列表
 * @param id - 节点编号字段，默认使用 id
 * @param parentId - 父级编号字段，默认使用 parentId
 * @param children - 保留的兼容参数，当前实现不使用该值
 * @param rootId - 根级父编号，未指定时使用最小父编号或 0
 * @returns 由根级记录组成的树形列表
 * @since 1.0.0
 */
// @ts-ignore
export const handleTree2 = (data, id, parentId, children, rootId) => {
  id = id || 'id'
  parentId = parentId || 'parentId'
  rootId =
    rootId ||
    Math.min(
      ...data.map((item) => {
        return item[parentId]
      })
    ) ||
    0
  // 对源数据深度克隆
  const cloneData = JSON.parse(JSON.stringify(data))
  // 循环所有项
  const treeData = cloneData.filter((father) => {
    const branchArr = cloneData.filter((child) => {
      // 返回每一项的子级数组
      return father[id] === child[parentId]
    })
    branchArr.length > 0 ? (father.children = branchArr) : ''
    // 返回第一层
    return father[parentId] === rootId
  })
  return treeData !== '' ? treeData : data
}

/**
 * 校验选中的节点，是否为指定 level。
 *
 * @param tree - 要操作的树结构数据
 * @param nodeId - 需要判断在什么层级的数据
 * @param level - 检查的级别, 默认检查到二级
 * @returns true 是；false 否
 * @since 1.0.0
 */
export const checkSelectedNode = (tree: any[], nodeId: any, level = 2): boolean => {
  if (typeof tree === 'undefined' || !Array.isArray(tree) || tree.length === 0) {
    console.warn('tree must be an array')
    return false
  }

  // 校验是否是一级节点
  if (tree.some((item) => item.id === nodeId)) {
    return false
  }

  // 递归计数
  let count = 1

  /**
   * 检查树形结构中各层节点的约束。
   *
   * @param arr - 待处理的数组
   * @returns 满足条件时返回 true，否则返回 false
   * @since 1.0.0
   */
  function performAThoroughValidation(arr: any[]): boolean {
    count += 1
    for (const item of arr) {
      if (item.id === nodeId) {
        return true
      } else if (typeof item.children !== 'undefined' && item.children.length !== 0) {
        if (performAThoroughValidation(item.children)) {
          return true
        }
      }
    }
    return false
  }

  for (const item of tree) {
    count = 1
    if (performAThoroughValidation(item.children)) {
      // 找到后对比是否是期望的层级
      if (count >= level) {
        return true
      }
    }
  }

  return false
}

/**
 * 获取节点的完整结构。
 *
 * @param tree - 树数据
 * @param nodeId - 节点 id
 * @returns 获取节点的完整结构的结果
 * @since 1.0.0
 */
export const treeToString = (tree: any[], nodeId) => {
  if (typeof tree === 'undefined' || !Array.isArray(tree) || tree.length === 0) {
    console.warn('tree must be an array')
    return ''
  }
  // 校验是否是一级节点
  const node = tree.find((item) => item.id === nodeId)
  if (typeof node !== 'undefined') {
    return node.name
  }
  let str = ''

  /**
   * 检查树形结构中各层节点的约束。
   *
   * @param arr - 待处理的数组
   * @returns 条件满足时返回 true，否则返回 false
   * @since 1.0.0
   */
  function performAThoroughValidation(arr) {
    if (typeof arr === 'undefined' || !Array.isArray(arr) || arr.length === 0) {
      return false
    }
    for (const item of arr) {
      if (item.id === nodeId) {
        str += ` / ${item.name}`
        return true
      } else if (typeof item.children !== 'undefined' && item.children.length !== 0) {
        str += ` / ${item.name}`
        if (performAThoroughValidation(item.children)) {
          return true
        }
      }
    }
    return false
  }

  for (const item of tree) {
    str = `${item.name}`
    if (performAThoroughValidation(item.children)) {
      break
    }
  }
  return str
}
