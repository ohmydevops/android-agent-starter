import {renameSync,mkdtempSync,copyFileSync,mkdirSync,readFileSync,writeFileSync,existsSync} from 'node:fs'
import {execFileSync} from 'node:child_process'
import {resolve,join} from 'node:path'
import {inspect,sha,verifyBundle} from './artifact.mjs'

import {checkPermissions} from './permissions.mjs'

const source='app/build/outputs'
const apk=source+'/apk/release/app-release.apk'
const bundle=source+'/bundle/release/app-release.aab'
const info=inspect(apk)
checkPermissions(apk)
const {id,version,code,cert}=info
if (!/^\d+\.\d+\.\d+$/.test(version)) throw Error('Use numeric major.minor.patch')
const metadata=JSON.parse(readFileSync(source+'/apk/release/output-metadata.json','utf8'))
if(metadata.applicationId!==id || metadata.elements[0].versionCode!==code || metadata.elements[0].versionName!==version)
  throw Error('Incorrect version or package')

if(process.env.PREVIOUS_APK) {
  const old=inspect(process.env.PREVIOUS_APK)
  if(old.id!==id || old.cert!==cert || code<=old.code) throw Error('Upgrade identity or code mismatch')
}
const out=resolve('dist',version)
mkdirSync(out,{recursive:true})
const name=id+'-'+version
const files=[]
for(const [file,suffix] of [[apk,'.apk'],[bundle,'.aab'],['release/notes.fa.md','-fa.md'],['release/notes.en.md','-en.md']]){
  const dest=join(out,name+suffix)
  if (suffix === '.aab') {
    // Normalize manifest order for streaming JAR readers, then verify both views.
    execFileSync('jarsigner',['-keystore',process.env.ANDROID_KEYSTORE,
      '-storepass:env','ANDROID_STORE_PASSWORD','-keypass:env','ANDROID_KEY_PASSWORD',
      '-signedjar',dest,bundle,process.env.ANDROID_KEY_ALIAS])
    verifyBundle(dest,cert)
  } else copyFileSync(file,dest)
  files.push(name+suffix)
}
const signer=process.env.BAZAAR_SIGNER_JAR
if(signer) {
  if(sha(signer)!=='1a28844a32a16953eabe99e81400db681e844e11bb3f3bb649b8243cdd4ed3eb') throw Error('Check Bazaar signer 0.1.13')
  const aab=join(out,name+'.aab')
  if(existsSync(join(out,name+'.bin'))) throw Error('Archive previous BIN first')
  execFileSync('java',['-cp',signer,'com.android.tools.build.bundletool.BundleToolMain','validate','--bundle='+aab])
  const temp=mkdtempSync(resolve('build','bazaar-'))
  const input=join(temp,'app.aab')
  copyFileSync(aab,input)
  execFileSync('java',['-jar',signer,'genbin','--bundle',input,'--bin',temp,
    '--v2-signing-enabled','true','--v3-signing-enabled','false','--ks',process.env.ANDROID_KEYSTORE,
    '--ks-key-alias',process.env.ANDROID_KEY_ALIAS,'--ks-pass','env:ANDROID_STORE_PASSWORD',
    '--key-pass','env:ANDROID_KEY_PASSWORD'])
  renameSync(join(temp,'app.bin'),join(out,name+'.bin'))
  files.push(name+'.bin')
}
writeFileSync(join(out,'SHA256SUMS.txt'),files.map(f=>sha(join(out,f))+'  '+f+'\n').join(''))
console.log('Verified '+id+' '+version+' ('+code+') in dist/'+version)
