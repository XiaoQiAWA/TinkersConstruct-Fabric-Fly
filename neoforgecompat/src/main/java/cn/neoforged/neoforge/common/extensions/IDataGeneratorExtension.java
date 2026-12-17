package cn.neoforged.neoforge.common.extensions;

import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;

/** 兼容层：注入到 {@link DataGenerator} 的 NeoForge 扩展。 */
public interface IDataGeneratorExtension {
  /** 数据生成器的输出根。 */
  default PackOutput getPackOutput() {
    return ((DataGenerator) this).vanillaPackOutput;
  }
}
