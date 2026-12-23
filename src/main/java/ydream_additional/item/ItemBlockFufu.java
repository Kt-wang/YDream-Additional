package ydream_additional.item;

import ydream_additional.block.decoration.BlockFufu;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public final class ItemBlockFufu extends ItemBlock {

    public ItemBlockFufu(BlockFufu block) {
        super(block);
        setHasSubtypes(true);
    }

    @Override
    public int getMetadata(int damage) {
        return damage & (BlockFufu.EXPRESSION_COUNT - 1);
    }

    // 原版 LayerCustomHead 会按物品模型的 display.head 渲染头部槽中的方块物品。
    @Override
    public EntityEquipmentSlot getEquipmentSlot(ItemStack stack) {
        return EntityEquipmentSlot.HEAD;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!player.getItemStackFromSlot(EntityEquipmentSlot.HEAD).isEmpty()) {
            return new ActionResult<>(EnumActionResult.PASS, stack);
        }

        // 放置失败后也可能进入此方法。按原版方块交互距离检查，避免误戴。
        double reach = player.getEntityAttribute(EntityPlayer.REACH_DISTANCE).getAttributeValue()
            - (player.isCreative() ? 0.0 : 0.5);
        Vec3d eyes = player.getPositionEyes(1.0F);
        if (world.rayTraceBlocks(eyes, eyes.add(player.getLookVec().scale(reach))) != null) {
            return new ActionResult<>(EnumActionResult.PASS, stack);
        }

        if (!world.isRemote) {
            ItemStack hat = stack.copy();
            hat.setCount(1);
            player.setItemStackToSlot(EntityEquipmentSlot.HEAD, hat);
            if (!player.isCreative()) {
                stack.shrink(1);
            }
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag) {
        super.addInformation(stack, world, tooltip, flag);
        String expression = I18n.format("ydream_additional." + getRegistryName().getPath()
            + ".expression." + getMetadata(stack.getItemDamage()));
        tooltip.add(TextFormatting.GRAY + I18n.format("ydream_additional.tooltip.fufu.expression", expression));
        tooltip.add(TextFormatting.GRAY + I18n.format("ydream_additional.tooltip.fufu.usage"));
    }
}
