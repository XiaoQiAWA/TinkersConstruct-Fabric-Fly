package cn.neoforged.neoforge.common.extensions;

import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;

/** 兼容层：注入到 {@link Slot} 的 NeoForge 扩展。 */
public interface ISlotExtension {
  /** 槽位背景图标存储（原版槽位没有可写字段）。 */
  Map<Slot, Identifier> BACKGROUNDS = Collections.synchronizedMap(new IdentityHashMap<>());

  /** 槽位在容器中的索引。 */
  default int getSlotIndex() {
    return ((Slot) this).index;
  }

  /** 设置槽位无物品时显示的图标。 */
  default Slot setBackground(@Nullable Identifier background) {
    Slot self = (Slot) this;
    if (background == null) {
      BACKGROUNDS.remove(self);
    } else {
      BACKGROUNDS.put(self, background);
    }
    return self;
  }

  /** 供 Mixin 查询设置的背景图标。 */
  @Nullable
  static Identifier backgroundOf(Slot slot) {
    return BACKGROUNDS.get(slot);
  }
}
