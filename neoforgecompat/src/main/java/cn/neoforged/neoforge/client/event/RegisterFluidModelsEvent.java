package cn.neoforged.neoforge.client.event;

import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import net.minecraft.world.level.material.Fluid;
import cn.neoforged.bus.api.Event;

import java.util.Map;
import java.util.function.Supplier;

/**
 * NeoForge 兼容层：液体模型注册事件。
 *
 * <p>由 {@code FluidStateModelSetMixin} 在烘焙液体模型时触发。</p>
 */
public class RegisterFluidModelsEvent extends Event {
  private final Map<Fluid, FluidModel> models;
  private final MaterialBaker materials;

  public RegisterFluidModelsEvent(Map<Fluid, FluidModel> models, MaterialBaker materials) {
    this.models = models;
    this.materials = materials;
  }

  public void register(Supplier<? extends Fluid> fluid, FluidModel.Unbaked model) {
    register(fluid.get(), model);
  }

  public void register(Fluid fluid, FluidModel.Unbaked model) {
    FluidModel baked = model.bake(materials, fluid::toString);
    FluidModel previous = models.putIfAbsent(fluid, baked);
    if (previous != null) {
      throw new IllegalStateException("Duplicate FluidModel registration for Fluid " + fluid + " (old: " + previous + ", new: " + model + ")");
    }
  }
}
