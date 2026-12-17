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

# FluidRenderer：液体着色来源与发光等级
$fluidRenderer = @(
  @('fluidModel.fluidTintSource() == null ? -1 : fluidModel.fluidTintSource().colorAsStack(fluid)',
    'net.neoforged.neoforge.client.fluid.FluidModelCompat.tintSource(fluidModel) == null ? -1 : net.neoforged.neoforge.client.fluid.FluidModelCompat.tintSource(fluidModel).colorAsStack(fluid)'),
  @('baked.fluidTintSource() == null ? -1 : baked.fluidTintSource().colorAsStack(fluid)',
    'net.neoforged.neoforge.client.fluid.FluidModelCompat.tintSource(baked) == null ? -1 : net.neoforged.neoforge.client.fluid.FluidModelCompat.tintSource(baked).colorAsStack(fluid)'),
  @('fluid.getFluid().getLightEmission()', 'net.neoforged.neoforge.fluids.FluidCompat.lightEmission(fluid.getFluid())')
)
Patch 'client\render\FluidRenderer.java' $fluidRenderer

# FluidContainerModel：着色来源、发光等级
Patch 'client\model\FluidContainerModel.java' @(
  @('fluid.getFluid().getLightEmission()', 'net.neoforged.neoforge.fluids.FluidCompat.lightEmission(fluid.getFluid())'),
  @("    if (model.fluidTintSource() != null) {`n      return model.fluidTintSource().colorAsStack(fluid);", "    net.neoforged.neoforge.client.fluid.FluidTintSource tint = net.neoforged.neoforge.client.fluid.FluidModelCompat.tintSource(model);`n    if (tint != null) {`n      return tint.colorAsStack(fluid);")
)
