$root = 'd:\Mantle-Unofficial-26.1-Port-26.4\src\main\java'
$targets = @{
  'slimeknights\mantle\datagen\MantleTags.java' = @('Item')
  'slimeknights\mantle\registration\object\WoodBlockObject.java' = @('Item','Block')
  'slimeknights\mantle\registration\object\MetalItemObject.java' = @('Item','Block')
  'slimeknights\mantle\registration\object\FluidObject.java' = @('Fluid')
  'slimeknights\mantle\registration\object\FlowingFluidObject.java' = @('Fluid')
  'slimeknights\mantle\registration\object\BlockItemTagKey.java' = @('Item','Block')
  'slimeknights\mantle\recipe\data\IRecipeHelper.java' = @('Item')
}
foreach ($rel in $targets.Keys) {
  $path = Join-Path $root $rel
  if (-not (Test-Path $path)) { Write-Output "MISS $rel"; continue }
  $text = [System.IO.File]::ReadAllText($path)
  foreach ($kind in $targets[$rel]) {
    $text = $text.Replace("${kind}Tags.create(", "TagKey.create(net.minecraft.core.registries.Registries.$($kind.ToUpper()), ")
  }
  [System.IO.File]::WriteAllText($path, $text)
  Write-Output "patched $rel"
}
# compareNamespaced 替换
$files = @(
  'slimeknights\mantle\command\TagsForCommand.java',
  'slimeknights\mantle\recipe\helper\TagPreference.java'
)
foreach ($rel in $files) {
  $path = Join-Path $root $rel
  $text = [System.IO.File]::ReadAllText($path)
  $text = $text.Replace('Identifier::compareNamespaced', 'Identifier::compareTo').Replace('idA.compareNamespaced(idB)', 'idA.compareTo(idB)')
  [System.IO.File]::WriteAllText($path, $text)
  Write-Output "patched $rel"
}
