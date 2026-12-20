# Builds the folder that "choco pack" packs: the nuspec and the install script of this folder with the version, the
# checksum and the texts of a release filled in. Used by the job publish-chocolatey of release.yml and by check.ps1.
# The MSI Micropolis-<version>.msi and the file SHA256SUMS of the release must lie in -Directory.
param(
  [Parameter(Mandatory)] [string] $Tag, # for example v3.1.0
  [Parameter(Mandatory)] [string] $ReleasesUrl, # https://github.com/<owner>/<repo>/releases
  [Parameter(Mandatory)] [string] $Output, # the folder to create
  [string] $Directory = '.'
)
$ErrorActionPreference = 'Stop'

$version = $Tag.Substring(1)
$msi = "Micropolis-$version.msi"
$sums = Get-Content (Join-Path $Directory 'SHA256SUMS')
$expected = @($sums | Where-Object { $_ -match "^([0-9a-f]{64}) [ *]$([regex]::Escape($msi))$" } | ForEach-Object { $Matches[1] })
if ($expected.Count -ne 1) { throw "SHA256SUMS has no single line for $msi" }
if ((Get-FileHash (Join-Path $Directory $msi) -Algorithm SHA256).Hash -ne $expected[0]) {
  throw "The checksum of $msi differs from SHA256SUMS"
}

$description = (Get-Content (Join-Path $PSScriptRoot '../description.txt') -Raw -Encoding utf8).Trim() -replace "`r`n", "`n"
$summary = ($description -split "`n`n")[0] -replace "`n", ' '

New-Item -ItemType Directory $Output | Out-Null
Copy-Item (Join-Path $PSScriptRoot 'tools') (Join-Path $Output 'tools') -Recurse
(Get-Content (Join-Path $PSScriptRoot 'tools/chocolateyinstall.ps1') -Raw).
  Replace('@URL@', "$ReleasesUrl/download/$Tag/$msi").
  Replace('@SHA256@', $expected[0]) |
  Set-Content (Join-Path $Output 'tools/chocolateyinstall.ps1') -Encoding utf8
(Get-Content (Join-Path $PSScriptRoot 'micropolis-java.nuspec') -Raw).
  Replace('@SUMMARY@', [Security.SecurityElement]::Escape($summary)).
  Replace('@DESCRIPTION@', [Security.SecurityElement]::Escape($description)).
  Replace('@RELEASE_NOTES_URL@', "$ReleasesUrl/tag/$Tag") |
  Set-Content (Join-Path $Output 'micropolis-java.nuspec') -Encoding utf8
