import { inspect } from './artifact.mjs'
import { mkdirSync, writeFileSync } from 'node:fs'
const [, , file, listing] = process.argv
if(!file || !listing || !listing.startsWith('https://')) throw Error('Usage: node tools/appeal.mjs signed.apk https://store.example/listing')
const {id,version,code,hash}=inspect(file)
const body = [
  'Local draft only. Replace every bracketed instruction and verify the exact warning.',
  'Package: '+id, 'SHA-256: '+hash, 'Report lookup: https://www.virustotal.com/gui/file/'+hash,
  'Form: https://support.google.com/googleplay/android-developer/contact/protectappeals?hl=en',
  '',
  'Please review the Play Protect classification of '+id+' version '+version+' (code '+code+').',
  'The signed release is distributed at '+new URL(listing).href+'.',
  '[Quote the observed warning, Android version, installation path and reproduction steps.]',
  '[Describe what the app does and why each relevant permission or background task is needed.]',
  'Please review this exact build and remove any incorrect classification. Thank you.'
].join('\n')
mkdirSync('build/appeals',{recursive:true})
const path='build/appeals/'+hash+'.txt'
writeFileSync(path,body,{flag:'wx'})
console.log('Saved locally: '+path)
