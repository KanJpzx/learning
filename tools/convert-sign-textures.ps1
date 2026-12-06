# Converts the hand-drawn 32x32 sign sheets in textures/block/<wood>_sign.png and
# textures/block/<wood>_hanging_sign.png into the 64x32 vanilla entity layouts that
# Minecraft actually renders: textures/entity/signs/<wood>.png and .../hanging/<wood>.png
# Usage:  powershell -File tools/convert-sign-textures.ps1 willow swamp_oak pine
param([Parameter(ValueFromRemainingArguments = $true)][string[]]$Woods)
Add-Type -AssemblyName System.Drawing
$tex = Join-Path $PSScriptRoot '..\src\main\resources\assets\meowskis\textures'

function Copy-Rect($src, $dst, $sx, $sy, $w, $h, $dx, $dy) {
    for ($y = 0; $y -lt $h; $y++) { for ($x = 0; $x -lt $w; $x++) {
        $dst.SetPixel($dx + $x, $dy + $y, $src.GetPixel($sx + $x, $sy + $y)) } }
}
function New-Sheet { $b = New-Object System.Drawing.Bitmap 64, 32, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb); $b }

foreach ($wood in $Woods) {
    # ---- standing / wall sign ----
    $p = Join-Path $tex "block\${wood}_sign.png"
    if (Test-Path $p) {
        $s = [System.Drawing.Bitmap]::FromFile((Resolve-Path $p)); $d = New-Sheet
        Copy-Rect $s $d 0 0 24 2    2 0     # board top
        Copy-Rect $s $d 0 28 24 2   26 0    # board bottom
        Copy-Rect $s $d 24 2 2 12   0 2     # board side
        Copy-Rect $s $d 0 2 24 12   2 2     # board front
        Copy-Rect $s $d 24 16 2 12  26 2    # board side
        Copy-Rect $s $d 0 16 24 12  28 2    # board back
        Copy-Rect $s $d 28 0 2 2    2 14    # stick top
        Copy-Rect $s $d 28 30 2 2   4 14    # stick bottom
        Copy-Rect $s $d 28 2 2 14   0 16    # stick sides
        Copy-Rect $s $d 30 2 2 14   2 16
        Copy-Rect $s $d 28 16 2 14  4 16
        Copy-Rect $s $d 30 16 2 14  6 16
        $d.Save((Join-Path $tex "entity\signs\$wood.png"), [System.Drawing.Imaging.ImageFormat]::Png)
        $s.Dispose(); $d.Dispose(); "converted $wood sign"
    } else { "skip: no $p" }

    # ---- hanging sign ----
    $p = Join-Path $tex "block\${wood}_hanging_sign.png"
    if (Test-Path $p) {
        $s = [System.Drawing.Bitmap]::FromFile((Resolve-Path $p)); $d = New-Sheet
        Copy-Rect $s $d 0 0 16 4    4 0     # plank top
        Copy-Rect $s $d 0 9 16 4    20 0    # plank bottom
        Copy-Rect $s $d 16 4 4 2    0 4     # plank end
        Copy-Rect $s $d 0 4 16 2    4 4     # plank front
        Copy-Rect $s $d 16 7 4 2    20 4    # plank end
        Copy-Rect $s $d 0 7 16 2    24 4    # plank back
        Copy-Rect $s $d 22 7 9 6    0 6     # straight chains
        Copy-Rect $s $d 20 0 12 6   14 6    # V chains
        Copy-Rect $s $d 2 14 14 2   2 12    # board top
        Copy-Rect $s $d 2 26 14 2   16 12   # board bottom
        Copy-Rect $s $d 0 16 32 10  0 14    # board sides/front/back
        $d.Save((Join-Path $tex "entity\signs\hanging\$wood.png"), [System.Drawing.Imaging.ImageFormat]::Png)
        $s.Dispose(); $d.Dispose(); "converted $wood hanging sign"
    } else { "skip: no $p" }
}
