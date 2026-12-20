# Checks that the new MSI replaces the MSI of the previous release instead of installing next to it, and that the
# uninstall leaves nothing behind: silent install of the old MSI, silent install of the new one over it, exactly one
# Micropolis entry in the uninstall list with the new version, silent uninstall, no entry left.
# Run by the Windows job of package.yml for releases and test builds. It installs software: run it only on a throwaway machine (a CI
# runner or Windows Sandbox), never on a PC that has the game installed.
# Usage: packaging/check-msi-upgrade.ps1 -OldMsi <previous release> -NewMsi <this release> -NewVersion <x.y.z>
param(
  [Parameter(Mandatory)] [string] $OldMsi,
  [Parameter(Mandatory)] [string] $NewMsi,
  [Parameter(Mandatory)] [string] $NewVersion
)
$ErrorActionPreference = 'Stop'
$productName = 'Micropolis'

function Install-Msi([string] $Msi, [string] $Log) {
  $process = Start-Process msiexec -ArgumentList '/i', "`"$Msi`"", '/qn', '/norestart', '/l*v', "`"$Log`"" -Wait -PassThru
  if ($process.ExitCode -ne 0) { throw "msiexec /i $Msi ended with exit code $($process.ExitCode), see $Log" }
}

function Get-Installed {
  # per-user installs (the MSI is built with --win-per-user-install) list themselves under HKCU, machine-wide ones under HKLM
  @('HKCU:', 'HKLM:') | ForEach-Object { Get-ItemProperty "$_\Software\Microsoft\Windows\CurrentVersion\Uninstall\*" -ErrorAction SilentlyContinue } |
    Where-Object { $_.DisplayName -eq $productName }
}

function Assert-Installed([string] $Version, [string] $Step) {
  $entries = @(Get-Installed)
  if ($entries.Count -ne 1 -or $entries[0].DisplayVersion -ne $Version) {
    $listing = ($entries | ForEach-Object { "$($_.DisplayName) $($_.DisplayVersion) $($_.PSChildName)" }) -join '; '
    throw "After $Step, exactly one $productName $Version was expected, found $($entries.Count): $listing"
  }
}

$oldVersion = (Get-Installed | Select-Object -First 1).DisplayVersion
if ($oldVersion) { throw "$productName $oldVersion is installed already, this check needs a machine without it" }

Install-Msi $OldMsi 'old.log'
$installedOld = @(Get-Installed)
if ($installedOld.Count -ne 1) { throw "After installing the old MSI, exactly one $productName entry was expected, found $($installedOld.Count)" }
Write-Host "Installed $($installedOld[0].DisplayVersion)"

Install-Msi $NewMsi 'new.log'
Assert-Installed $NewVersion 'the upgrade'
Write-Host "Upgraded $($installedOld[0].DisplayVersion) to $NewVersion, one entry left"

$productCode = (Get-Installed).PSChildName
$process = Start-Process msiexec -ArgumentList '/x', $productCode, '/qn', '/norestart', '/l*v', 'uninstall.log' -Wait -PassThru
if ($process.ExitCode -ne 0) { throw "msiexec /x $productCode ended with exit code $($process.ExitCode), see uninstall.log" }
if (@(Get-Installed).Count -ne 0) { throw "$productName is still listed after the uninstall" }
Write-Host 'Uninstalled, no entry left'
