/*
 * 扩展谐振样板供应器（36 样板槽）。
 */
package ydream_additional.tile.resonating;

import ydream_additional.init.YDreamBlocks;

import net.minecraft.item.ItemStack;

public class TileExtendedResonatingPatternProvider extends TileResonatingPatternProvider {

    @Override
    public boolean isExtended() {
        return true;
    }

    @Override
    public ItemStack getItemFromTile() {
        return new ItemStack(YDreamBlocks.EX_RESONATING_PATTERN_PROVIDER_BLOCK);
    }

    @Override
    public ItemStack getMainContainerIcon() {
        return new ItemStack(YDreamBlocks.EX_RESONATING_PATTERN_PROVIDER_BLOCK);
    }

    @Override
    public ae2.api.stacks.AEItemKey getTerminalIcon() {
        return ae2.api.stacks.AEItemKey.of(getMainContainerIcon());
    }
}
