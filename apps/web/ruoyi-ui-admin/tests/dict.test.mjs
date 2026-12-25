import assert from 'node:assert/strict'
import { registerHooks } from 'node:module'
import test from 'node:test'
import { createPinia } from 'pinia'
import {
  collectFieldRules,
  collectPrintFieldRules,
  formatPrintCell,
  parseSubFormFields
} from '../src/components/FormCreate/src/utils/index.ts'

// 仅替换浏览器存储、身份与 HTTP 边界。用真实 Pinia 处理来自其他标签页的变更通知。
const revisions = new Map()
const session = new Map()
let tenant = 'A'
let fetchRows
export const CACHE_KEY = { DICT_CACHE: 'dict' }
export const useCache = () => ({ wsCache: session })
export const store = createPinia()
export const getAccessToken = () => true
export const getVisitTenantId = () => undefined
export const getTenantId = () => tenant
export const getSimpleDictDataList = () => fetchRows()
globalThis.localStorage = {
  getItem: (key) => revisions.get(key) ?? null,
  setItem: (key, value) => revisions.set(key, value)
}

const boundaries = new Set([
  '../index',
  '@/utils/auth',
  '@/hooks/web/useCache',
  '@/api/system/dict/dict.data'
])
const hooks = registerHooks({
  resolve(id, context, next) {
    if (context.parentURL?.endsWith('/store/modules/dict.ts') && boundaries.has(id)) {
      return { shortCircuit: true, url: import.meta.url }
    }
    if (id === '@/store/modules/dict' || id === '@/dict') {
      const path = id === '@/dict' ? 'dict/index' : 'store/modules/dict'
      return { shortCircuit: true, url: new URL('../src/' + path + '.ts', import.meta.url).href }
    }
    if (context.parentURL?.endsWith('/src/dict/index.ts') && id.startsWith('./')) {
      return next(id + '.ts', context)
    }
    return next(id, context)
  }
})

test.beforeEach(async () => {
  tenant = 'A'
  revisions.clear()
  session.clear()
  const { useDictStore } = await import('../src/store/modules/dict.ts')
  useDictStore(store).clearDict()
})
test.after(() => hooks.deregister())

test('同租户通知会刷新且不回发，旧响应不能覆盖新值或跨租户写入', async () => {
  const { useDictStore } = await import('../src/store/modules/dict.ts')
  const dict = useDictStore(store)
  const rows = (label) => [{ dictType: 'role', value: '1', label }]
  fetchRows = async () => rows('管理员')
  await dict.resetDict()
  const [[key, first]] = revisions
  let requests = 0
  const pending = Promise.withResolvers()
  fetchRows = () => (++requests === 1 ? pending.promise : Promise.resolve(rows('平台管理员')))
  await dict.onDictStorageChange(key + '-other')
  assert.equal(requests, 0)
  const slow = dict.onDictStorageChange(key)
  await dict.onDictStorageChange(key)
  pending.resolve(rows('已过时'))
  await slow
  assert.equal(dict.getDictItem('role', 1).label, '平台管理员')
  assert.deepEqual([...revisions], [[key, first]])

  const stale = Promise.withResolvers()
  fetchRows = () => stale.promise
  const old = dict.onDictStorageChange(key)
  tenant = 'B'
  fetchRows = async () => rows('乙租户')
  await dict.setDictMap()
  stale.resolve(rows('甲租户'))
  await old
  assert.equal(dict.getDictItem('role', 1).label, '乙租户')
  await dict.onDictStorageChange(key)
  assert.equal(dict.scope, 'B')
})

test('页面重新初始化时不使用旧版本的会话缓存', async () => {
  const { useDictStore } = await import('../src/store/modules/dict.ts')
  const dict = useDictStore(store)
  fetchRows = async () => [{ dictType: 'role', value: '1', label: '旧标签' }]
  await dict.resetDict()
  const [key] = revisions.keys()
  dict.$reset()
  revisions.set(key, '新的版本')
  fetchRows = async () => [{ dictType: 'role', value: '1', label: '新标签' }]
  await dict.setDictMap()
  assert.equal(dict.getDictItem('role', 1).label, '新标签')
})

