/*
 * Items that support scrolling through resonant target modes.
 */
package ydream_additional.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public interface IResonatingTargetModeItem {

    void scrollSelectedInputAndToast(EntityPlayer player, ItemStack stack, boolean next);
}
