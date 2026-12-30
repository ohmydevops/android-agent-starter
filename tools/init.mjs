import { readFileSync, writeFileSync, readdirSync, mkdirSync, renameSync, existsSync } from 'node:fs'
import { dirname, join, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const reserved = new Set(('abstract as assert boolean break byte case catch char class const continue default do double else enum extends false final finally float for fun goto if implements import in instanceof int interface is long native new null object package private protected public return short static strictfp super switch synchronized this throw throws transient true try typealias typeof val var void volatile when while').split(' '))
export function validate(id, en, fa) {
  if (typeof id !== 'string' || !/^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$/.test(id || '') || id.length > 150 ||
      id.split('.').some(p => reserved.has(p)) || id === 'dev.starter.app' || id.endsWith('.debug'))
    throw Error('Choose a unique lowercase reverse domain ID, e.g. ir.example.notes')
  for (const name of [en,fa]) {
    if (!name || !/^[\p{L}\p{N}][\p{L}\p{N}\p{M} ._\u200c-]{0,49}$/u.test(name))
      throw Error('Use 1–50 letters, digits, spaces, dots, underscores or hyphens for names')
  }
}
export function init(root,id,en,fa) {
  validate(id,en,fa)
  const base = 'dev.starter.app'
  const read = p => readFileSync(join(root,p),'utf8')
  if (!read('app/build.gradle.kts').includes('namespace = "'+base+'"')) throw Error('Already initialized')
  const files = new Map()
  const moves = []
  for (const source of ['main','test','androidTest']) {
    const dir = 'app/src/'+source+'/java/'
    const old = dir + base.replaceAll('.', '/')
    const next = dir + id.replaceAll('.', '/')
    if (existsSync(join(root,next)) || next.startsWith(old+'/')) throw Error('Choose a package outside the template path')
    for (const rel of readdirSync(join(root,old),{recursive:true})) {
      if (rel.endsWith('.kt')) {
        const file = join(old,rel)
        files.set(file,read(file).replaceAll(base,id))
      }
    }
    moves.push([join(root,old),join(root,next)])
  }
  files.set('app/build.gradle.kts',read('app/build.gradle.kts').replaceAll(base,id))
  files.set('settings.gradle.kts',read('settings.gradle.kts').replace('AndroidStarter',id.split('.').at(-1)))
  for (const [locale,name] of [['',en],['-fa',fa]]) {
    const file = 'app/src/main/res/values'+locale+'/strings.xml'
    files.set(file,read(file).replace(/(<string name="app_name">).*?(<\/string>)/,'$1'+name+'$2'))
  }
  for(const [file,text] of files) writeFileSync(join(root,file),text)
  for(const [old,next] of moves) {
    mkdirSync(dirname(next),{recursive:true})
    renameSync(old,next)
  }
  if (existsSync(join(root,'PROJECT.md'))) {
    writeFileSync(join(root,'PROJECT.md'),read('PROJECT.md').replaceAll(base,id).replace('# Starter','# '+en+' / '+fa))
  }
}
if (resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  init(process.cwd(),...process.argv.slice(2))
  console.log('Initialized. Update PROJECT.md, sample UI, launcher icon and release notes.')
}
