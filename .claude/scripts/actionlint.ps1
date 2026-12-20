# Runs actionlint on the workflows (or the files given) on Windows: downloads the pinned release into a cache
# folder outside the repository once, checks its SHA-256 and then runs it in a second.
# Usage: .claude/scripts/actionlint.ps1 [file ...]    (default: every workflow in .github/workflows)
# Raise the version and the checksum together; the checksums are in actionlint_<version>_checksums.txt of the release.
$ErrorActionPreference = 'Stop'
$version = '1.7.12'
$sha256 = '6e7241b51e6817ea6a047693d8e6fed13b31819c9a0dd6c5a726e1592d22f6e9' # actionlint_1.7.12_windows_amd64.zip

$cache = Join-Path $env:LOCALAPPDATA "micropolis-tools\actionlint-$version"
$exe = Join-Path $cache 'actionlint.exe'
if (-not (Test-Path $exe)) {
  New-Item -ItemType Directory -Force $cache | Out-Null
  $zip = Join-Path $cache 'actionlint.zip'
  gh release download "v$version" --repo rhysd/actionlint --pattern "actionlint_${version}_windows_amd64.zip" --output $zip --clobber
  if ((Get-FileHash $zip -Algorithm SHA256).Hash -ne $sha256) {
    Remove-Item $zip
    throw "Unexpected checksum of actionlint $version"
  }
  Expand-Archive $zip $cache -Force
  Remove-Item $zip
}

$root = (git rev-parse --show-toplevel)
# @(...) keeps a single file an array: splatting a plain string would pass its characters one by one
$files = @(if ($args.Count -gt 0) { $args } else { Get-ChildItem (Join-Path $root '.github/workflows') -Filter *.yml | ForEach-Object FullName })
& $exe @files
exit $LASTEXITCODE
