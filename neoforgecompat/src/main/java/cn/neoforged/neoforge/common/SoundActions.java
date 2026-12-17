package cn.neoforged.neoforge.common;

import net.minecraft.resources.Identifier;

/** NeoForge 兼容层：常用流体音效动作。 */
public final class SoundActions {
  public static final SoundAction BUCKET_EMPTY = new SoundAction(Identifier.fromNamespaceAndPath("neoforge", "bucket_empty"));
  public static final SoundAction BUCKET_FILL = new SoundAction(Identifier.fromNamespaceAndPath("neoforge", "bucket_fill"));
  public static final SoundAction FLUID_VAPORIZE = new SoundAction(Identifier.fromNamespaceAndPath("neoforge", "fluid_vaporize"));
  public static final SoundAction CAULDRON_DRIP = new SoundAction(Identifier.fromNamespaceAndPath("neoforge", "cauldron_drip"));

  private SoundActions() {
  }
}
