/**
 * 加载对应环境的客户端参数并配置开发代理、样式注入和生产分包。
 *
 * @author HuWillis
 * @since 1.0.0
 */
import { dirname, relative, resolve } from 'path'
import type { ConfigEnv, UserConfig } from 'vite'
import { loadEnv, normalizePath } from 'vite'
import { createVitePlugins } from './build/vite'
import { exclude, include } from './build/vite/optimize'
// 以执行 Vite 的目录为根目录，统一解析别名与环境文件。
const root = process.cwd()

/**
 * 以当前项目目录为基准解析文件路径。
 *
 * @param dir - 相对项目根目录的路径
 * @returns 文件在项目中的绝对路径
 * @since 1.0.0
 */
function pathResolve(dir: string) {
  return resolve(root, '.', dir)
}

/**
 * 从当前样式文件计算Sass模块的相对导入路径。
 *
 * @param filename - 文件名
 * @param targetPath - 目标路径
 * @returns 可用于Sass导入的相对路径
 * @since 1.0.0
 */
function getRelativeScssUsePath(filename: string, targetPath: string) {
  const cleanFilename = filename.split('?')[0]
  const relativePath = normalizePath(relative(dirname(cleanFilename), targetPath))
  return relativePath.startsWith('.') ? relativePath : `./${relativePath}`
}

// https://vitejs.dev/config/
export default ({ command, mode }: ConfigEnv): UserConfig => {
  const isBuild = command === 'build'
  // 统一使用 Vite 解析后的 mode，兼容 --mode=x、--host 在前等任意参数顺序
  const env = loadEnv(mode, root) as any
  const variablesScssPath = pathResolve('src/styles/variables.scss')
  // CSS 产物目标：VITE_CSS_TARGET 为逗号分隔的目标（如 chrome87,safari14），设置时用于 CSS 转换与压缩，
  // 避免 autoprefixer 加的前缀按默认现代目标被剔除；未设置保持 Vite 默认。只影响 CSS，不代表 JS 及依赖兼容这些浏览器；无效目标构建报错
  const cssTarget = String(env.VITE_CSS_TARGET || '')
    .split(',')
    .map((item) => item.trim())
    .filter(Boolean)
  return {
    base: env.VITE_BASE_PATH,
    // 开发服务器仅监听本机，文档和管理接口请求转发到同一后端。
    server: {
      port: env.VITE_PORT,
      host: '127.0.0.1',
      open: env.VITE_OPEN === 'true',
      proxy: {
        '^/(doc.html|webjars/|v3/api-docs)': {
          target: env.VITE_PROXY_TARGET || 'http://127.0.0.1:48080',
          changeOrigin: true
        },
        '^/infra/(ws|sse)(/|[?]|$)': {
          target: env.VITE_PROXY_TARGET || 'http://127.0.0.1:48080',
          changeOrigin: true,
          ws: true
        },
        '/admin-api': {
          target: env.VITE_PROXY_TARGET || 'http://127.0.0.1:48080',
          changeOrigin: true,
          ws: true
        }
      }
    },
    // 插件按构建环境选择，注册顺序由 build/vite 统一管理。
    plugins: createVitePlugins(isBuild, env),
    css: {
      lightningcss: {
        // 压缩时兼容旧样式表中的星号前缀声明。
        errorRecovery: true
      },
      preprocessorOptions: {
        scss: {
          /**
           * 为样式入口注入共享变量。
           *
           * @param source - 来源对象
           * @param filename - 文件名
           * @returns 补充共享依赖的样式源码
           * @since 1.0.0
           */
          additionalData: (source: string, filename: string) => {
            const normalizedFilename = normalizePath(filename)
            // Windows 下更容易触发重复注入：定义或显式转导变量的文件，不能再次注入同一个
            // `@use ... as *`，否则 Sass 会报 duplicate global variables。
            if (
              normalizedFilename.endsWith('/src/styles/variables.scss') ||
              normalizedFilename.endsWith('/src/styles/global.module.scss')
            ) {
              return source
            }
            return `@use "${getRelativeScssUsePath(filename, variablesScssPath)}" as *;\n${source}`
          },
          api: 'modern-compiler'
        }
      }
    },
    // 使用 Vite 默认的 resolve.extensions；样式文件导入需带扩展名
    resolve: {
      alias: [
        {
          find: /@\//,
          replacement: `${pathResolve('src')}/`
        }
      ]
    },
    build: {
      chunkSizeWarningLimit: 2000,
      minify: 'oxc',
      outDir: env.VITE_OUT_DIR || 'dist',
      reportCompressedSize: false,
      // 开启时生成独立的 .map 文件
      sourcemap: env.VITE_SOURCEMAP === 'true',
      // CSS 分包开关：未配置时保持现有按 chunk 拆分 CSS，仅 VITE_USE_CSS_SPLIT=false 时合并为单个 CSS 文件
      cssCodeSplit: env.VITE_USE_CSS_SPLIT !== 'false',
      ...(cssTarget.length ? { cssTarget } : {}),
      // Vite 8 中 rollupOptions 是 rolldownOptions 的弃用别名
      rolldownOptions: {
        output: {
          minify: {
            compress: {
              dropDebugger: env.VITE_DROP_DEBUGGER === 'true',
              dropConsole: env.VITE_DROP_CONSOLE === 'true'
            }
          },
          codeSplitting: {
            // 目标：ECharts、表单渲染/设计器等重库随使用它们的页面加载，避免阻塞不使用它们的页面；
            // vendor-initial 只减少入口已静态依赖的第三方包的请求碎片，并不是把异步重库合进入口
            groups: [
              // ECharts 及其渲染引擎 zrender 各自独立成 chunk。priority 高于 vendor-initial，避免被其兜底规则吞掉；
              // includeDependenciesRecursively 只对这两组关闭，防止 echarts 组把依赖 zrender 一并收入，vendor-initial 仍保持默认行为
              {
                name: 'zrender',
                test: /node_modules[\\/]zrender[\\/]/,
                priority: 10,
                includeDependenciesRecursively: false
              },
              {
                name: 'echarts',
                test: /node_modules[\\/]echarts[\\/]/,
                priority: 10,
                includeDependenciesRecursively: false
              },
              { name: 'vendor-initial', test: /node_modules[\\/]/, tags: ['$initial'] } // 仅合并入口静态依赖链上的第三方模块，避免 Element Plus 等被拆成大量小文件；路由异步依赖不受影响
            ]
          }
        }
      }
    },
    optimizeDeps: { include, exclude }
  }
}
