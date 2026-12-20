# The Windows twin of energy.sh: prints what the player JAR costs in each state a player leaves it in, as a Markdown
# table (docs/SUSTAINABILITY.md#measuring). Usage: energy.ps1 <jar> [state ...]
# SETTLE and MEASURE (environment variables) set the seconds to wait before and to measure in each state (15 and 60).
# JAVA_FLAGS adds options for the JVM of the game, a Flight Recorder for example.
# The game draws on the real desktop with whatever renderer Skiko picks (set SKIKO_RENDER_API to force one), so leave the
# machine alone while it runs. Windows tells neither context switches, energy impact nor package power to Java, so
# those columns show "-"; the CPU seconds per minute are the number to compare. After the table it prints which renderer
# drew, as the game logged it.
$ErrorActionPreference = 'Stop'
if ($args.Count -lt 1) { throw 'Usage: energy.ps1 <jar> [state ...]' }
$jar = (Resolve-Path $args[0]).Path
$states = @($args | Select-Object -Skip 1)
if ($states.Count -eq 0) {
  $states = 'SUPER_SLOW', 'SLOW', 'NORMAL', 'FAST', 'SUPER_FAST', 'PAUSED', 'MINIMIZED', 'MINIMIZED_NO_PAUSE',
    'BACKGROUND', 'BACKGROUND_NO_PAUSE', 'COVERED', 'COVERED_NO_PAUSE', 'DIALOG'
}
$settle = if ($env:SETTLE) { $env:SETTLE } else { '15' }
$measure = if ($env:MEASURE) { $env:MEASURE } else { '60' }
$flags = if ($env:JAVA_FLAGS) { @($env:JAVA_FLAGS -split '\s+' | Where-Object { $_ }) } else { @() }

$work = Join-Path ([IO.Path]::GetTempPath()) "energy-$([guid]::NewGuid())"
New-Item -ItemType Directory -Path "$work\classes", "$work\home" | Out-Null
try {
  $sources = Get-ChildItem $PSScriptRoot -Filter *.java | ForEach-Object FullName
  javac -d "$work\classes" -cp $jar @sources
  if ($LASTEXITCODE -ne 0) { throw 'javac failed' }

  '| State | CPU s per minute | % of one core | Context switches/s | Energy impact | Package W | In state |'
  '|---|---:|---:|---:|---:|---:|---:|'
  foreach ($state in $states) {
    $out = "$work\$state.out"
    $log = "$work\$state.log"
    $arguments = @($flags) + @(
      '-cp', "`"$work\classes;$jar`"",
      '-Djava.util.prefs.PreferencesFactory=MemoryPreferences$Factory', "-Duser.home=`"$work\home`"",
      '-Duser.language=en', '-Duser.country=US', 'EnergyProbe', $state, $settle, $measure)
    Start-Process java -ArgumentList $arguments -NoNewWindow -Wait -RedirectStandardOutput $out -RedirectStandardError $log
    $row = Get-Content $out -ErrorAction SilentlyContinue | Where-Object { $_ -like '|*' }
    if ($row) { $row } else {
      "| $state | failed | | | | | |"
      Get-Content $log | Write-Warning
    }
  }
  Get-ChildItem $work -Filter *.log | Get-Content | Where-Object { $_ -match 'Renderer: ' } | Sort-Object -Unique
} finally {
  Remove-Item $work -Recurse -Force -ErrorAction SilentlyContinue
}
