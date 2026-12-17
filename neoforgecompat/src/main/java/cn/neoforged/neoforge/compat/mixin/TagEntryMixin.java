package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagEntry;
import cn.neoforged.neoforge.common.extensions.ITagEntryExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

/** 为 {@link TagEntry} 提供 NeoForge 的只读访问器。 */
@Mixin(TagEntry.class)
public abstract class TagEntryMixin implements ITagEntryExtension {
  @Shadow
  @Final
  private Identifier id;

  @Shadow
  @Final
  private boolean tag;

  @Shadow
  @Final
  private boolean required;

  /**
   * 数据生成阶段跳过缺失引用校验。
   *
   * <p>{@code c:} 约定标签由 NeoForge 提供，Fabric 侧没有这些基础数据；
   * 运行期仍沿用原版校验。</p>
   */
  @Inject(method = "verifyIfPresent", at = @At("HEAD"), cancellable = true)
  private void neocompat$skipMissingReferencesInDatagen(Predicate<Identifier> tagPredicate,
                                                        Predicate<Identifier> elementPredicate,
                                                        CallbackInfoReturnable<Boolean> callback) {
    if (System.getProperty("fabric-api.datagen") != null) {
      callback.setReturnValue(true);
    }
  }

  @Override
  public boolean isTag() {
    return this.tag;
  }

  @Override
  public boolean isRequired() {
    return this.required;
  }

  @Override
  public Identifier getId() {
    return this.id;
  }
}
