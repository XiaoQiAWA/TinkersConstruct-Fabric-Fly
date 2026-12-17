$root = 'd:\Mantle-Unofficial-26.1-Port-26.4'
$jdk = 'D:\jdk25arm64\bin'

function Compile-Project {
    param(
        [string]$Name,
        [string]$SourceDir,
        [string]$ClasspathFile,
        [string]$ExtraClasspath,
        [string]$OutDir,
        [string]$ArgFile,
        [string]$LogFile
    )
    $cp = (Get-Content $ClasspathFile -Raw).Trim()
    if ($ExtraClasspath) { $cp = "$ExtraClasspath;$cp" }
    $cp = $cp -replace '\\', '/'
    $sources = Get-ChildItem $SourceDir -Recurse -Filter *.java |
        Where-Object { $_.FullName -notmatch '\\mixins?\\' } |
        ForEach-Object { '"' + ($_.FullName -replace '\\', '/') + '"' }
    if (Test-Path $OutDir) { Remove-Item $OutDir -Recurse -Force }
    New-Item -ItemType Directory -Path $OutDir -Force | Out-Null
    $out = $OutDir -replace '\\', '/'
    $argLines = @('-encoding', 'UTF-8', '-nowarn', '-Xmaxerrs', '5000', '-proc:full', '-d', "`"$out`"", '-cp', "`"$cp`"") + $sources
    [System.IO.File]::WriteAllLines($ArgFile, $argLines)
    cmd /c "`"$jdk\javac.exe`" @`"$ArgFile`" > `"$LogFile`" 2>&1"
    $count = (Get-Content $LogFile | Select-String -Pattern '\.java:\d+: 错误:' | Measure-Object).Count
    Write-Output "$Name errors: $count"
}

Compile-Project -Name 'neoforgecompat' `
    -SourceDir (Join-Path $root 'neoforgecompat\src\main\java') `
    -ClasspathFile (Join-Path $root 'neoforgecompat\compile-classpath.txt') `
    -ExtraClasspath '' `
    -OutDir (Join-Path $root 'neoforgecompat\build\javac-out') `
    -ArgFile (Join-Path $root 'javac-args-compat.txt') `
    -LogFile (Join-Path $root 'javac-compat.log')

Compile-Project -Name 'mantle' `
    -SourceDir (Join-Path $root 'src\main\java') `
    -ClasspathFile (Join-Path $root 'compile-classpath.txt') `
    -ExtraClasspath (Join-Path $root 'neoforgecompat\build\javac-out') `
    -OutDir (Join-Path $root 'build\javac-out') `
    -ArgFile (Join-Path $root 'javac-args.txt') `
    -LogFile (Join-Path $root 'javac.log')
