const { chromium } = require('playwright-core')
const path = require('path')

const EDGE = 'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe'
const OUT = path.resolve(__dirname, '..', 'screenshots')
const errors = []

async function main() {
  const browser = await chromium.launch({ executablePath: EDGE, headless: true })
  const context = await browser.newContext({ viewport: { width: 1440, height: 1000 } })
  const page = await context.newPage()
  page.on('console', (msg) => {
    if (msg.type() === 'error') errors.push('console: ' + msg.text())
  })
  page.on('pageerror', (err) => errors.push('pageerror: ' + err.message))

  // 管理后台登录
  await page.goto('http://localhost:5174/login', { waitUntil: 'networkidle' })
  await page.screenshot({ path: path.join(OUT, 'admin-login.png') })
  await page.fill('input[placeholder="请输入账号"]', 'admin')
  await page.fill('input[placeholder="请输入密码"]', 'admin123')
  await page.click('button:has-text("登录后台")')
  await page.waitForURL('**/dashboard', { timeout: 15000 })
  await page.waitForTimeout(1800)
  await page.screenshot({ path: path.join(OUT, 'admin-dashboard.png'), fullPage: true })

  await page.goto('http://localhost:5174/products', { waitUntil: 'networkidle' })
  await page.waitForTimeout(800)
  await page.screenshot({ path: path.join(OUT, 'admin-products.png') })

  await page.goto('http://localhost:5174/orders', { waitUntil: 'networkidle' })
  await page.waitForTimeout(600)
  await page.screenshot({ path: path.join(OUT, 'admin-orders.png') })

  await page.goto('http://localhost:5174/ai', { waitUntil: 'networkidle' })
  await page.waitForTimeout(600)
  await page.screenshot({ path: path.join(OUT, 'admin-ai.png') })

  // 商城登录与加购流程
  const mall = await context.newPage()
  mall.on('console', (msg) => {
    if (msg.type() === 'error') errors.push('mall console: ' + msg.text())
  })
  mall.on('pageerror', (err) => errors.push('mall pageerror: ' + err.message))

  await mall.goto('http://localhost:5173/login', { waitUntil: 'networkidle' })
  await mall.fill('input[placeholder="请输入用户名"]', 'petuser')
  await mall.fill('input[placeholder="请输入密码"]', '123456')
  await mall.click('button.submit')
  await mall.waitForTimeout(2000)
  console.log('after login:', mall.url())

  await mall.goto('http://localhost:5173/products', { waitUntil: 'networkidle' })
  await mall.waitForTimeout(600)
  await mall.locator('.product-card').first().click()
  await mall.waitForTimeout(1200)
  await mall.screenshot({ path: path.join(OUT, 'product-detail-logged.png') })
  await mall.click('button.cart-btn')
  await mall.waitForTimeout(800)
  await mall.goto('http://localhost:5173/cart', { waitUntil: 'networkidle' })
  await mall.waitForTimeout(600)
  await mall.screenshot({ path: path.join(OUT, 'cart.png'), fullPage: true })

  if (await mall.locator('.checkout-btn').count()) {
    await mall.click('.checkout-btn')
    await mall.waitForURL('**/checkout**', { timeout: 10000 })
    await mall.waitForTimeout(900)
    await mall.screenshot({ path: path.join(OUT, 'checkout.png'), fullPage: true })
    await mall.click('.submit-btn')
    await mall.waitForTimeout(700)
    await mall.screenshot({ path: path.join(OUT, 'pay-dialog.png') })
    const confirmPay = mall.locator('.el-dialog button:has-text("确认支付")')
    if (await confirmPay.count()) {
      await confirmPay.click()
      await mall.waitForTimeout(2000)
      await mall.screenshot({ path: path.join(OUT, 'order-success.png') })
      console.log('checkout URL:', mall.url())
    }
  }

  console.log('URL:', page.url())
  console.log('ERRORS:', errors.length)
  errors.slice(0, 20).forEach((e) => console.log('-', e))
  await browser.close()
}

main().catch((e) => {
  console.error('FAILED', e)
  errors.forEach((x) => console.error(x))
  process.exit(1)
})
