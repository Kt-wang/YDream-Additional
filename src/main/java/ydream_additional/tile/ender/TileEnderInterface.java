/*
 * 常规 ME 接口能力 + 掉落物吸收。复用 TileIntegratedInterface 的宿主实现。
 */
package ydream_additional.tile.ender;

import ydream_additional.YDreamAdditional;
import ydream_additional.client.gui.GuiHandler;
import ydream_additional.init.YDreamBlocks;
import ydream_additional.me.logic.EnderInterfaceHost;
import ydream_additional.me.logic.EnderInterfaceLogic;
import ydream_additional.me.logic.IntegratedInterfaceLogic;
import ydream_additional.tile.integrated.TileIntegratedInterface;

import io.netty.buffer.ByteBuf;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class TileEnderInterface extends TileIntegratedInterface implements EnderInterfaceHost {

    @Override
    protected IntegratedInterfaceLogic createLogic() {
        int absorbConfigSlots = isExtended() ? 36 : 18;
        return new EnderInterfaceLogic(this.getMainNode(), this, 9, absorbConfigSlots);
    }

    @Override
    public EnderInterfaceLogic getEnderInterfaceLogic() {
        return (EnderInterfaceLogic) getLogic();
    }

    @Override
    public void markForLogicClientUpdate() {
        if (world != null && !world.isRemote) {
            this.markForClientUpdate();
        }
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(YDreamBlocks.ENDER_INTERFACE_BLOCK);
    }

    @Override
    public ItemStack getItemFromTile() {
        return new ItemStack(YDreamBlocks.ENDER_INTERFACE_BLOCK);
    }

    @Override
    public void returnToMainContainer(EntityPlayer player, ae2.container.ISubGui subGui) {
        player.openGui(YDreamAdditional.INSTANCE, GuiHandler.GUI_ENDER_INTERFACE, world,
            pos.getX(), pos.getY(), pos.getZ());
    }

    // ---- 范围显示的客户端同步 ----

    @Override
    protected void writeToStream(ByteBuf data) {
        super.writeToStream(data);
        data.writeBoolean(this.getEnderInterfaceLogic().isRenderRangeInClient());
        data.writeInt(this.getEnderInterfaceLogic().getRange());
    }

    @Override
    protected boolean readFromStream(ByteBuf data) {
        boolean changed = super.readFromStream(data);
        this.getEnderInterfaceLogic().setRenderRangeInClient(data.readBoolean());
        this.getEnderInterfaceLogic().setRange(data.readInt());
        return true;
    }
}
