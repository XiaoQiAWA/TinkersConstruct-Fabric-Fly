package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.data.DataGenerator;
import cn.neoforged.neoforge.common.extensions.IDataGeneratorExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 运行期暴露数据生成器的输出根。 */
@Mixin(DataGenerator.class)
public abstract class DataGeneratorMixin implements IDataGeneratorExtension {
}
