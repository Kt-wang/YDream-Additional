package ydream_additional.container;

import ae2.container.AEBaseContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.tileentity.TileEntity;

public class ContainerSideConfig extends AEBaseContainer {

    public ContainerSideConfig(InventoryPlayer playerInv, TileEntity tile) {
        super(playerInv, tile);
        // 侧配界面不含任何槽位（96x101 小面板，无玩家背包）

        // 打开界面时把当前侧配同步给客户端（后续变更由 SideConfigActionPacket 的回包刷新）
        if (tile instanceof ydream_additional.machine.ISideConfigHost
            && playerInv.player instanceof net.minecraft.entity.player.EntityPlayerMP) {
            ydream_additional.YDreamAdditional.NETWORK.sendTo(
                new ydream_additional.network.SideConfigSyncPacket(tile.getPos(),
                    ((ydream_additional.machine.ISideConfigHost) tile).getSideConfig().encode()),
                (net.minecraft.entity.player.EntityPlayerMP) playerInv.player);
        }
    }

    @Override
    public boolean canInteractWith(net.minecraft.entity.player.EntityPlayer p) { return true; }
}
