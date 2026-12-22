# Run this script from the extracted Coach Gym project folder.
# It only pushes to the approved public repository: nawar012822/Coach-Nawar-
$ErrorActionPreference = 'Stop'
$ExpectedLogin = 'nawar012822'
$ExpectedRepo = 'https://github.com/nawar012822/Coach-Nawar-.git'

function Require-Command([string]$Name) {
    if (-not (Get-Command $Name -ErrorAction SilentlyContinue)) {
        throw "Required command '$Name' was not found. Install Git and GitHub CLI (gh), then try again."
    }
}

Require-Command 'git'
Require-Command 'gh'

Write-Host 'Checking the signed-in GitHub account...'
$login = (& gh api user --jq .login 2>$null).Trim()
if ($LASTEXITCODE -ne 0 -or $login -ne $ExpectedLogin) {
    throw "Wrong GitHub account. Expected '$ExpectedLogin', detected '$login'. Sign in with: gh auth login"
}

if (-not (Test-Path 'settings.gradle.kts') -or -not (Test-Path 'app/build.gradle.kts')) {
    throw 'Run this script from the extracted Android project root (the folder containing settings.gradle.kts).'
}

if (-not (Test-Path '.git')) {
    git init -b main
    if ($LASTEXITCODE -ne 0) { throw 'git init failed.' }
} else {
    git branch -M main
    if ($LASTEXITCODE -ne 0) { throw 'Could not switch the local repository to main.' }
}

$remote = git remote get-url origin 2>$null
if ($LASTEXITCODE -ne 0) {
    git remote add origin $ExpectedRepo
    if ($LASTEXITCODE -ne 0) { throw 'Could not add the approved GitHub remote.' }
} elseif ($remote.TrimEnd('/') -ne $ExpectedRepo.TrimEnd('/')) {
    throw "The existing origin is '$remote', not the approved repository. No push was made."
}

git add -A
if ($LASTEXITCODE -ne 0) { throw 'git add failed.' }

$staged = git diff --cached --name-only
if (-not $staged) {
    Write-Host 'There are no new staged files to upload.'
    exit 0
}

git commit -m 'Initial public source upload'
if ($LASTEXITCODE -ne 0) { throw 'git commit failed.' }

git push -u origin main
if ($LASTEXITCODE -ne 0) { throw 'Push failed. Check network access and GitHub permissions, then retry.' }

Write-Host "Upload completed: https://github.com/nawar012822/Coach-Nawar-"
