package cn.neoforged.fml.common;

import cn.neoforged.api.distmarker.Dist;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** NeoForge 兼容层：模组主类标记（Fabric 下由入口点负责加载）。 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Mod {
  String value();

  Dist[] dist() default {};
}
