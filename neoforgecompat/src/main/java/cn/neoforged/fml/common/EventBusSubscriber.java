package cn.neoforged.fml.common;

import cn.neoforged.api.distmarker.Dist;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** NeoForge 兼容层：事件订阅类标记。 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface EventBusSubscriber {
  String modid() default "";

  Dist[] value() default {Dist.CLIENT, Dist.DEDICATED_SERVER};

  Bus bus() default Bus.GAME;

  enum Bus {
    MOD,
    GAME
  }
}
