/**
 * 汇集 TypeScript 编译产物与原生资源，缺少已注册页面时构建失败。
 *
 * @author HuWillis
 * @since 1.0.0
 */
import { cpSync, readFileSync, rmSync, statSync } from 'node:fs'
import { execFileSync } from 'node:child_process'
import { fileURLToPath } from 'node:url'
import { createRequire } from 'node:module'

const root = fileURLToPath(new URL('.', import.meta.url))
const require = createRequire(import.meta.url)
process.chdir(root)
rmSync('dist', { recursive: true, force: true })
execFileSync(process.execPath, [require.resolve('typescript/bin/tsc')], { stdio: 'inherit' })
cpSync('src', 'dist', {
  recursive: true,
  filter: (source) =>
    statSync(source).isDirectory() || /\.(json|wxml|wxss|png|jpg|svg)$/.test(source)
})

const { pages } = JSON.parse(readFileSync('dist/app.json', 'utf8'))
if (!Array.isArray(pages) || !pages.length) throw new Error('请在 app.json 注册首页')
for (const file of ['app.js', ...pages.flatMap((page) => [page + '.js', page + '.wxml'])]) {
  if (!statSync('dist/' + file).isFile()) throw new Error('缺少小程序文件 ' + file)
}
