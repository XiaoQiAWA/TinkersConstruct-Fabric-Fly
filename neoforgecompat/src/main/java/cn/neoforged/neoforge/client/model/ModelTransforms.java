package cn.neoforged.neoforge.client.model;

import com.mojang.math.Transformation;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

/** 兼容层：模型变换辅助。 */
public final class ModelTransforms {
  private ModelTransforms() {
  }

  /** 按变换矩阵旋转方块方向。 */
  public static Direction rotate(Transformation transformation, Direction direction) {
    Vector3f normal = transformation.getMatrix().transformDirection(new Vector3f(direction.step()));
    return Direction.getNearest((int) Math.signum(normal.x), (int) Math.signum(normal.y),
        (int) Math.signum(normal.z), direction);
  }
}
