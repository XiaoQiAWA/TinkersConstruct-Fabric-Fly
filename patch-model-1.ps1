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

Patch 'NativeRetexturedBlockStateModel.java' @(
  @('this.fallback = SimpleModelWrapper.bake(baker, resolved, modelState);', 'this.fallback = SimpleModelWrapper.bake(baker, definition.model, modelState);'),
  @('private static final class Baked implements BlockStateModel {', 'private static final class Baked implements ContextualBlockStateModel {'),
  @('import net.neoforged.neoforge.client.model.ExtraFaceData;', "import net.neoforged.neoforge.client.model.ContextualBlockStateModel;`nimport net.neoforged.neoforge.client.model.ExtraFaceData;`nimport net.neoforged.neoforge.client.model.FaceDataStore;`nimport net.neoforged.neoforge.client.model.ModelDataAccess;"),
  @('level.getModelData(pos)', 'ModelDataAccess.get(level, pos)'),
  @("          textures, baker, modelState, resolved, resolved.getTopAdditionalProperties()`n      );", "          textures, baker, modelState, resolved`n      );"),
  @('face.faceData()', 'FaceDataStore.faceData(face)'),
  @('element.faceData()', 'FaceDataStore.elementData(element)'),
  @("      return new CuboidFace(`n          face.cullForDirection(), face.tintIndex(), face.texture(), face.uvs(), face.rotation(), data, new MutableObject<>()`n      );", "      return FaceDataStore.withFaceData(`n          new CuboidFace(face.cullForDirection(), face.tintIndex(), face.texture(), face.uvs(), face.rotation()), data`n      );"),
  @("        result.add(new CuboidModelElement(`n            element.from(), element.to(), faces, element.rotation(), element.shadeDirectionOverride(), element.lightEmission(), colorData.applyTo(FaceDataStore.elementData(element))`n        ));", "        result.add(FaceDataStore.withElementData(new CuboidModelElement(`n            element.from(), element.to(), faces, element.rotation(), element.shadeDirectionOverride(), element.lightEmission()`n        ), colorData.applyTo(FaceDataStore.elementData(element))));")
)
