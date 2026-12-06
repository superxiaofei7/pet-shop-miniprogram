const fs = require('fs')
const path = require('path')
const { parse, compileScript, compileTemplate } = require('../frontend/mall/node_modules/@vue/compiler-sfc')

const root = path.resolve(__dirname, '..', 'miniprogram')
const files = []
function walk(dir) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name)
    if (entry.isDirectory()) walk(full)
    else if (entry.name.endsWith('.vue')) files.push(full)
  }
}
walk(root)

let failed = 0
for (const file of files) {
  const source = fs.readFileSync(file, 'utf8')
  const { descriptor, errors } = parse(source, { filename: file })
  if (errors.length) {
    failed++
    console.log('PARSE FAIL', path.relative(root, file), errors.map((e) => e.message).join('; '))
    continue
  }
  try {
    if (descriptor.script || descriptor.scriptSetup) {
      compileScript(descriptor, { id: path.basename(file) })
    }
    if (descriptor.template) {
      const result = compileTemplate({
        source: descriptor.template.content,
        filename: file,
        id: path.basename(file)
      })
      if (result.errors.length) {
        failed++
        console.log('TEMPLATE FAIL', path.relative(root, file), result.errors.map(String).join('; '))
        continue
      }
    }
    console.log('OK', path.relative(root, file))
  } catch (e) {
    failed++
    console.log('COMPILE FAIL', path.relative(root, file), e.message)
  }
}

for (const json of ['pages.json', 'manifest.json']) {
  try {
    JSON.parse(fs.readFileSync(path.join(root, json), 'utf8'))
    console.log('JSON OK', json)
  } catch (e) {
    failed++
    console.log('JSON FAIL', json, e.message)
  }
}

console.log(`\n${files.length} vue files, ${failed} failures`)
process.exit(failed ? 1 : 0)
