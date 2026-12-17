$root = 'd:\Mantle-Unofficial-26.1-Port-26.4\src\main\java\slimeknights\mantle'
function Patch($rel, $pairs) {
  $path = Join-Path $root $rel
  if (-not (Test-Path $path)) { Write-Output "MISS $rel"; return }
  $text = [System.IO.File]::ReadAllText($path)
  foreach ($pair in $pairs) {
    $from = $pair[0]; $to = $pair[1]
    if ($text.Contains($from)) { $text = $text.Replace($from, $to) } else { Write-Output "  miss in ${rel}: $from" }
  }
  [System.IO.File]::WriteAllText($path, $text)
  Write-Output "patched $rel"
}

Patch 'Mantle.java' @(
  @('.flatMap(type -> type.getValidBlocks().stream())', '.flatMap(type -> type.validBlocks.stream())'),
  @('PackOutput packOutput = generator.getPackOutput();', 'PackOutput packOutput = generator.vanillaPackOutput;'),
  @('var output = event.getGenerator().getPackOutput();', 'var output = event.getGenerator().vanillaPackOutput;')
)

Patch 'data\GenericDataProvider.java' @(
  @('this(generator.getPackOutput(), type, folder, gson);', 'this(generator.vanillaPackOutput, type, folder, gson);')
)

# ModuleScreen：为外部模块提供坐标访问
Patch 'client\screen\ModuleScreen.java' @(
  @('  public abstract class ModuleScreen', '  /** 供 {@link MultiModuleScreen} 布局使用的左上角 X 坐标。 */`n  public int getLeftPos() { return leftPos; }`n`n  /** 供 {@link MultiModuleScreen} 布局使用的左上角 Y 坐标。 */`n  public int getTopPos() { return topPos; }`n`n  public abstract class ModuleScreen')
)
