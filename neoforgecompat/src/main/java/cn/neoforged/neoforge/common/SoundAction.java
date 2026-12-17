package cn.neoforged.neoforge.common;

import net.minecraft.resources.Identifier;

/** NeoForge 兼容层：流体音效动作。 */
public record SoundAction(Identifier name) {
  public SoundAction {
    if (name == null) {
      throw new IllegalArgumentException("Sound action name cannot be null");
    }
  }

  @Override
  public String toString() {
    return name.toString();
  }
}
