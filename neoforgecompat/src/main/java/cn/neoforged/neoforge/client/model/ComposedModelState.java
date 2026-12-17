package cn.neoforged.neoforge.client.model;

import com.mojang.math.Transformation;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.core.Direction;
import org.joml.Matrix4fc;

/** NeoForge 兼容层：在现有模型变换之前再叠加一层变换。 */
public record ComposedModelState(ModelState parent, Transformation transformation) implements ModelState {
  public ComposedModelState(ModelState parent, Transformation transformation) {
    this.parent = parent;
    this.transformation = parent.transformation().compose(transformation);
  }

  @Override
  public Matrix4fc faceTransformation(Direction side) {
    return parent.faceTransformation(side);
  }

  @Override
  public Matrix4fc inverseFaceTransformation(Direction side) {
    return parent.inverseFaceTransformation(side);
  }
}
