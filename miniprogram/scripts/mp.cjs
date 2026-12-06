/**
 * 跨平台 uni-app 小程序构建脚本。
 * 项目源码在 miniprogram 根目录（不是 src），因此显式设置 UNI_INPUT_DIR。
 *
 *   node scripts/mp.cjs build   # 生产构建，输出 dist/build/mp-weixin
 *   node scripts/mp.cjs dev     # 开发监听
 */
const path = require('path')
const { spawnSync } = require('child_process')

const root = path.resolve(__dirname, '..')
const mode = process.argv[2] === 'dev' ? 'dev' : 'build'
const cli = path.join(root, 'node_modules', '@dcloudio', 'vite-plugin-uni', 'bin', 'uni.js')

const args = mode === 'dev' ? ['-p', 'mp-weixin'] : ['build', '-p', 'mp-weixin']
const result = spawnSync(process.execPath, [cli, ...args], {
  cwd: root,
  stdio: 'inherit',
  env: {
    ...process.env,
    UNI_INPUT_DIR: root,
    UNI_OUTPUT_DIR: path.join(root, 'dist', mode === 'dev' ? 'dev' : 'build', 'mp-weixin')
  }
})

process.exit(result.status === null ? 1 : result.status)
