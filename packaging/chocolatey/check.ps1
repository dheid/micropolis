# Checks the Chocolatey package files in about a second, without choco and without a release: runs prepare.ps1 on a
# dummy MSI and a dummy SHA256SUMS and tests what the job publish-chocolatey of release.yml would pack.
# Usage: packaging/chocolatey/check.ps1   (Windows PowerShell 5.1 or PowerShell 7)
$ErrorActionPreference = 'Stop'
$failures = [System.Collections.Generic.List[string]]::new()
function Assert-That([bool] $condition, [string] $message) { if (-not $condition) { $failures.Add($message) } }

$work = Join-Path ([IO.Path]::GetTempPath()) "choco-check-$([guid]::NewGuid())"
New-Item -ItemType Directory $work | Out-Null
try {
  $releases = 'https://github.com/example/micropolis/releases'
  [IO.File]::WriteAllText("$work/Micropolis-9.9.9.msi", 'dummy installer')
  $hash = (Get-FileHash "$work/Micropolis-9.9.9.msi" -Algorithm SHA256).Hash.ToLower()
  Set-Content "$work/SHA256SUMS" -Encoding ascii -Value "$('a' * 64)  micropolis-9.9.9.jar", "$hash  Micropolis-9.9.9.msi"

  & "$PSScriptRoot/prepare.ps1" -Tag v9.9.9 -ReleasesUrl $releases -Output "$work/out" -Directory $work
  $nuspecText = Get-Content "$work/out/micropolis-java.nuspec" -Raw -Encoding utf8
  $installText = Get-Content "$work/out/tools/chocolateyinstall.ps1" -Raw -Encoding utf8
  $metadata = ([xml] $nuspecText).package.metadata
  Assert-That ($metadata.id -eq 'micropolis-java') 'the id of the package is micropolis-java'
  Assert-That ($metadata.summary -notmatch "\n") 'the summary is one line'
  Assert-That (($metadata.description -split "`n`n").Count -eq 2) 'the description keeps its two paragraphs'
  Assert-That ($metadata.releaseNotes -eq "$releases/tag/v9.9.9") 'the release notes point to the release'
  Assert-That ($nuspecText -notmatch '@[A-Z0-9_]+@' -and $installText -notmatch '@[A-Z0-9_]+@') 'no placeholder is left'
  Assert-That ($installText.Contains("$releases/download/v9.9.9/Micropolis-9.9.9.msi")) 'the install script names the MSI of the release'
  Assert-That ($installText.Contains($hash)) 'the install script holds the checksum of the MSI'

  Set-Content "$work/SHA256SUMS" -Encoding ascii -Value "$('b' * 64)  Micropolis-9.9.9.msi"
  $refused = $false
  try { & "$PSScriptRoot/prepare.ps1" -Tag v9.9.9 -ReleasesUrl $releases -Output "$work/refused" -Directory $work } catch { $refused = $true }
  Assert-That $refused 'a checksum that differs from SHA256SUMS is refused'
} finally {
  Remove-Item $work -Recurse -Force -ErrorAction SilentlyContinue
}

# throw instead of exit, so that a caller in the same PowerShell session (the job) stops here
if ($failures.Count -gt 0) { throw "Chocolatey package check failed: $($failures -join '; ')" }
'Chocolatey package files are fine'
