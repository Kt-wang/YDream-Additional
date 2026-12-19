/*
 * 潜行右键末影发信器时，在物品 NBT 中保存维度和坐标。
 * 右键 ME 网络节点宿主方块（IInWorldGridNodeHost）时，将目标链接到已绑定的发信器。
 * 对已链接/待链接的目标再次右键则解除链接。跨维度使用无效。
 */
package ydream_additional.item.linker;

import ae2.api.networking.IInWorldGridNodeHost;
import ydream_additional.Tags;
import ydream_additional.tile.ender.TileEnderEmitter;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;

import java.util.List;

public class EnderLinkerItem extends Item {

    private static final String TAG_EMITTER_DIM = "emitterDim";
    private static final String TAG_EMITTER_POS = "emitterPos";

    public EnderLinkerItem() {
        setMaxStackSize(1);
        setTranslationKey("ender_linker");
        if (FMLCommonHandler.instance().getSide().isClient()) {
            // 图标和提示都以物品内保存的坐标为准，无需加载发信器所在区块。
            addPropertyOverride(new ResourceLocation(Tags.MOD_ID, "bound"),
                    (stack, world, player) -> hasEmitterPosition(stack.getTagCompound()) ? 1.0F : 0.0F);
        }
    }

    private static boolean hasEmitterPosition(NBTTagCompound tag) {
        return tag != null && tag.hasKey(TAG_EMITTER_POS);
    }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side,
                                           float hitX, float hitY, float hitZ, EnumHand hand) {
        if (hand != EnumHand.MAIN_HAND) return EnumActionResult.PASS;
        if (player == null) return EnumActionResult.PASS;
        if (world.isRemote) {
            return player.isSneaking() ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
        }

        ItemStack stack = player.getHeldItem(hand);
        TileEntity te = world.getTileEntity(pos);

        if (player.isSneaking() && te instanceof TileEnderEmitter) {
            // 绑定发信器：维度 + 坐标写入物品 NBT
            NBTTagCompound tag = stack.getTagCompound();
            if (tag == null) {
                tag = new NBTTagCompound();
                stack.setTagCompound(tag);
            }
            tag.setInteger(TAG_EMITTER_DIM, world.provider.getDimension());
            tag.setLong(TAG_EMITTER_POS, pos.toLong());
            player.sendStatusMessage(new TextComponentTranslation("ydream_additional.msg.item.ender_linker.bing_to_emitter"), true);
            return EnumActionResult.SUCCESS;
        } else if (!player.isSneaking() && te instanceof IInWorldGridNodeHost) {
            // 右键目标方块：完成/解除手动链接（未绑定或跨维度时直接吞掉交互）
            BlockPos emitterPos = getBoundEmitterPos(stack, world);
            if (emitterPos == null) return EnumActionResult.SUCCESS;

            TileEntity emitterTe = world.getTileEntity(emitterPos);
            if (emitterTe instanceof TileEnderEmitter) {
                TileEnderEmitter emitter = (TileEnderEmitter) emitterTe;
                if (emitter.getLinkedRenderPositionsSnapshot().contains(pos)
                        || emitter.getPendingRenderPositionsSnapshot().contains(pos)) {
                    TileEnderEmitter.removePosFromEmitter(emitter, pos);
                } else if (!emitter.getPos().equals(pos)) {
                    // 如果能成功添加的话，我们额外做一次移除，以实现类似换绑的功能
                    if (TileEnderEmitter.addPosToEmitter(emitter, pos, true, false)) {
                        TileEnderEmitter.removePosFromRecentEmitter(world, pos);
                        TileEnderEmitter.addPosToEmitter(emitter, pos, true, false);
                        player.sendStatusMessage(
                                new TextComponentTranslation("ydream_additional.msg.item.ender_linker.success_to_link"), true);
                    } else {
                        player.sendStatusMessage(
                                new TextComponentTranslation("ydream_additional.msg.item.ender_linker.failed_to_link"), true);
                    }
                }
            }
            return EnumActionResult.SUCCESS;
        }
        return EnumActionResult.PASS;
    }

    /** 读取绑定的发信器坐标；未绑定或跨维度时返回 null。 */
    private static BlockPos getBoundEmitterPos(ItemStack stack, World world) {
        NBTTagCompound tag = stack.getTagCompound();
        if (!hasEmitterPosition(tag)) return null;
        if (tag.getInteger(TAG_EMITTER_DIM) != world.provider.getDimension()) return null;
        return BlockPos.fromLong(tag.getLong(TAG_EMITTER_POS));
    }

    @Override
    public void addInformation(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        tooltip.add("§7" + net.minecraft.client.resources.I18n.format("ydream_additional.item.ender_linker.tooltip"));
        // 显示绑定的发信器位置；未绑定时显示未绑定状态（键与镜面连接器共用）
        NBTTagCompound tag = stack.getTagCompound();
        if (!hasEmitterPosition(tag)) {
            tooltip.add(net.minecraft.util.text.TextFormatting.GRAY
                    + net.minecraft.client.resources.I18n.format("ydream_additional.tooltip.unbound"));
        } else {
            BlockPos emitterPos = BlockPos.fromLong(tag.getLong(TAG_EMITTER_POS));
            tooltip.add(net.minecraft.util.text.TextFormatting.GRAY
                    + net.minecraft.client.resources.I18n.format("ydream_additional.tooltip.target",
                            emitterPos.getX(), emitterPos.getY(), emitterPos.getZ()));
        }
    }
}
