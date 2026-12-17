$p = 'd:\Mantle-Unofficial-26.1-Port-26.4\src\main\java\slimeknights\mantle\client\model\util\MantleItemLayerGenerator.java'
$t = [System.IO.File]::ReadAllText($p)
$t = $t.Replace('private static void addHorizontalFaces(QuadCollection.Builder quads, ModelBaker.Interner interner,', 'private static void addHorizontalFaces(QuadCollection.Builder quads, ModelBaker baker,')
$t = $t.Replace('private static void addHorizontalQuad(QuadCollection.Builder quads, ModelBaker.Interner interner,', 'private static void addHorizontalQuad(QuadCollection.Builder quads, ModelBaker baker,')
$t = $t.Replace('private static void addVerticalFaces(QuadCollection.Builder quads, ModelBaker.Interner interner,', 'private static void addVerticalFaces(QuadCollection.Builder quads, ModelBaker baker,')
$t = $t.Replace('private static void addVerticalQuad(QuadCollection.Builder quads, ModelBaker.Interner interner,', 'private static void addVerticalQuad(QuadCollection.Builder quads, ModelBaker baker,')
$t = $t.Replace('addHorizontalQuad(quads, interner,', 'addHorizontalQuad(quads, baker,')
$t = $t.Replace('addVerticalQuad(quads, interner,', 'addVerticalQuad(quads, baker,')
$t = $t.Replace('FaceBakery.bakeQuad(interner, from, to, uvs, Quadrant.R0,', 'FaceBakery.bakeQuad(baker, from, to, uvs, Quadrant.R0,')
[System.IO.File]::WriteAllText($p, $t)
Write-Output 'phase2 done'
Select-String -Path $p -Pattern 'interner|faceData\)\)|bakeQuad\(' | Select-Object -First 14 | ForEach-Object { "L" + $_.LineNumber + ": " + $_.Line.Trim() }
