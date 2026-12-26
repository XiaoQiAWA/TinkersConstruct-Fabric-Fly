/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package cn.neoforged.neoforge.event.entity.player;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 玩家销毁物品（工具/盾牌损坏、物品被消耗等）时广播的事件。
 *
 * <p>对应 NeoForge 的 {@code PlayerDestroyItemEvent}，由
 * {@code EventHooks#onPlayerDestroyItem} 触发。</p>
 */
public class PlayerDestroyItemEvent extends PlayerEvent {
  private final ItemStack original;
  @Nullable
  private final InteractionHand hand;

  public PlayerDestroyItemEvent(Player player, ItemStack original, @Nullable InteractionHand hand) {
    super(player);
    this.original = original;
    this.hand = hand;
  }

  /** {@return 物品被销毁前的原始物品栈} */
  public ItemStack getOriginal() {
    return this.original;
  }

  /** {@return 持有该物品的手，非手持销毁时为 {@code null}} */
  @Nullable
  public InteractionHand getHand() {
    return this.hand;
  }
}
