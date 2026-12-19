package cn.neoforged.neoforge.fluids;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import cn.neoforged.bus.api.Event;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * NeoForge 兼容层：炼药锅液体内容注册事件。
 *
 * <p>Fabric 上没有对应的原版扩展点，这里仅记录注册数据。</p>
 */
public class RegisterCauldronFluidContentEvent extends Event {
  private final Map<Block, Content> contents = new LinkedHashMap<>();

  public void register(Block block, Fluid fluid, int amount, IntegerProperty levelProperty) {
    if (contents.containsKey(block)) {
      throw new IllegalArgumentException("Cannot register a second fluid content for " + block);
    }
    contents.put(block, new Content(fluid, amount, levelProperty));
    // 写入实际的炼药锅内容映射（重复注册会抛出与原版 NeoForge 一致的异常）
    CauldronFluidContent.register(block, fluid, amount, levelProperty);
  }

  public Map<Block, Content> getContents() {
    return contents;
  }

  public record Content(Fluid fluid, int amount, IntegerProperty levelProperty) {
  }
}
