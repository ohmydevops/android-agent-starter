import {execFileSync} from 'node:child_process'
import {createHash} from 'node:crypto'
import {readFileSync} from 'node:fs'
import {join,resolve} from 'node:path'

const sdk = process.env.ANDROID_HOME || process.env.ANDROID_SDK_ROOT
if (!sdk) throw Error('Set ANDROID_HOME to the Android SDK')
const dir = join(sdk,'build-tools','36.0.0')
const run = (cmd,args) => {
  const executable = process.env.JAVA_HOME && ['java','keytool','jarsigner'].includes(cmd)
    ? join(process.env.JAVA_HOME,'bin',cmd+(process.platform==='win32'?'.exe':''))
    : cmd
  return execFileSync(executable,args,{encoding:'utf8',maxBuffer:10_000_000})
}
export const sha = file => createHash('sha256').update(readFileSync(file)).digest('hex')

export function inspect(file) {
  const apk = resolve(file)
  const info = run(join(dir,process.platform==='win32'?'aapt2.exe':'aapt2'),['dump','badging',apk])
  const match = info.match(/^package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'/m)
  if (!match || match[1].endsWith('.debug') || /application-debuggable/.test(info)) throw Error('Expected a release APK')
  const verify = run('java',['-jar',join(dir,'lib','apksigner.jar'),'verify','--verbose','--print-certs',apk])
  const cert = verify.match(/Signer #1 certificate SHA-256 digest: ([a-f0-9]{64})/i)?.[1]
  if (!cert || !/Verified using v[23].*true/.test(verify)) throw Error('Expected a valid v2 or v3 signature')
  return {id:match[1],code:Number(match[2]),version:match[3],cert,hash:sha(apk)}
}
export function verifyBundle(aab,cert) {
  const locale=['-J-Duser.language=en','-J-Duser.country=US']
  const result=run('jarsigner',[...locale,'-verify',aab])
  if(!result.includes('jar verified.') || /unsigned entries|internal inconsistencies/i.test(result)) throw Error('AAB verification failed')
  const detail=run('keytool',[...locale,'-printcert','-jarfile',aab])
  if (!detail.replaceAll(':','').toLowerCase().includes(cert.toLowerCase())) throw Error('APK/AAB signing identities differ')
}
