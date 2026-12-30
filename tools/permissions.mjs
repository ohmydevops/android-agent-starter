import {execFileSync} from 'node:child_process'
import {readFileSync} from 'node:fs'
import {join,resolve} from 'node:path'
import {fileURLToPath} from 'node:url'

export function review(dump, reasons) {
  const pkg = dump.match(/^package:\s*(\S+)\s*$/m)?.[1]
  if (!pkg || !reasons || Array.isArray(reasons) || typeof reasons !== 'object')
    throw Error('Expected an AAPT2 package and a permission-to-reason object')
  const requested = new Set()
  for (const raw of dump.split(/\r?\n/)) {
    const line = raw.trim()
    if (!line.startsWith('uses-permission')) continue
    const name = line.match(/^uses-permission(?:-sdk-\d+)?:\s*name='([^']+)'/)?.[1]
    if (!name) throw Error('Unrecognized permission entry: '+line)
    requested.add(name)
  }
  const documented = new Set()
  for (const [pattern, reason] of Object.entries(reasons)) {
    if (typeof reason === 'string' && reason.trim())
      documented.add(pattern.replaceAll('${applicationId}', pkg))
  }
  const missing = [...requested].filter(name=>!documented.has(name))
  if (missing.length) throw Error('Review '+missing.join(', ')+'. Remove unused requests or document the feature in release/permissions.json.')
  return [...requested].sort()
}

export function checkPermissions(file) {
  const sdk = process.env.ANDROID_HOME || process.env.ANDROID_SDK_ROOT
  if (!sdk) throw Error('Set ANDROID_HOME to the Android SDK')
  const aapt = join(sdk,'build-tools','36.0.0',process.platform==='win32'?'aapt2.exe':'aapt2')
  const dump = execFileSync(aapt,['dump','permissions',resolve(file)],{encoding:'utf8'})
  const reasons = JSON.parse(readFileSync(new URL('../release/permissions.json',import.meta.url),'utf8'))
  console.log('APK permission requests:',review(dump,reasons).join(', ') || 'none')
}

if (resolve(process.argv[1])===fileURLToPath(import.meta.url)) {
  checkPermissions(process.argv[2] || 'app/build/outputs/apk/release/app-release-unsigned.apk')
}
