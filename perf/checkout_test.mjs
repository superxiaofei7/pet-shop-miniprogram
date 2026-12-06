/**
 * 下单写链路压测：N 个用户并发提交订单，统计成功率和延迟。
 *
 *   node perf/checkout_test.mjs 100
 */
import http from 'node:http'
import { performance } from 'node:perf_hooks'

const BASE = process.env.BASE_URL || 'http://localhost:8081'
const concurrency = Number(process.argv[2] || 100)
const productId = Number(process.env.PRODUCT_ID || 6)
const agent = new http.Agent({ keepAlive: true, maxSockets: concurrency + 10, maxFreeSockets: concurrency + 10 })

function call(path, { method = 'GET', body, token } = {}) {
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
        res.on('data', (c) => (data += c))
        res.on('end', () => {
          let parsed = null
          try {
            parsed = JSON.parse(data)
          } catch {
            /* ignore */
          }
          resolve({
            status: res.statusCode,
            code: parsed?.code,
            message: parsed?.message,
            data: parsed?.data,
            latency: performance.now() - started
          })
        })
      }
    )
    req.on('error', (e) =>
      resolve({ status: 0, code: null, message: e.message, latency: performance.now() - started })
    )
    req.setTimeout(30000, () => req.destroy(new Error('timeout')))
    if (payload) req.write(payload)
    req.end()
  })
}

async function login() {
  const result = await call('/api/v1/auth/login', {
    method: 'POST',
    body: { username: 'petuser', password: '123456' }
  })
  if (!result.data?.token) throw new Error('login failed: ' + result.message)
  return result.data.token
}

function percentile(list, p) {
  const sorted = [...list].sort((a, b) => a - b)
  return sorted[Math.min(sorted.length - 1, Math.floor((p / 100) * sorted.length))] || 0
}

async function main() {
  const token = await login()
  // 先打一笔，确认链路可用
  const warm = await call('/api/v1/order/submit', {
    method: 'POST',
    token,
    body: { addressId: 1, productId, quantity: 1, remark: 'perf-warmup' }
  })
  if (warm.code !== 0) throw new Error('warmup failed: ' + warm.message)

  const started = performance.now()
  const results = await Promise.all(
    Array.from({ length: concurrency }, (_, i) =>
      call('/api/v1/order/submit', {
        method: 'POST',
        token,
        body: { addressId: 1, productId, quantity: 1, remark: 'perf-' + i }
      })
    )
  )
  const wall = (performance.now() - started) / 1000
  const ok = results.filter((r) => r.status === 200 && r.code === 0)
  const latencies = ok.map((r) => r.latency)
  const errors = {}
  results
    .filter((r) => r.status !== 200 || r.code !== 0)
    .forEach((r) => {
      const key = r.message || `HTTP ${r.status} / code ${r.code}`
      errors[key] = (errors[key] || 0) + 1
    })

  console.log(
    JSON.stringify(
      {
        scenario: 'checkout-burst',
        concurrency,
        requests: results.length,
        success: ok.length,
        failed: results.length - ok.length,
        errorRate: Number((((results.length - ok.length) / results.length) * 100).toFixed(2)),
        wallSeconds: Number(wall.toFixed(2)),
        rps: Number((results.length / wall).toFixed(1)),
        latencyMs: {
          avg: Number((latencies.reduce((a, b) => a + b, 0) / Math.max(latencies.length, 1)).toFixed(1)),
          p50: Number(percentile(latencies, 50).toFixed(1)),
          p95: Number(percentile(latencies, 95).toFixed(1)),
          p99: Number(percentile(latencies, 99).toFixed(1)),
          max: Number(Math.max(...latencies, 0).toFixed(1))
        },
        errors
      },
      null,
      2
    )
  )
  agent.destroy()
}

main().catch((e) => {
  console.error(e)
  process.exit(1)
})
