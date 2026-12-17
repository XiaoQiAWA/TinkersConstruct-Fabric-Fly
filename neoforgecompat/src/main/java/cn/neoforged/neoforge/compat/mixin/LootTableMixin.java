package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.level.storage.loot.LootTable;
import cn.neoforged.neoforge.common.extensions.ILootTableExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 运行期给战利品表补上按名字查询池的方法。 */
@Mixin(LootTable.class)
public abstract class LootTableMixin implements ILootTableExtension {
}
