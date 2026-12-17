$root = 'd:\Mantle-Unofficial-26.1-Port-26.4\src\main\java\slimeknights\mantle\client\model'
function Patch($rel, $pairs) {
  $path = Join-Path $root $rel
  if (-not (Test-Path $path)) { Write-Output "MISS $rel"; return }
  $text = [System.IO.File]::ReadAllText($path)
  foreach ($pair in $pairs) {
    if ($text.Contains($pair[0])) { $text = $text.Replace($pair[0], $pair[1]) }
    else { Write-Output "  miss in ${rel}: $($pair[0])" }
  }
  [System.IO.File]::WriteAllText($path, $text)
  Write-Output "patched $rel"
}

Patch 'connected\NativeConnectedBlockStateModel.java' @(
  @('import net.neoforged.neoforge.client.model.ExtraFaceData;', "import net.neoforged.neoforge.client.model.ContextualBlockStateModel;`nimport net.neoforged.neoforge.client.model.ExtraFaceData;`nimport net.neoforged.neoforge.client.model.FaceDataStore;`nimport net.neoforged.neoforge.client.model.ModelTransforms;"),
  @('SimpleModelWrapper.bake(modelBaker, resolved, state)', 'SimpleModelWrapper.bake(modelBaker, model, state)'),
  @("        slots, modelBaker, modelState, resolved, resolved.getTopAdditionalProperties()", "        slots, modelBaker, modelState, resolved"),
  @('original.faceData()', 'FaceDataStore.faceData(original)'),
  @('element.faceData()', 'FaceDataStore.elementData(element)'),
  @("        CuboidFace remapped = new CuboidFace(`n            original.cullForDirection(), original.tintIndex(), remappedTexture,`n            original.uvs(), original.rotation(), faceData, new MutableObject<>()`n        );", "        CuboidFace remapped = FaceDataStore.withFaceData(new CuboidFace(`n            original.cullForDirection(), original.tintIndex(), remappedTexture,`n            original.uvs(), original.rotation()`n        ), faceData);"),
  @("      return new CuboidModelElement(`n          element.from(), element.to(), faces, element.rotation(), element.shadeDirectionOverride(), element.lightEmission(), elementFaceData`n      );", "      return FaceDataStore.withElementData(new CuboidModelElement(`n          element.from(), element.to(), faces, element.rotation(), element.shadeDirectionOverride(), element.lightEmission()`n      ), elementFaceData);"),
  @('private static final class Baked implements BlockStateModel {', 'private static final class Baked implements ContextualBlockStateModel {'),
  @('transformation.rotateTransform(direction)', 'ModelTransforms.rotate(transformation, direction)')
)

Patch 'NativeCompositeBlockStateModel.java' @(
  @('SimpleModelWrapper.bake(modelBaker, resolved, state)', 'SimpleModelWrapper.bake(modelBaker, model, state)')
)
