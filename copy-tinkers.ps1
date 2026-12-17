$src = 'D:\Tinkers-Construct-Unofficial-26.1-Port-26.4\src\main\java'
$dst = 'd:\Mantle-Unofficial-26.1-Port-26.4\tconstruct\src\main\java'

if (Test-Path $dst) { Remove-Item $dst -Recurse -Force }
New-Item -ItemType Directory -Path $dst -Force | Out-Null

$exclude = @(
  '\slimeknights\tconstruct\plugin\jsonthings\',
  '\slimeknights\tconstruct\plugin\DietPlugin.java',
  '\slimeknights\tconstruct\plugin\ImmersiveEngineeringPlugin.java',
  '\slimeknights\tconstruct\common\data\FakeRegistryEntry.java'
)

$count = 0
Get-ChildItem $src -Recurse -Filter *.java | ForEach-Object {
  $full = $_.FullName
  foreach ($e in $exclude) { if ($full.Replace('/','\').Contains($e)) { return } }
  $rel = $full.Substring($src.Length + 1)
  $target = Join-Path $dst $rel
  New-Item -ItemType Directory -Path (Split-Path $target -Parent) -Force | Out-Null
  $text = [System.IO.File]::ReadAllText($full)
  $text = $text -replace 'net\.neoforged', 'cn.neoforged'
  [System.IO.File]::WriteAllText($target, $text, (New-Object System.Text.UTF8Encoding($false)))
  $count++
}
"copied $count java files"
