$p = 'd:\Mantle-Unofficial-26.1-Port-26.4\src\main\java\slimeknights\mantle\util\CombatHelper.java'
$t = [System.IO.File]::ReadAllText($p)
$t = $t.Replace('mainStack.getAttributeModifiers().forEach(EquipmentSlot.MAINHAND', 'mainStack.forEachModifier(EquipmentSlot.MAINHAND')
$t = $t.Replace('stack.getAttributeModifiers().forEach(EquipmentSlot.MAINHAND', 'stack.forEachModifier(EquipmentSlot.MAINHAND')
$t = $t.Replace('stack.getSweepHitBox(player, target)', 'target.getBoundingBox().inflate(1.0D, 0.25D, 1.0D)')
[System.IO.File]::WriteAllText($p, $t)
Write-Output 'patched CombatHelper'
