/*
 * 扩展版末影接口（吸收配置 36 槽）。
 */
package ydream_additional.tile.ender;

import ydream_additional.init.YDreamBlocks;

import net.minecraft.item.ItemStack;

public class TileExtendedEnderInterface extends TileEnderInterface {

    @Override
    public boolean isExtended() {
        return true;
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(YDreamBlocks.EX_ENDER_INTERFACE_BLOCK);
    }

    @Override
    public ItemStack getItemFromTile() {
        return new ItemStack(YDreamBlocks.EX_ENDER_INTERFACE_BLOCK);
    }
}
