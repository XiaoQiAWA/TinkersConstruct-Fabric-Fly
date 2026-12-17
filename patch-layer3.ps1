$p = 'd:\Mantle-Unofficial-26.1-Port-26.4\src\main\java\slimeknights\mantle\client\model\util\MantleItemLayerGenerator.java'
$t = [System.IO.File]::ReadAllText($p)
$t = $t.Replace('Direction.NORTH, modelState, null, faceData));', 'Direction.NORTH, modelState, null, faceData.lightEmission()));')
$t = $t.Replace('Direction.SOUTH, modelState, null, faceData));', 'Direction.SOUTH, modelState, null, faceData.lightEmission()));')
$t = $t.Replace('materialInfo, direction, modelState, null, faceData));', 'materialInfo, direction, modelState, null, faceData.lightEmission()));')
[System.IO.File]::WriteAllText($p, $t)
Write-Output 'phase3 done'
