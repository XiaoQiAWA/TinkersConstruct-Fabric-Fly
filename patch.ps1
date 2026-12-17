param(
    [Parameter(Mandatory = $true)][string]$File,
    [Parameter(Mandatory = $true)][string[]]$From,
    [Parameter(Mandatory = $true)][string[]]$To
)
$path = $File
if (-not (Test-Path $path)) { Write-Output "MISS $File"; exit 1 }
$text = [System.IO.File]::ReadAllText($path)
for ($i = 0; $i -lt $From.Count; $i++) {
    $f = $From[$i]
    $t = $To[$i]
    if ($text.Contains($f)) { $text = $text.Replace($f, $t) } else { Write-Output "  miss: $f" }
}
[System.IO.File]::WriteAllText($path, $text)
Write-Output "patched $File"
