import {execFileSync} from 'node:child_process'
const gh=(...args)=>execFileSync('gh',args,{encoding:'utf8'}).trim()
const repo=gh('repo','view','--json','nameWithOwner','--jq','.nameWithOwner')
if (repo !== process.argv[2]) throw Error('Pass the exact owner/repo of this checkout')
const endpoint='repos/'+repo+'/environments/release'
const environments=JSON.parse(gh('api','repos/'+repo+'/environments?per_page=100'))
const previous=environments.environments.find(e=>e.name==='release')
if (previous?.protection_rules?.some(r=>r.type!=='branch_policy') || previous?.deployment_branch_policy?.protected_branches)
  throw Error('Keep current protection rules. Configure main-only access manually.')
if(!previous?.deployment_branch_policy?.custom_branch_policies) {
  execFileSync('gh',['api','--method','PUT',endpoint,'--input','-'],{
    input:JSON.stringify({deployment_branch_policy:{protected_branches:false,custom_branch_policies:true}})
  })
}
const policies=endpoint+'/deployment-branch-policies'
const list=JSON.parse(gh('api',policies))
if(!list.total_count) gh('api','-X','POST',policies,'-f','name=main','-f','type=branch')
const result=JSON.parse(gh('api',policies))
if(result.total_count!==1 || result.branch_policies[0].name!=='main' || result.branch_policies[0].type!=='branch')
  throw Error('Review release environment rules. Expected only main.')
console.log('Verified release environment for '+repo+' (main only)')
