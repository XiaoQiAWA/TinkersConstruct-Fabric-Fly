$p = 'd:\Mantle-Unofficial-26.1-Port-26.4\src\main\java\slimeknights\mantle\client\model\util\MantleItemLayerGenerator.java'
$t = [System.IO.File]::ReadAllText($p)
$t = $t.Replace(
  '      material, transparency, tintIndex, null, faceData.lightEmission(), faceData.ambientOcclusion()));',
  '      material, transparency, tintIndex, null, faceData.lightEmission()));')
$t = $t.Replace("FaceBakery.bakeQuad(interner, from, to,`n      new CuboidFace.UVs(16, 0, 0, 16), Quadrant.R0, materialInfo,`n      Direction.NORTH, modelState, null, faceData));", "FaceBakery.bakeQuad(baker, from, to,`n      new CuboidFace.UVs(16, 0, 0, 16), Quadrant.R0, materialInfo,`n      Direction.NORTH, modelState, null, faceData.lightEmission()));")
$t = $t.Replace("FaceBakery.bakeQuad(interner, from, to,`n      new CuboidFace.UVs(0, 0, 16, 16), Quadrant.R0, materialInfo,`n      Direction.SOUTH, modelState, null, faceData));", "FaceBakery.bakeQuad(baker, from, to,`n      new CuboidFace.UVs(0, 0, 16, 16), Quadrant.R0, materialInfo,`n      Direction.SOUTH, modelState, null, faceData.lightEmission()));")
$t = $t.Replace('addHorizontalFaces(quads, interner, modelState, materialInfo, faceData,', 'addHorizontalFaces(quads, baker, modelState, materialInfo, faceData,')
$t = $t.Replace('addVerticalFaces(quads, interner, modelState, materialInfo, faceData,', 'addVerticalFaces(quads, baker, modelState, materialInfo, faceData,')
[System.IO.File]::WriteAllText($p, $t)
Write-Output 'phase1 done'
Select-String -Path $p -Pattern 'interner|ModelBaker.ModelBaker|ModelBaker,' | Select-Object -First 12 | ForEach-Object { "L" + $_.LineNumber + ": " + $_.Line.Trim() }
