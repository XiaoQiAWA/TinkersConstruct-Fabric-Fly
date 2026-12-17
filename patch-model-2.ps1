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

$imports = "import net.neoforged.neoforge.client.model.FaceDataStore;"

Patch 'NativeColoredBlockStateModel.java' @(
  @('import net.neoforged.neoforge.client.model.ExtraFaceData;', "import net.neoforged.neoforge.client.model.ExtraFaceData;`n$imports"),
  @('SimpleModelWrapper.bake(modelBaker, resolved, state)', 'SimpleModelWrapper.bake(modelBaker, model, state)'),
  @("          textures, modelBaker, state, resolved, resolved.getTopAdditionalProperties()", "          textures, modelBaker, state, resolved"),
  @('face.faceData()', 'FaceDataStore.faceData(face)'),
  @('element.faceData()', 'FaceDataStore.elementData(element)'),
  @("        faces.put(entry.getKey(), new CuboidFace(`n            face.cullForDirection(), face.tintIndex(), face.texture(), face.uvs(), face.rotation(),`n            faceData, new MutableObject<>()`n        ));", "        faces.put(entry.getKey(), FaceDataStore.withFaceData(`n            new CuboidFace(face.cullForDirection(), face.tintIndex(), face.texture(), face.uvs(), face.rotation()),`n            faceData`n        ));"),
  @("      result.add(new CuboidModelElement(`n          element.from(), element.to(), faces, element.rotation(), element.shadeDirectionOverride(), element.lightEmission(), elementData`n      ));", "      result.add(FaceDataStore.withElementData(new CuboidModelElement(`n          element.from(), element.to(), faces, element.rotation(), element.shadeDirectionOverride(), element.lightEmission()`n      ), elementData));")
)
