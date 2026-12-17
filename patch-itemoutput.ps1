$root = 'd:\Mantle-Unofficial-26.1-Port-26.4\src\main\java\slimeknights\mantle'

# ItemOutput：ItemStackTemplate 需要 Holder<Item>
$p = Join-Path $root 'recipe\helper\ItemOutput.java'
$t = [System.IO.File]::ReadAllText($p)
$t = $t.Replace('new ItemStackTemplate(item, writeCount ? count : 1, DataComponentPatch.EMPTY)', 'new ItemStackTemplate(item.builtInRegistryHolder(), writeCount ? count : 1, DataComponentPatch.EMPTY)')
$t = $t.Replace('new ItemStackTemplate(stack.getItem(), writeCount ? stack.getCount() : 1, stack.getComponentsPatch())', 'new ItemStackTemplate(stack.getItem().builtInRegistryHolder(), writeCount ? stack.getCount() : 1, stack.getComponentsPatch())')
$t = $t.Replace('new ItemStackTemplate(preference.orElseThrow(), count, components)', 'new ItemStackTemplate(preference.orElseThrow().builtInRegistryHolder(), count, components)')
[System.IO.File]::WriteAllText($p, $t)
Write-Output 'patched ItemOutput'

# TagPreference：偏好结果类型
$p2 = Join-Path $root 'recipe\helper\TagPreference.java'
Write-Output (Select-String -Path $p2 -Pattern 'orElseThrow|Holder<Item>|Item> ' | Select-Object -First 5 | ForEach-Object { "L" + $_.LineNumber + ": " + $_.Line.Trim() })
