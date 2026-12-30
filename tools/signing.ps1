#requires -Version 7.2
[CmdletBinding()]
param(
    [Parameter(Mandatory)][ValidateSet("create","sync","build")][string]$Mode,
    [Parameter(Mandatory)][ValidatePattern('^[a-zA-Z0-9_.-]+/[a-zA-Z0-9_.-]+$')][string]$Repo,
    [switch]$Offline, [switch]$Mirror
)
$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest
Set-Location (Split-Path -Parent $PSScriptRoot)
if (-not $IsWindows) { throw 'Local credential storage uses Windows DPAPI. See docs/RELEASE.md for other systems.' }
if (-not $env:JAVA_HOME) { $env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr' }
if (-not $env:ANDROID_HOME) { $env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk" }
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
function Invoke-GitHubChecked {
    $result = & gh @args
    if ($LASTEXITCODE) { throw 'GitHub operation failed. Verify the CLI account and network.' }
    return $result
}
$repoName = Invoke-GitHubChecked repo view --json nameWithOwner --jq .nameWithOwner
if ($Repo -ne $repoName) { throw "Wrong remote. Expected $Repo, found $repoName." }
$id = [regex]::Match((Get-Content app/build.gradle.kts -Raw),'applicationId = "([^"]+)"').Groups[1].Value
if ($id -notmatch '^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$') { throw 'Invalid Android ID.' }
if ($id -eq 'dev.starter.app' -and $Repo -ne 'ohmydevops/android-agent-starter') { throw 'Initialize your application ID first.' }
$directory = Join-Path $env:LOCALAPPDATA "AndroidSigning/$id"
$store = Join-Path $directory 'upload.p12'
$vault = Join-Path $directory 'password.dpapi'
$alias = 'upload'
if ($Mode -eq 'create') {
    if (Test-Path -LiteralPath $directory) { throw 'Existing local key directory. Never replace a signing identity.' }
    $existing = Invoke-GitHubChecked secret list -R $Repo --env release --json name --jq '.[].name'
    if ($existing -match '^ANDROID_') { throw 'Signing secrets already exist. Restore the original key.' }
    New-Item -ItemType Directory -Path $directory | Out-Null
    $pw = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(36))
    ConvertTo-SecureString $pw -AsPlainText -Force | ConvertFrom-SecureString | Set-Content -LiteralPath $vault
    $env:ANDROID_STORE_PASSWORD = $pw
    try {
        & keytool -genkeypair -storetype PKCS12 -keystore $store -alias $alias -storepass:env ANDROID_STORE_PASSWORD -keyalg RSA -keysize 4096 -validity 12000 -dname "CN=$id"
        if ($LASTEXITCODE) { throw 'Key generation failed.' }
    } finally { Remove-Item Env:ANDROID_STORE_PASSWORD -ErrorAction SilentlyContinue }
    Write-Output "Generated a local upload identity for $id. Back up the key and password separately."
    return
}
if (!(Test-Path $store) -or !(Test-Path $vault)) { throw 'Original local signing credentials missing.' }
$secure = Get-Content -LiteralPath $vault | ConvertTo-SecureString
$pw = [Net.NetworkCredential]::new('', $secure).Password
if ($Mode -eq 'sync') {
    $endpoint = "repos/$Repo/environments/release"
    $environment = Invoke-GitHubChecked api $endpoint | ConvertFrom-Json
    if (!$environment.deployment_branch_policy -or !$environment.deployment_branch_policy.custom_branch_policies) { throw 'Restrict release to main first.' }
    $rules = Invoke-GitHubChecked api "$endpoint/deployment-branch-policies" | ConvertFrom-Json
    if ($rules.total_count -ne 1 -or $rules.branch_policies[0].name -ne 'main' -or $rules.branch_policies[0].type -ne 'branch') { throw 'Require main branch only.' }
    $values = [ordered]@{
        ANDROID_KEYSTORE_BASE64 = [Convert]::ToBase64String([IO.File]::ReadAllBytes($store))
        ANDROID_STORE_PASSWORD = $pw
        ANDROID_KEY_PASSWORD = $pw
        ANDROID_KEY_ALIAS = $alias
    }
    $existing = @(Invoke-GitHubChecked secret list -R $Repo --env release --json name --jq '.[].name')
    $record = Join-Path $directory 'sync-target.txt'
    $expected = "$Repo $((Get-FileHash $store).Hash)"
    if (Test-Path $record) {
        if ((Get-Content $record -Raw).Trim() -ne $expected) { throw 'Mismatched target or key.' }
    } elseif ($existing -match '^ANDROID_') { throw 'Cannot mix local and existing remote keys.' }
    else { Set-Content $record $expected }
    foreach ($key in $values.Keys) {
        if ($key -in $existing) { continue }
        $values[$key] | & gh secret set $key --env release -R $Repo
        if ($LASTEXITCODE) { throw "Failed to write $key. Rerun sync to resume." }
        Write-Output "Stored $key"
    }
    return
}
$env:ANDROID_KEYSTORE = $store
$env:ANDROID_STORE_PASSWORD = $pw
$env:ANDROID_KEY_PASSWORD = $pw
$env:ANDROID_KEY_ALIAS = $alias
try {
    $flags = @('--no-daemon','--no-configuration-cache')
    if ($Offline) { $flags += '--offline' }
    if ($Mirror) { $flags += @('-I','tools/mirror.init.gradle') }
    & .\gradlew.bat @flags testDebugUnitTest lintRelease assembleRelease bundleRelease
    if ($LASTEXITCODE) { throw 'Release build failed.' }
    & node tools/package.mjs
    if ($LASTEXITCODE) { throw 'Artifact verification failed.' }
} finally {
    Remove-Item Env:ANDROID_KEYSTORE,Env:ANDROID_STORE_PASSWORD,Env:ANDROID_KEY_PASSWORD,Env:ANDROID_KEY_ALIAS -ErrorAction SilentlyContinue
}
