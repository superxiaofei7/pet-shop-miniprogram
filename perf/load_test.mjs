/**
 * 轻量并发压测脚本（仅依赖 Node 内置模块）。
 *
 * 用法：
 *   node perf/load_test.mjs browse 500 20
 *   node perf/load_test.mjs login 500
 *   node perf/load_test.mjs auth-browse 300 20
 *
 * 参数：<scenario> <concurrency> [durationSeconds]
 * 场景：browse 商品浏览 / login 同时登录 / auth-browse 登录后带 Token 浏览
 */
import http from 'node:http'
import { performance } from 'node:perf_hooks'

const BASE = process.env.BASE_URL || 'http://localhost:8080'
const scenario = process.argv[2] || 'browse'
const concurrency = Number(process.argv[3] || 200)
const duration = Number(process.argv[4] || 15)

const agent = new http.Agent({
  keepAlive: true,
  maxSockets: concurrency + 20,
  maxFreeSockets: concurrency + 20,
  timeout: 30000
})

function request(path, { method = 'GET', body, token } = {}) {
  return new Promise((resolve) => {
    const started = performance.now()
    const url = new URL(BASE + path)
    const payload = body ? JSON.stringify(body) : null
    const req = http.request(
      {
        hostname: url.hostname,
        port: url.port,
        path: url.pathname + url.search,
        method,
        agent,
        headers: {
          ...(payload ? { 'Content-Type': 'application/json', 'Content-Length': Buffer.byteLength(payload) } : {}),
          ...(token ? { Authorization: `Bearer ${token}` } : {})
        }
      },
      (res) => {
        let data = ''
        res.setEncoding('utf8')
        res.on('data', (chunk) => (data += chunk))
        res.on('end', () => {
          let code = null
          try {
            code = JSON.parse(data).code
          } catch {
            /* non-json */
          }
          resolve({
            status: res.statusCode,
            code,
            latency: performance.now() - started,
            bytes: data.length
          })
        })
      }
    )
    req.on('error', (error) =>
      resolve({ status: 0, code: null, latency: performance.now() - started, error: error.message, bytes: 0 })
    )
    req.setTimeout(30000, () => req.destroy(new Error('timeout')))
    if (payload) req.write(payload)
    req.end()
  })
}

const productIds = Array.from({ length: 12 }, (_, i) => i + 1)
function browsePath() {
  const r = Math.random()
  if (r < 0.3) return '/api/v1/home'
  if (r < 0.7) return `/api/v1/product/list?page=1&size=12&sort=${Math.random() < 0.5 ? 'default' : 'sales'}`
  if (r < 0.9) return `/api/v1/product/${productIds[Math.floor(Math.random() * productIds.length)]}`
  return '/api/v1/service/list'
}

function percentile(sorted, p) {
  if (!sorted.length) return 0
  const index = Math.min(sorted.length - 1, Math.floor((p / 100) * sorted.length))
  return sorted[index]
}

function report(name, results, wallMs) {
  const ok = results.filter((r) => r.status === 200 && (r.code === 0 || r.code === null))
  const failed = results.length - ok.length
  const latencies = ok.map((r) => r.latency).sort((a, b) => a - b)
  const avg = latencies.reduce((a, b) => a + b, 0) / (latencies.length || 1)
  const summary = {
    scenario: name,
    concurrency,
    requests: results.length,
    success: ok.length,
    failed,
    errorRate: Number(((failed / Math.max(results.length, 1)) * 100).toFixed(2)),
    wallSeconds: Number((wallMs / 1000).toFixed(2)),
    rps: Number((results.length / (wallMs / 1000)).toFixed(1)),
    latencyMs: {
      min: Number((latencies[0] || 0).toFixed(1)),
      avg: Number(avg.toFixed(1)),
      p50: Number(percentile(latencies, 50).toFixed(1)),
      p90: Number(percentile(latencies, 90).toFixed(1)),
      p95: Number(percentile(latencies, 95).toFixed(1)),
      p99: Number(percentile(latencies, 99).toFixed(1)),
      max: Number((latencies[latencies.length - 1] || 0).toFixed(1))
    },
    errors: {}
  }
  for (const r of results.filter((x) => !ok.includes(x))) {
    const key = r.error || `HTTP ${r.status} / code ${r.code}`
    summary.errors[key] = (summary.errors[key] || 0) + 1
  }
  console.log(JSON.stringify(summary, null, 2))
  return summary
}

async function warmup() {
  await Promise.all(Array.from({ length: 20 }, () => request('/api/v1/home')))
}

async function loginOnce() {
  return request('/api/v1/auth/login', {
    method: 'POST',
    body: { username: 'petuser', password: '123456' }
  })
}

async function runLoginBurst() {
  const started = performance.now()
  const tasks = Array.from({ length: concurrency }, () => loginOnce())
  const results = await Promise.all(tasks)
  return report('login-burst', results, performance.now() - started)
}

async function runBrowse(withAuth) {
  let token = null
  if (withAuth) {
    const login = await loginOnce()
    // 重新登录一次以获取响应体中的 token
    token = await new Promise((resolve, reject) => {
      const payload = JSON.stringify({ username: 'petuser', password: '123456' })
      const req = http.request(
        {
          hostname: new URL(BASE).hostname,
          port: new URL(BASE).port,
          path: '/api/v1/auth/login',
          method: 'POST',
          agent,
          headers: { 'Content-Type': 'application/json', 'Content-Length': Buffer.byteLength(payload) }
        },
        (res) => {
          let data = ''
          res.on('data', (c) => (data += c))
          res.on('end', () => {
            try {
              resolve(JSON.parse(data).data.token)
            } catch (e) {
              reject(e)
            }
          })
        }
      )
      req.on('error', reject)
      req.write(payload)
      req.end()
    })
  }

  const deadline = performance.now() + duration * 1000
  const results = []
  async function worker() {
    while (performance.now() < deadline) {
      const path = withAuth && Math.random() < 0.3 ? '/api/v1/cart/list' : browsePath()
      results.push(await request(path, { token }))
    }
  }
  const started = performance.now()
  await Promise.all(Array.from({ length: concurrency }, worker))
  return report(withAuth ? 'auth-browse' : 'browse', results, performance.now() - started)
}

async function main() {
  await warmup()
  console.log(`# target=${BASE} concurrency=${concurrency} duration=${duration}s`)
  if (scenario === 'login') await runLoginBurst()
  else if (scenario === 'auth-browse') await runBrowse(true)
  else await runBrowse(false)
  agent.destroy()
}

main().catch((e) => {
  console.error(e)
  process.exit(1)
})
