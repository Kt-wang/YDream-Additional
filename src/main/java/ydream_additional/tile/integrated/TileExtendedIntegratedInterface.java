/*
 * 扩展版集成接口（36槽）。
 */
package ydream_additional.tile.integrated;

import ydream_additional.init.YDreamBlocks;

import net.minecraft.item.ItemStack;

public class TileExtendedIntegratedInterface extends TileIntegratedInterface {

    @Override
    public boolean isExtended() {
        return true;
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(YDreamBlocks.EX_INTEGRATED_INTERFACE_BLOCK);
    }

    @Override
    public ItemStack getItemFromTile() {
        return new ItemStack(YDreamBlocks.EX_INTEGRATED_INTERFACE_BLOCK);
    }
}