test('刷新失败后清除旧选项，打印等待重试结果', async () => {
  const { useDictStore } = await import('../src/store/modules/dict.ts')
  const dict = useDictStore(store)
  fetchRows = async () => [{ dictType: 'role', value: '1', label: '已过时' }]
  await dict.resetDict()
  const [key] = revisions.keys()
  fetchRows = async () => {
    throw new Error('断网')
  }
  const refresh = dict.onDictStorageChange(key)
  const ready = dict.waitForDict()
  await assert.rejects(refresh, /断网/)
  assert.equal(await ready, false)
  assert.equal(dict.dictMap.size, 0)
  assert.equal(session.size, 0)
  fetchRows = async () => [{ dictType: 'role', value: '1', label: '新标签' }]
  assert.equal(await dict.waitForDict(), true)
  assert.equal(dict.getDictItem('role', 1).label, '新标签')
})

test('字典未就绪、强制刷新、请求失败和切换租户时不允许移除历史值', async () => {
  const { useDictStore } = await import('../src/store/modules/dict.ts')
  const dict = useDictStore(store)
  const pending = Promise.withResolvers()
  fetchRows = () => pending.promise
  const initial = dict.setDictMap()
  assert.equal(dict.isDictReady(), false)
  pending.resolve([{ dictType: 'role', value: '1', label: '内置' }])
  await initial
  assert.equal(dict.isDictReady(), true)
  const retry = Promise.withResolvers()
  fetchRows = () => retry.promise
  const refresh = dict.resetDict()
  assert.equal(dict.isDictReady(), false)
  retry.reject(new Error('断网'))
  await assert.rejects(refresh, /断网/)
  assert.equal(dict.isDictReady(), false)
  fetchRows = async () => []
  await dict.resetDict()
  assert.equal(dict.isDictReady(), true)
  tenant = 'B'
  assert.equal(dict.isDictReady(), false)
})

test('浏览器禁止读取跨页标识时跳过旧缓存，仍可从接口载入', async (t) => {
  const { useDictStore } = await import('../src/store/modules/dict.ts')
  const dict = useDictStore(store)
  fetchRows = async () => [{ dictType: 'role', value: '1', label: '旧标签' }]
  await dict.resetDict()
  dict.$reset()
  t.mock.method(globalThis.localStorage, 'getItem', () => {
    throw new DOMException('不可读取', 'SecurityError')
  })
  fetchRows = async () => [{ dictType: 'role', value: '1', label: '当前标签' }]
  await dict.setDictMap()
  assert.equal(dict.getDictItem('role', 1).label, '当前标签')
})

test('生成表单按 Java 整数边界筛选，停用项只参与回显', async () => {
  const { getIntDictOptions, getDictLabel } = await import('../src/utils/dict.ts')
  const { useDictStore } = await import('../src/store/modules/dict.ts')
  fetchRows = async () =>
    ['001', '-129', '-128', '127', '128', '32768', '2147483648'].map((value) => ({
      dictType: 'level',
      value,
      label: '级别' + value,
      status: value === '127' ? 1 : 0
    }))
  await useDictStore(store).resetDict()
  const values = (type, all = true) => getIntDictOptions('level', all, type).map((row) => row.value)
  assert.deepEqual(values('Byte'), [-128, 127])
  assert.deepEqual(values('Byte', false), [-128])
  assert.deepEqual(values('Short'), [-129, -128, 127, 128])
  assert.deepEqual(values('Integer'), [-129, -128, 127, 128, 32768])
  assert.equal(getDictLabel('level', 127), '级别127')
  assert.equal(getDictLabel('level', '001'), '级别001')
})

test('主表与子表分别按已提交的值打印联动字典，字符串引用不新增字段', () => {
  const linked = { field: 'priority', type: 'DictSelect' }
  const rules = [
    { field: 'flag', control: [{ rule: ['priority'] }, { rule: [{ children: [linked] }] }] }
  ]
  const group = { type: 'group', props: { rule: rules } }
  const table = { type: 'tableForm', props: { columns: [{ label: '名称', rule: rules }] } }
  const names = (fields) => fields.map((item) => item.field)
  assert.deepEqual(names(collectFieldRules(rules)), ['flag'])
  assert.deepEqual(names(collectFieldRules(rules, [], (key) => key === 'priority')), [
    'flag',
    'priority'
  ])
  assert.deepEqual(names(parseSubFormFields(group, () => false)), ['flag'])
  assert.deepEqual(names(parseSubFormFields(table, () => true)), ['flag', 'priority'])
})

