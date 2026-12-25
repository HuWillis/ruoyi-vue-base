import assert from 'node:assert/strict'
import test from 'node:test'
import { handleTree, parentOptions } from '../src/utils/tree.ts'

test('父级选项排除本人及下级，仍保留可见范围内的独立分支', () => {
  const rows = [
    { id: 2, parentId: '1' },
    { id: '9007199254740993', parentId: 2 },
    { id: '9007199254740994', parentId: '9007199254740993' },
    { id: '1', parentId: 0 },
    { id: 3, parentId: 1 },
    { id: 4, parentId: 99 }
  ]
  const tree = parentOptions(rows, '2')
  assert.deepEqual(
    tree.map((row) => row.id),
    ['1', 4]
  )
  assert.deepEqual(
    tree[0].children.map((row) => row.id),
    [3]
  )
  assert.equal(parentOptions(rows, '9007199254740993')[0].children[0].children, undefined)
  assert.equal(handleTree(rows)[0].children[0].children[0].id, '9007199254740993')
  assert.equal(Object.hasOwn(rows[3], 'children'), false)
})

test('停用部门不在精简列表中时，仍排除它的下级并保留其他孤立分支', () => {
  const rows = [
    { id: '9007199254740994', parentId: '9007199254740993' },
    { id: 3, parentId: '9007199254740994' },
    { id: 4, parentId: 99 }
  ]
  assert.deepEqual(
    parentOptions(rows, '9007199254740993').map((node) => node.id),
    [4]
  )
  assert.equal(parentOptions(rows).length, 2)
})

test('扁平数据重复组装互不污染，自定义字段保持同级顺序', () => {
  const rows = [
    { key: 'root', parent: null },
    { key: 'child-2', parent: 'root' },
    { key: 'child-1', parent: 'root' }
  ]
  const first = handleTree(rows, 'key', 'parent', 'items')
  first[0].items.pop()
  const second = handleTree(rows, 'key', 'parent', 'items')
  assert.deepEqual(
    second[0].items.map((item) => item.key),
    ['child-2', 'child-1']
  )
})

test('深层树不递归，异常环路不影响其他分支', () => {
  const rows = Array.from({ length: 12000 }, (_, i) => ({ id: i + 1, parentId: i }))
  rows.push({ id: -1, parentId: -2 }, { id: -2, parentId: -1 })
  const roots = handleTree(rows)
  assert.equal(roots.length, 1)
  let tail = roots[0]
  while (tail.children) tail = tail.children[0]
  assert.equal(tail.id, 12000)
})
