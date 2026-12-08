# 2026-12-08: worldgen benchmark (terrain rework Step 0). Fresh world, fixed seed, Chunky pre-generates a square of
# radius $Radius around 0,0 on the headless test server (run-server) while JFR records a CPU profile.
# Never touches the client saves or the live world: it uses its own world folder run-server/bench.
# Run from the repo root:  powershell -File tools/bench.ps1 -Label step0
param([string]$Label = "bench", [int]$Radius = 1000, [string]$Seed = "12345")
$ErrorActionPreference = "Stop"
$root  = (Get-Location).Path
$srv   = Join-Path $root "run-server"
$out   = Join-Path $root "bench-results"
New-Item -ItemType Directory -Force $out | Out-Null
$props = Join-Path $srv "server.properties"
$backup = Get-Content $props -Raw

function Set-Prop($text, $key, $val) { [regex]::Replace($text, "(?m)^$([regex]::Escape($key))=.*$", "$key=$val") }
function Send-Rcon([string[]]$cmds) { & java "$root/tools/Rcon.java" 25575 bench @cmds }

try {
    $p = $backup
    $p = Set-Prop $p "level-name" "bench"
    $p = Set-Prop $p "level-seed" $Seed
    $p = Set-Prop $p "enable-rcon" "true"
    $p = Set-Prop $p "rcon.password" "bench"
    [IO.File]::WriteAllText($props, $p)
    Remove-Item -Recurse -Force (Join-Path $srv "bench") -ErrorAction SilentlyContinue
    Remove-Item -Force (Join-Path $srv "logs/latest.log") -ErrorAction SilentlyContinue

    $gradleLog = Join-Path $out "$Label-gradle.log"
    $proc = Start-Process -FilePath "$root/gradlew.bat" -ArgumentList "--no-daemon","runServer","--console=plain" `
        -RedirectStandardOutput $gradleLog -RedirectStandardError "$gradleLog.err" -PassThru -WindowStyle Hidden
    $log = Join-Path $srv "logs/latest.log"
    $t0 = Get-Date
    while (-not ((Test-Path $log) -and (Select-String $log -Pattern 'Done \(' -Quiet))) {
        if ($proc.HasExited) { throw "server exited during startup, see $gradleLog" }
        if (((Get-Date) - $t0).TotalMinutes -gt 10) { throw "server start timed out" }
        Start-Sleep 3
    }
    Write-Output "server up after $([int]((Get-Date)-$t0).TotalSeconds)s"

    # the server JVM is the one whose working dir is run-server
    # (other JVMs, e.g. IntelliJ's, may refuse the attach: skip those)
    $serverPid = $null
    $ErrorActionPreference = "Continue"
    foreach ($line in (& jcmd -l 2>$null)) {
        $id = ($line -split ' ')[0]
        $sp = & cmd /c "jcmd $id VM.system_properties 2>nul"
        if ($sp | Select-String -SimpleMatch "user.dir=$($srv.Replace('\','\\').Replace(':','\:'))" -Quiet) { $serverPid = $id }
        elseif ($sp | Select-String -SimpleMatch "user.dir=$($srv.Replace('\','\\'))" -Quiet) { $serverPid = $id }
    }
    $ErrorActionPreference = "Stop"
    if (-not $serverPid) { throw "server JVM not found" }
    $jfr = Join-Path $out "$Label.jfr"
    & jcmd $serverPid JFR.start name=bench settings=profile "filename=$jfr" | Out-Null

    Send-Rcon @("chunky world minecraft:overworld", "chunky shape square", "chunky center 0 0", "chunky radius $Radius", "chunky start")
    $start = Get-Date
    while (-not (Select-String $log -Pattern 'Task finished for minecraft:overworld' -Quiet)) {
        if ($proc.HasExited) { throw "server died during generation" }
        Start-Sleep 5
    }
    $secs = ((Get-Date) - $start).TotalSeconds
    & jcmd $serverPid JFR.stop name=bench | Out-Null

    $fin = (Select-String $log -Pattern 'Task finished for minecraft:overworld' | Select-Object -Last 1).Line
    $chunks = if ($fin -match 'Processed: ([\d,]+)') { [int]($Matches[1] -replace ',','') } else { [math]::Pow([math]::Ceiling((2*$Radius+1)/16.0), 2) }
    $cps = [math]::Round($chunks / $secs, 1)
    $row = "{0}`t{1:yyyy-MM-dd HH:mm}`tseed {2}`tradius {3}`t{4} chunks`t{5:N0} s`t{6} chunks/s" -f $Label, (Get-Date), $Seed, $Radius, $chunks, $secs, $cps
    Add-Content (Join-Path $out "results.tsv") $row
    Write-Output $fin
    Write-Output $row
    # 2026-12-08: cave check (air under the surface per height band) on the generated area
    Send-Rcon @("cavecensus 600") | Tee-Object (Join-Path $out "$Label-cavecensus.txt")
    Send-Rcon @("stop")
    $proc.WaitForExit(120000) | Out-Null
}
finally {
    if ($proc -and -not $proc.HasExited) {   # failed half-way: don't leave the server running
        $ErrorActionPreference = "Continue"
        Send-Rcon @("stop") 2>$null
        $proc.WaitForExit(120000) | Out-Null
    }
    [IO.File]::WriteAllText($props, $backup)
}
