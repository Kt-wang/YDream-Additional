/*
 * 右键末影接口方块 → 替换为扩展版（吸收配置36槽，保留TE数据）。
 */
package ydream_additional.item.upgrades;

import ydream_additional.init.YDreamBlocks;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public class ExtendedEnderInterfaceUpgradeItem extends UpgradeItem {

    public ExtendedEnderInterfaceUpgradeItem() {
        super();
        setTranslationKey("extended_ender_interface_upgrade");

        registerBlockReplaceInfo(() -> YDreamBlocks.ENDER_INTERFACE_BLOCK,
            () -> YDreamBlocks.EX_ENDER_INTERFACE_BLOCK);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        tooltip.add("§7" + net.minecraft.client.resources.I18n.format(
            "ydream_additional.item.extended_ender_interface_upgrade.tooltip"));
    }
}
