import { execFileSync } from 'node:child_process'
import { mkdirSync, writeFileSync, readFileSync } from 'node:fs'
import { join } from 'node:path'

const sdk = process.env.ANDROID_HOME || process.env.ANDROID_SDK_ROOT
const adb = sdk ? join(sdk,'platform-tools',process.platform === 'win32' ? 'adb.exe' : 'adb') : 'adb'
const serial = process.argv.slice(2).find(arg => arg !== '--test') || process.env.ANDROID_SERIAL || execFileSync(adb,['get-serialno'],{encoding:'utf8'}).trim()
if (!/^emulator-\d+$/.test(serial)) throw Error('Use an isolated Android emulator.')
const id = readFileSync('app/build.gradle.kts','utf8').match(/applicationId = "([^"]+)"/)[1]
if (process.argv.includes('--test')) {
  const run = (...args) => execFileSync(adb, ['-s',serial,...args], {encoding:'utf8',timeout:180000})
  for (const apk of ['debug/app-debug.apk','androidTest/debug/app-debug-androidTest.apk']) {
    console.log(run('install','-r','app/build/outputs/apk/'+apk))
  }
  // Gradle removes the debug app and its private screenshots after connected tests.
  const result = run('shell','am','instrument','-w',id+'.debug.test/androidx.test.runner.AndroidJUnitRunner')
  console.log(result)
  if (!/^OK \([1-9]\d* tests?\)/m.test(result)) throw Error('Instrumentation did not pass')
}
mkdirSync('build/screens',{recursive:true})
for (const name of ['en-light','en-dark','fa-light','fa-dark']) {
  const image = execFileSync(adb,['-s',serial,'exec-out','run-as',id+'.debug','cat','cache/'+name+'.png'],{maxBuffer:12*1024*1024})
  if (image.subarray(1,4).toString() !== 'PNG') throw Error('Missing capture: '+name)
  writeFileSync('build/screens/'+name+'.png',image)
}
