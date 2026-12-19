/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package cn.neoforged.neoforge.transfer.fluid;

import java.util.Objects;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;
import cn.neoforged.neoforge.fluids.FluidInstance;
import cn.neoforged.neoforge.transfer.ItemAccessResourceHandler;
import cn.neoforged.neoforge.transfer.access.ItemAccess;
import cn.neoforged.neoforge.transfer.item.ItemResource;

/**
 * A handler for empty and filled buckets.
 * Swaps between empty bucket and filled bucket of the correct type.
 */
public final class BucketResourceHandler extends ItemAccessResourceHandler<FluidResource> {
    public BucketResourceHandler(ItemAccess itemAccess) {
        super(itemAccess, 1);
    }

    @Override
    protected FluidResource getResourceFrom(ItemResource accessResource, int index) {
        if (accessResource.getItem() instanceof BucketItem bucketItem) {
            return FluidResource.of(bucketItem.getContent());
        } else if (accessResource.is(Items.MILK_BUCKET) && cn.neoforged.neoforge.common.NeoForgeMod.MILK.isBound()) {
            return FluidResource.of(cn.neoforged.neoforge.common.NeoForgeMod.MILK.get());
        } else {
            return FluidResource.EMPTY;
        }
    }

    @Override
    protected int getAmountFrom(ItemResource accessResource, int index) {
        var resource = getResourceFrom(accessResource, index);
        return resource.isEmpty() ? 0 : FluidInstance.BUCKET_VOLUME;
    }

    @Override
    protected ItemResource update(ItemResource accessResource, int index, FluidResource newResource, int newAmount) {
        if (newAmount == 0) {
            return ItemResource.of(Items.BUCKET);
        } else if (newAmount != FluidInstance.BUCKET_VOLUME) {
            return ItemResource.EMPTY;
        } else {
            var newStack = newResource.toStack(newAmount);
            return ItemResource.of(newStack.getFluid().getBucket(newStack));
        }
    }

    @Override
    protected int getCapacity(int index, FluidResource resource) {
        Objects.checkIndex(index, size());
        return FluidInstance.BUCKET_VOLUME;
    }
}
