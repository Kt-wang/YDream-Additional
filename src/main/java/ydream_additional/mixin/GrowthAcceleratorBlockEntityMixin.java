/*
 * Accelerates CrystalSeedItem growth when seeds are in water near a GrowthAccelerator.
 * 在 TileGrowthAccelerator.onTick(int) 结束时执行。
 */
package ydream_additional.mixin;

import ae2.tile.misc.TileGrowthAccelerator;
import ydream_additional.item.crystal.CrystalSeedItem;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = TileGrowthAccelerator.class, remap = false)
public abstract class GrowthAcceleratorBlockEntityMixin extends TileEntity {

    @Inject(method = "onTick", at = @At("TAIL"), remap = false)
    private void ydream_additional$onTick(int ticksSinceLastCall, CallbackInfo ci) {
        if (this.getWorld() == null || this.getWorld().isRemote) return;

        BlockPos pos = this.getPos();
        double range = 2.0;
        AxisAlignedBB box = new AxisAlignedBB(pos).grow(range);
        List<EntityItem> items = this.getWorld().getEntitiesWithinAABB(
                EntityItem.class, box,
                e -> (!e.getItem().isEmpty() && e.getItem().getItem() instanceof CrystalSeedItem && e.isInWater()));

        for (EntityItem item : items) {
            ItemStack grown = CrystalSeedItem.grow(item.getItem(), ticksSinceLastCall);
            item.setItem(grown);
        }
    }
}
