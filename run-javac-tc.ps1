$root = 'd:\Mantle-Unofficial-26.1-Port-26.4'
$jdk = 'D:\jdk25arm64\bin'

$cp = (Get-Content (Join-Path $root 'compile-classpath.txt') -Raw).Trim()
$extra = @(
    (Join-Path $root 'neoforgecompat\build\javac-out'),
    (Join-Path $root 'build\javac-out')
) -join ';'
$lombok = Get-ChildItem "$env:USERPROFILE\.gradle\caches\modules-2\files-2.1\org.projectlombok\lombok" -Recurse -Filter 'lombok-1.18.*.jar' |
    Where-Object { $_.Name -notmatch 'sources|javadoc' } |
    Sort-Object Name -Descending | Select-Object -First 1
if ($lombok) { $extra = "$extra;$($lombok.FullName)" }
$jei = Get-ChildItem "$env:USERPROFILE\.gradle\caches\modules-2\files-2.1\mezz.jei" -Recurse -Filter 'jei-26.4-*.jar' -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -notmatch 'sources|javadoc' }
foreach ($jar in $jei) { $extra = "$extra;$($jar.FullName)" }
$cp = "$extra;$cp"
$cp = $cp -replace '\\', '/'

$sourceDir = Join-Path $root 'tconstruct\src\main\java'
$outDir = Join-Path $root 'tconstruct\build\javac-out'
$argFile = Join-Path $root 'javac-args-tc.txt'
$logFile = Join-Path $root 'javac-tc.log'

$sources = Get-ChildItem $sourceDir -Recurse -Filter *.java |
    ForEach-Object { '"' + ($_.FullName -replace '\\', '/') + '"' }
if (Test-Path $outDir) { Remove-Item $outDir -Recurse -Force }
New-Item -ItemType Directory -Path $outDir -Force | Out-Null
$out = $outDir -replace '\\', '/'

$argLines = @('-encoding', 'UTF-8', '-nowarn', '-Xmaxerrs', '5000', '-proc:full', '-d', "`"$out`"", '-cp', "`"$cp`"")
if ($lombok) { $argLines += @('-processorpath', "`"$($lombok.FullName -replace '\\','/')`"") }
$argLines += $sources
[System.IO.File]::WriteAllLines($argFile, $argLines)
cmd /c "`"$jdk\javac.exe`" @`"$argFile`" > `"$logFile`" 2>&1"

$count = (Get-Content $logFile | Select-String -Pattern '\.java:\d+: 错误:' | Measure-Object).Count
Write-Output "tconstruct errors: $count"