test('旧表单按顶层 key 打印字典和联动项，显式 field 优先，布局内部的 key 不作字段', () => {
  const linked = { type: 'DictSelect', field: 'priority' }
  const rules = [
    { type: 'DictSelect', key: 'level' },
    { type: 'switch', key: 'flag', control: [{ rule: ['priority'] }, { rule: [linked] }] },
    { type: 'DictSelect', key: 'old', field: 'code' },
    { type: 'row', key: 'layout', children: [{ key: 'internal' }, { field: 'note' }] }
  ]
  const fields = (values) => collectPrintFieldRules(rules, values).map((rule) => rule.field)
  assert.deepEqual(fields({ priority: 0 }), ['level', 'flag', 'priority', 'code', 'note'])
  assert.deepEqual(fields({}), ['level', 'flag', 'code', 'note'])
  assert.equal(rules[0].field, undefined)
})

test('打印模板可插入旧字段和联动字段，实际打印仍只使用已提交的联动值', () => {
  const linked = { type: 'DictSelect', title: '优先级', field: 'priority' }
  const rules = [
    {
      type: 'switch',
      title: '开关',
      field: 'flag',
      control: [{ rule: [linked] }, { rule: ['priority'] }]
    },
    { type: 'DictSelect', key: 'legacy', title: '原等级' }
  ]
  const fields = (items) => items.map((item) => item.field)
  assert.deepEqual(fields(collectPrintFieldRules(rules)), ['flag', 'priority', 'legacy'])
  assert.deepEqual(fields(collectPrintFieldRules(rules, { flag: false })), ['flag', 'legacy'])
  assert.deepEqual(fields(collectPrintFieldRules(rules, { priority: 0 })), [
    'flag',
    'priority',
    'legacy'
  ])
})

test('表格的主控件保留列名，联动字段有独立标题，未提交的开关和 false 能够区分', async () => {
  const approval = { type: 'switch', title: '是否批准', field: 'approved' }
  const flag = { type: 'switch', title: '开关', field: 'flag', control: [{ rule: [approval] }] }
  const rule = { type: 'tableForm', props: { columns: [{ label: '是否审核', rule: [flag] }] } }
  const rows = [{ flag: true, approved: true }, { flag: false }, { flag: true, approved: false }]
  const columns = parseSubFormFields(rule, (name) => rows.some((row) => Object.hasOwn(row, name)))
  assert.deepEqual(
    columns.map((column) => column.title),
    ['是否审核', '是否批准']
  )
  const cells = await Promise.all(
    rows.map((row) => formatPrintCell(row, 'approved', async (value) => (value ? '是' : '否')))
  )
  assert.deepEqual(cells, ['是', '', '否'])
  assert.deepEqual(
    parseSubFormFields(rule).map((column) => column.field),
    ['flag']
  )
})

test('字典删项后原值只读回显，保留 0 和 false，移除后不再显示，不修改选项缓存', async () => {
  const { withSelectedDictValues } = await import('../src/utils/dict.ts')
  const active = [{ dictType: 'grade', value: 'A', label: '甲', status: 0 }]
  const rows = withSelectedDictValues(active, ['A', 'B', 'B', '', undefined, null, false, 0])
  assert.deepEqual(
    rows.map(({ value, label, status }) => [value, label, status]),
    [
      ['A', '甲', 0],
      ['B', 'B', 1],
      [false, 'false', 1],
      [0, '0', 1]
    ]
  )
  assert.equal(withSelectedDictValues([], 'B')[0].status, 1)
  assert.deepEqual(withSelectedDictValues(active, ['A']), active)
  assert.equal(active.length, 1)
})

test('打印表格子表单时忽略无效列配置，保留后续有效列的标题和字段', () => {
  const field = { field: 'reason', title: '事由' }
  const parse = (columns) => parseSubFormFields({ type: 'tableForm', props: { columns } })
  assert.deepEqual(parse({}), [])
  assert.deepEqual(parse([null, {}, { label: '申请原因', rule: [field] }]), [
    { field: 'reason', title: '申请原因', rule: field }
  ])
})
