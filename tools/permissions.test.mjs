import test from 'node:test'
import assert from 'node:assert/strict'
import {review} from './permissions.mjs'

const pkg = 'package: io.example.hike\r\n'
const location = "uses-permission: name='android.permission.ACCESS_FINE_LOCATION'"
test('scope application IDs, ignore declarations and allow permission removal',()=>{
  const text = pkg+"permission: io.example.hike.PRIVATE\r\nuses-permission: name='io.example.hike.PRIVATE'"
  const reasons = {'${applicationId}.PRIVATE':'Internal receiver'}
  assert.deepEqual(review(text,reasons),['io.example.hike.PRIVATE'])
  assert.deepEqual(review(pkg,reasons),[])
  assert.throws(()=>review(text.replace("name='io.example","name='other.example"),reasons),/other.example/)
})
test('flag new requests and empty reasons, including SDK-specific entries',()=>{
  const name = 'android.permission.ACCESS_FINE_LOCATION'
  assert.throws(()=>review(pkg+location,{}),/ACCESS_FINE_LOCATION/)
  assert.throws(()=>review(pkg+location,{[name]:' '}),/ACCESS_FINE_LOCATION/)
  assert.throws(()=>review(pkg+location.replace('permission:', 'permission-sdk-23:'),{}),/ACCESS_FINE_LOCATION/)
  assert.deepEqual(review(pkg+location+" maxSdkVersion='30'",{[name]:'Record trail at user request'}),[name])
})
test('reject incomplete dumps and malformed requests',()=>{
  assert.throws(()=>review('',{}))
  assert.throws(()=>review(pkg+'uses-permission: invalid',{}))
})
