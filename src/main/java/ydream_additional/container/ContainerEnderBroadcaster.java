/*
 * 主屏 176×215，频段操作内嵌于信息面板。
 */
package ydream_additional.container;

import ae2.container.AEBaseContainer;
import ae2.container.SlotSemantics;
import ydream_additional.tile.ender.TileEnderBroadcaster;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;

public class ContainerEnderBroadcaster extends AEBaseContainer {
    private final TileEnderBroadcaster tile;

    public ContainerEnderBroadcaster(InventoryPlayer pi, TileEnderBroadcaster t) {
        super(pi, t);
        this.tile = t;

        // 与发信器共用背包布局，主背包 y=131，快捷栏 y=189。
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                addSlot(new Slot(pi, c + r * 9 + 9, 8 + c * 18, 131 + r * 18), SlotSemantics.PLAYER_INVENTORY);
        for (int c = 0; c < 9; c++)
            addSlot(new Slot(pi, c, 8 + c * 18, 189), SlotSemantics.PLAYER_HOTBAR);
    }

    public TileEnderBroadcaster getTile() { return tile; }

    @Override
    public boolean canInteractWith(net.minecraft.entity.player.EntityPlayer p) { return true; }
}
