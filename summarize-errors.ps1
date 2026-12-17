$root = 'd:\Mantle-Unofficial-26.1-Port-26.4'
$lines = Get-Content (Join-Path $root 'javac.log')
$records = @()
for ($i = 0; $i -lt $lines.Count; $i++) {
    if ($lines[$i] -match '^(.*?\.java):(\d+): (错误|warning): (.*)$') {
        $file = $Matches[1] -replace [regex]::Escape("$root\src\main\java\"), ''
        $msg = $Matches[4]
        $detail = ''
        for ($j = $i + 1; $j -lt [Math]::Min($i + 6, $lines.Count); $j++) {
            if ($lines[$j] -match '^\s+符号:|^\s+位置:|^\s+其中|^\s+要求:|^\s+找到:|^\s+原因:') { $detail += ' // ' + $lines[$j].Trim() }
        }
        $records += [pscustomobject]@{ File = $file; Line = [int]$Matches[2]; Msg = $msg; Detail = $detail }
    }
}
$records | Group-Object File | Sort-Object { $_.Group.Count } -Descending | ForEach-Object {
    "=== $($_.Name) ($($_.Group.Count)) ==="
    $_.Group | ForEach-Object { "  L$($_.Line): $($_.Msg)$($_.Detail)" }
} | Set-Content -Encoding utf8 (Join-Path $root 'errors-by-file.txt')
(Get-Content (Join-Path $root 'errors-by-file.txt')).Count
